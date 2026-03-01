package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.sankhya.bh.conciliadora.regra.commons.*;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraBaixa;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.PagamentoPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.modelcore.financeiro.helper.BaixaHelper;
import br.com.sankhya.modelcore.financeiro.util.DadosBaixa;
import com.sankhya.util.BigDecimalUtil;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

public class Baixa extends ChainResponsability implements RegraBaixa {

    public final BigDecimal PAGAMENTO_TOP_BAIXA = Constantes.getPagamentoTopBaixa();
    public final BigDecimal PAGAMENTO_TOP_BAIXA_TAXA_ALUGUEL = Constantes.getPagamentoTopTaxaAluguel();

    public final Boolean PAGAMENTO_SOMA_DESC_ACRES_NO_VLRDESDOB = Constantes.getSomarDescontoAcrescimoEmVlrDesdob();

    private final Map<String, Object> where = new HashMap<>();

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        try{
            if(!estaBaixado(conciliacaoPojo))
                baixar(conciliacaoPojo);
            alimentarFeedBack(conciliacaoPojo);
            runNext(conciliacaoPojo);
            return true;
        }catch (Exception e){
            alimentarFeedBackError(conciliacaoPojo, e);
            throw e;
        }
    }

    @Override
    public void baixar(ConciliacaoPojo c) throws Exception {

        //verificarValorBruto(c); Cofemeta não quer que o valor bruto seja validado. todo: Criar parâmetro para ativar ou não essa opção.

        DynamicVO contaVO = buscarConta(c);

        final boolean ehDespesa = c.getPagamentoFinVO().asBigDecimalOrZero("RECDESP").intValue() == -1;

        arredondarValoresComMais2Casas(c.getPagamentoPojo());

        BigDecimal vlrTaxa = buscarTaxa(c, ehDespesa);

        atualizarTaxaNoFinanceiroSankhya(c, vlrTaxa);

        BigDecimal vlrBaixa = c.getPagamentoPojo().getValorLiquido().abs();

        Timestamp dataPagamento = c.getPagamentoPojo().getDataPagamento();

        BaixaHelper baixaHelper = new BaixaHelper(c.getPagamentoFinVO().asBigDecimalOrZero("NUFIN"),
            GenericChainController.codUsuLogado, dataPagamento);
        baixaHelper.addListener(buildListenerBaixaFinanceiro());
        DadosBaixa dadosBaixa = montarDadosBaixa(contaVO, vlrBaixa, vlrTaxa, dataPagamento, baixaHelper, ehDespesa);

        baixaHelper.baixar(dadosBaixa);

    }

    private void arredondarValoresComMais2Casas(PagamentoPojo pagamentoPojo) {
        BigDecimal valorLiquido = BigDecimalUtil
            .getValueOrZero(pagamentoPojo.getValorLiquido())
            .setScale(2, RoundingMode.HALF_UP);//68.825000 => 68.83
        pagamentoPojo.setValorLiquido(valorLiquido);
    }

    @NotNull
    /*
     * Necessário para que o processo de baixa calcule a data do tipo de operação de baixa corretamente.
     */
    private BaixaHelper.BaixaHelperListenerAdapter buildListenerBaixaFinanceiro() {
        return new BaixaHelper.BaixaHelperListenerAdapter() {
            @Override
            public void beforeBaixa(BaixaHelper.BaixaHelperEvent baixaHelperEvent){
                baixaHelperEvent.getFinVO().setProperty("DHTIPOPERBAIXA", null);
            }
        };
    }

    private void verificarValorBruto(ConciliacaoPojo c) throws Exception {
        if(c.getPagamentoFinVO().asBigDecimalOrZero("VLRDESDOB").compareTo(c.getPagamentoPojo().getValorBruto()) != 0 )
            throw new Exception(
                String.format(
                    "Valor bruto divergente. Sankhya: %s / Conciliadora: %s ",
                    BigDecimalUtil.formatCurrency(c.getPagamentoFinVO().asBigDecimalOrZero("VLRDESDOB"), 2),
                    BigDecimalUtil.formatCurrency(c.getPagamentoPojo().getValorBruto(), 2)
                )
            );
    }

    /**
     * Verifica se o financeiro do objeto mensageiro está baixado.
     * @param conciliacaoPojo Objeto mensageiro com o finVO preenchido.
     */
    private boolean estaBaixado(ConciliacaoPojo conciliacaoPojo) {
        if(conciliacaoPojo.getPagamentoFinVO() == null) return false;
        return conciliacaoPojo.getPagamentoFinVO().asTimestamp("DHBAIXA") != null;
    }

    /**
     * Atualizar o campo TGFFIN.CARTAODESC com a taxa vinda da conciliadora.
     * @param c Objeto mensageiro da conciliação.
     * @param vlrTaxa Valor da taxa informada pela conciliadora.
     */
    private void atualizarTaxaNoFinanceiroSankhya(ConciliacaoPojo c, BigDecimal vlrTaxa) throws Exception {
        HashMap<String, Object> chaves = new HashMap<>();
        chaves.put("NUFIN", c.getPagamentoFinVO().asBigDecimalOrZero("NUFIN"));

        HashMap<String, Object> values = new HashMap<>();
        values.put("CARTAODESC", vlrTaxa);

        GenericDAO.updateNative(TableNames.FINANCEIRO, chaves, values);

        /* fixme: cuidado nas homologações na base do cliente, este procedimento pode afetar a performance da tela financeiro para o usuário logado.
          Por isso, é de extrema importância ser executada via agendador para um usuário especifico deste procedimento.
          Inválidar o cache da entidade é necessário para que a baixa pegue a taxa de cartão atualizada.
          Não podemos fazer via Jape, pois o SKW não permite a atualização de taxas após criação.
          (GenericDAO.updateJape(EntityNames.FINANCEIRO, chaves, values);)
          Com o Native vamos direto ao banco de dados.
        */
        GenericDAO.dwfFacade.clearSessionCache(EntityNames.FINANCEIRO);
    }

    /**
     * Devolve o objeto de baixa necessário para que a rotina nativa efetue o processo.
     * @param contaVO ContaVO de baixa.
     * @param vlrBaixa Valor da baixa.
     * @param vlrTaxa Valor da Taxa.
     * @param dataPagamento Data de baixa.
     */
    private DadosBaixa montarDadosBaixa(DynamicVO contaVO, BigDecimal vlrBaixa, BigDecimal vlrTaxa, Timestamp dataPagamento, BaixaHelper baixaHelper, boolean ehDespesa) throws Exception {
        DadosBaixa dadosBaixa = baixaHelper.montaDadosBaixa(dataPagamento, false, false);

        dadosBaixa.setImprimeRecibo(false);
        dadosBaixa.setRegimeCaixa(false);

        dadosBaixa.getDadosBancarios().setCodConta(contaVO.asBigDecimalOrZero("CODCTABCOINT"));
        dadosBaixa.getDadosBancarios().setCodBanco(contaVO.asBigDecimalOrZero("CODBCO"));

        if(ehDespesa){
            // pegar TOP de taxa configurada no estabelecimento
            dadosBaixa.getDadosAdicionais().setCodTipoOperacao(PAGAMENTO_TOP_BAIXA_TAXA_ALUGUEL);
        }else{
            // pegar TOP de pagamento de baixa normal
            dadosBaixa.getDadosAdicionais().setCodTipoOperacao(PAGAMENTO_TOP_BAIXA);
        }

        dadosBaixa.getValoresBaixa().setVlrJuros(0.0);
        dadosBaixa.getValoresBaixa().setVlrMulta(0.0);
        dadosBaixa.getValoresBaixa().setVlrDesconto(0.0);
        dadosBaixa.getValoresBaixa().setTaxaAdm(vlrTaxa.doubleValue());
        dadosBaixa.getValoresBaixa().setVlrBaixa(vlrBaixa.doubleValue());
        dadosBaixa.getValoresBaixa().setVlrTotal(vlrBaixa.doubleValue());
        return dadosBaixa;
    }

    /**
     * Retorna o valor da taxa da conciliadora e análisa se o valor está zerado.
     * @param c Objeto mensageiro da conciliação.
     * @param ehDespesa Se o título é despesa ou não. Ex.: Taxa de Aluguel
     * @return Valor da taxa de cartão vinda da conciliadora.
     * @throws Exception Valor de taxa menor ou igual a zero.
     */
    private BigDecimal buscarTaxa(ConciliacaoPojo c, boolean ehDespesa) throws Exception {
        BigDecimal valorTaxa;
        boolean considerarDiferencaBrutoSankhyaLiquidoConciliadora = true;//todo: trocar para uma configuracao
        if(considerarDiferencaBrutoSankhyaLiquidoConciliadora && !ehDespesa){
            return c.getPagamentoFinVO().asBigDecimalOrZero("VLRDESDOB")
                .add(
                    PAGAMENTO_SOMA_DESC_ACRES_NO_VLRDESDOB ?
                    c.getPagamentoFinVO().asBigDecimalOrZero("VLRDESC") : BigDecimal.ZERO

                )
                .subtract(c.getPagamentoPojo().getValorLiquido());
        }else{
            valorTaxa = rounding(c.getPagamentoPojo().getValorTaxa());
            if(c.getPagamentoPojo().getIdTipoTransacao().compareTo(BigDecimal.valueOf(1))!=0)
                valorTaxa = valorTaxa.abs();
            if (valorTaxa.compareTo(BigDecimal.ZERO) < 0)
                ExceptionUtils.disparaErro("O valor da taxa na conciliadora está negativo (%s).", valorTaxa.toString());
        }
        if(valorTaxa.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalStateException("Valor da taxa n\u00e3o pode ser negativo. Verifique o valor bruto da opera\u00e7\u00e3o.");
        }
        return valorTaxa;
    }

    /**
     * Busca a conta informada na conciliadora no Sankhya. Usa o campo CODCTABCO. O cadastro no Sankhya não pode conter acentuação.
     * @param c Objeto mensageiro da conciliação.
     * @return ContaVO cadastrada no Sankhya.
     * @throws Exception Conta bancária não existe no Sankhya.
     */
    private DynamicVO buscarConta(ConciliacaoPojo c) throws Exception {

        final BigDecimal codctabcoint = c.getPagamentoEstabelecimentoVO().asBigDecimal("CODCTABCOINT");
        if(codctabcoint != null)
            return GenericDAO.findByPkJape(EntityNames.CONTA_BANCARIA, codctabcoint);

        where.clear();
        where.put("CODCTABCO", c.getPagamentoPojo().getConta());
        DynamicVO contaVO = GenericDAO.findOneJape(EntityNames.CONTA_BANCARIA, where);
        if (contaVO == null)
            ExceptionUtils.disparaErro(String.format(" Conta %s Não encontrada. ", c.getPagamentoPojo().getConta()));

        return contaVO;
    }

    /**
     * Arredonda o valor em 2 casas decimais, com a regra padrão. 0 - 5 Não arredonda e 6 - 7 Arredonda.
     * @param entrada Valor a ser arredondado.
     */
    public BigDecimal rounding(BigDecimal entrada) {
        return entrada.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Abastece o objeto mensageiro com os dados de feedbak para o usuário.
     * @param conciliacaoPojo Objeto messageiro.
     */
    private void alimentarFeedBack(ConciliacaoPojo conciliacaoPojo) {
        conciliacaoPojo.setPagamentoBaixado(true);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setSucesso("Baixa efetuado com sucesso.");
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }

    private void alimentarFeedBackError(ConciliacaoPojo conciliacaoPojo, Exception e) {
        conciliacaoPojo.setPagamentoBaixado(false);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setFalha(e.getMessage(), e);
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }
}
