package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraRastreio;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.modelcore.util.DynamicEntityNames;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class TaxaAluguel extends ChainResponsability implements RegraRastreio {

    private final HashMap<String, Object> where = new HashMap<>();

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        carregarDadosEmpresa(conciliacaoPojo);
        carregarDadosDoEstabelecimento(conciliacaoPojo);
        boolean financeiroLocalizado = rastrear(conciliacaoPojo);
        if (!financeiroLocalizado) {
            gerarTaxaAluguel(conciliacaoPojo);
            runNext(conciliacaoPojo);
            return true;
        }
        ExceptionUtils.disparaErro("Financeiro não localizado.");
        return false;
    }

    private void carregarDadosDoEstabelecimento(ConciliacaoPojo c) throws Exception {
        final DynamicVO estVO = GenericDAO.findByPkJape(EntityNames.AD_ESTABELECIMENTO,
            c.getGeralCodEmp(),
            c.getGeralCodParcAdmin(),
            c.getGeralNuEstabelecimento()
        );
        c.setPagamentoEstabelecimentoVO(estVO);
    }

    /**
     * Retorna verdadeiro ou falso caso o financeiro tenha sido localizado e inserido no objeto mensageiro.
     *
     * @param conciliacaoPojo Objeto mensageiro com os dados da conciliação (pojo).
     */
    public boolean rastrear(ConciliacaoPojo conciliacaoPojo) throws Exception {

        DynamicVO finVO;

        finVO = buscarPorIdentificador(conciliacaoPojo);
        if (finVO != null) {
            conciliacaoPojo.setPagamentoFinVO(finVO);
            return true;
        }


        return false;
    }

    /**
     * Através de uma view que "resume" os dados financeiros necessários para os filtros.
     * Isso foi feito para aumentar a performance.
     * Se o financeiro for localizados pelos filtros, aí sim todoo o registro da TGFFIN é retornado.
     */
    private DynamicVO find() throws Exception {
        DynamicVO viewVO = GenericDAO.findOneViewNative("TGFFIN", this.where);
        if (viewVO != null)
            return GenericDAO.findByPkJape(DynamicEntityNames.FINANCEIRO, viewVO.getProperty("NUFIN"));
        return null;
    }

    public DynamicVO buscarPorIdentificador(ConciliacaoPojo c) throws Exception {
        this.where.clear();
        this.where.put("BH_IDTRANSACAO", c.getPagamentoPojo().getId());
        return find();
    }


    private void carregarDadosEmpresa(ConciliacaoPojo conciliacaoPojo) throws Exception {
        DynamicVO empVO = GenericDAO.findByPkJape(DynamicEntityNames.EMPRESA, conciliacaoPojo.getGeralCodEmp());
        if(empVO==null){
            throw new IllegalStateException("Empresa nao localizada");
        }
        conciliacaoPojo.setGeralEmpresaVO(empVO);
        conciliacaoPojo.setRastreioCnpj(empVO.asString("CGC"));
    }

    private void gerarTaxaAluguel(ConciliacaoPojo conciliacaoPojo) throws Exception {
        conciliacaoPojo.setGeralRastreado(true);

        DynamicVO contaVO = buscarConta(conciliacaoPojo);
        Map<String, Object> novoFinanceiro = new HashMap<>();
        novoFinanceiro.put("BH_IDTRANSACAO", conciliacaoPojo.getPagamentoPojo().getId().toString());
        novoFinanceiro.put("CODPARC", conciliacaoPojo.getPagamentoEstabelecimentoVO().asBigDecimal("CODPARCADMIN"));
        novoFinanceiro.put("DTVENC", conciliacaoPojo.getPagamentoPojo().getDataPagamento());
        novoFinanceiro.put("RECDESP", new BigDecimal(-1));
        novoFinanceiro.put("NUMNOTA", conciliacaoPojo.getPagamentoPojo().getResumoVenda()==null?BigDecimal.ZERO:new BigDecimal(conciliacaoPojo.getPagamentoPojo().getResumoVenda()));
        novoFinanceiro.put("CODBCO", contaVO.asBigDecimal("CODBCO"));
        novoFinanceiro.put("CODTIPOPER", conciliacaoPojo.getPagamentoEstabelecimentoVO().asBigDecimal("CODTIPOPERALUGUEL"));
        novoFinanceiro.put("CODCTABCOINT", contaVO.asBigDecimal("CODCTABCOINT"));
        novoFinanceiro.put("CODEMP", conciliacaoPojo.getGeralCodEmp());
        novoFinanceiro.put("CODNAT", conciliacaoPojo.getPagamentoEstabelecimentoVO().asBigDecimal("CODNATALUGUEL"));
        novoFinanceiro.put("CODCENCUS", conciliacaoPojo.getPagamentoEstabelecimentoVO().asBigDecimal("CODCENCUSALUGUEL"));
        novoFinanceiro.put("CODPROJ", conciliacaoPojo.getPagamentoEstabelecimentoVO().asBigDecimal("CODPROJALUGUEL"));
        novoFinanceiro.put("CODTIPTIT", conciliacaoPojo.getPagamentoEstabelecimentoVO().asBigDecimal("CODTIPTITALUGUEL"));
        novoFinanceiro.put("DTNEG", conciliacaoPojo.getPagamentoPojo().getDataPagamento());
        novoFinanceiro.put("VLRDESDOB", conciliacaoPojo.getPagamentoPojo().getValorBruto().abs().setScale(2, RoundingMode.HALF_UP));
        novoFinanceiro.put("VLRDESC", conciliacaoPojo.getPagamentoPojo().getValorTaxa().abs().setScale(2, RoundingMode.HALF_UP));
        novoFinanceiro.put("HISTORICO", conciliacaoPojo.getPagamentoPojo().getObservacao());

        conciliacaoPojo.setPagamentoFinVO(GenericDAO.createJape(DynamicEntityNames.FINANCEIRO, novoFinanceiro));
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
    @NotNull
    private DynamicVO getOperadora(ConciliacaoPojo conciliacaoPojo) throws Exception {
        Map<String, Object> operadora = new HashMap<>();
        operadora.put("NOMEOPERADORA", conciliacaoPojo.getPagamentoPojo().getAdquirente().toUpperCase());
        DynamicVO parceiroVO = GenericDAO.findOneJape("AD_TCCOPE", operadora);
        if (parceiroVO == null)
            throw new IllegalStateException("Parceiro nao encontrado");
        return parceiroVO;
    }
}
