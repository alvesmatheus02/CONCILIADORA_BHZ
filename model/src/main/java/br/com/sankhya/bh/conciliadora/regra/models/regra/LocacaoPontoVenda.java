package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.lugh.dao.WrapperVO;
import br.com.sankhya.bh.conciliadora.api.models.pojo.Pagamentos;
import br.com.sankhya.bh.conciliadora.dao.AcertoFreteDAO;
import br.com.sankhya.bh.conciliadora.dao.BhEstPontoVendaDAO;
import br.com.sankhya.bh.conciliadora.dao.FinanceiroDAO;
import br.com.sankhya.bh.conciliadora.dao.TipoOperacaoDAO;
import br.com.sankhya.bh.conciliadora.dao.vo.*;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.modelcore.comercial.ComercialUtils;
import com.sankhya.util.BigDecimalUtil;
import com.sankhya.util.TimeUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class LocacaoPontoVenda extends ChainResponsability {

    final AcertoFreteDAO acertoFreteDAO = (AcertoFreteDAO) GenericDAO.fromDAOClazz(AcertoFreteDAO.class);
    final FinanceiroDAO financeiroDAO = (FinanceiroDAO) GenericDAO.fromDAOClazz(FinanceiroDAO.class);
    final BhEstPontoVendaDAO pontoVendaDAO = (BhEstPontoVendaDAO) GenericDAO.fromDAOClazz(BhEstPontoVendaDAO.class);
    final TipoOperacaoDAO tipoOperacaoDAO = (TipoOperacaoDAO) GenericDAO.fromDAOClazz(TipoOperacaoDAO.class);
    public final Timestamp dataAgora = TimeUtils.getNow();

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {

        try{

            BhEstPontoVendaVO pontoVendaVO = buscarConfigPontoVenda(conciliacaoPojo);

            Integer codParcLocado = getParceiroPontoVendaLocado(conciliacaoPojo, pontoVendaVO);
            if(codParcLocado == null || codParcLocado <= 0)
                return false;//interrompe o fluxo e avisa ao elo anterior que ação não foi feita

            final Pagamentos vendasNaoEnviadasPojo = conciliacaoPojo.getVendasNaoEnviadasPojo();

            verificarSeAdiantamentoJaRealizado(pontoVendaVO, vendasNaoEnviadasPojo);

            final TipoOperacaoVO tipoOperacaoLanc = getCodTipOperLancamentoFinanceiro(pontoVendaVO);

            FinanceiroVO receitaVO = criarReceitaLocacao(pontoVendaVO, vendasNaoEnviadasPojo, tipoOperacaoLanc);

            FinanceiroVO despesaVO = criarDespesaLocacao(pontoVendaVO, vendasNaoEnviadasPojo, tipoOperacaoLanc, codParcLocado);

            confirmarAdiantamento(receitaVO, despesaVO);

            alimentarFeedBack(conciliacaoPojo);

            return runNext(conciliacaoPojo);

        }catch (Exception e){
             alimentarFeedBackErro(conciliacaoPojo, e);
            throw e;
        }
    }

    private void verificarSeAdiantamentoJaRealizado(BhEstPontoVendaVO pontoVendaVO, Pagamentos vendaNaoEnviadaPojo) {
        final boolean adiantamentoJaFoiFeito = null != financeiroDAO
            .findByIdTransacao(vendaNaoEnviadaPojo.getId().toString(), pontoVendaVO.getCodEmp());
        if(adiantamentoJaFoiFeito){
            throw new IllegalStateException(
                "Adiantamento j\u00e1 realizado. Verifique a mov. financeira. Id. Transa\u00e7\u00e3o: " +
                    vendaNaoEnviadaPojo.getId().toString());
        }
    }

    private Integer getParceiroPontoVendaLocado(ConciliacaoPojo conciliacaoPojo, BhEstPontoVendaVO pontoVendaVO) {
        final Timestamp dataVenda = conciliacaoPojo.getVendasNaoEnviadasPojo().getDataVenda();

        final Collection<WrapperVO> parceirosPontoVenda = pontoVendaVO.getVo()
            .asCollection("BhParceiroPontoVenda");

        for (WrapperVO parceiroPontoVenda : parceirosPontoVenda) {
            final BhParceiroPontoVendaVO parceiroPontoVendaVO = new BhParceiroPontoVendaVO(parceiroPontoVenda);
            final boolean vendaFeitaNestePeriodoDeLocacao =
                dataVenda.compareTo(parceiroPontoVendaVO.getDtIni()) >= 0
                && dataVenda.compareTo(parceiroPontoVendaVO.getDtFin()) <= 0;
            if(vendaFeitaNestePeriodoDeLocacao){
                return parceiroPontoVendaVO.getCodParc();
            }
        }
        return 0;
    }

    private void baixar(ConciliacaoPojo conciliacaoPojo, FinanceiroVO receitaVO) throws Exception {
        conciliacaoPojo.setPagamentoLocacaoPontoVenda(true);
        conciliacaoPojo.setPagamentoFinVO(receitaVO.getVo());
        runNext(conciliacaoPojo);
    }

    private TipoOperacaoVO getCodTipOperLancamentoFinanceiro(BhEstPontoVendaVO pontoVendaVO) {
        ExceptionUtils.verificaNuloOuLevantaExcecao(
            pontoVendaVO.getCodTipOperLanc(),
            "Favor preencher a TOP para lan\u00e7amento no cadastro do ponto de venda %s.",
            pontoVendaVO.getPontoVenda());
        return tipoOperacaoDAO.findByCodTipOper(pontoVendaVO.getCodTipOperLanc());
    }

    private BhEstPontoVendaVO buscarConfigPontoVenda(ConciliacaoPojo conciliacaoPojo) {
        return pontoVendaDAO.findByPk(
            conciliacaoPojo.getGeralCodEmp().intValue(),
            conciliacaoPojo.getGeralCodParcAdmin().intValue(),
            conciliacaoPojo.getGeralNuEstabelecimento(),
            conciliacaoPojo.getVendasNaoEnviadasPojo().getTerminal()
        );
    }

    /**
     * Avalia se o pagamento foi encontrado na movimentação financeira.
     */
    private boolean pagamentoExisteNoSankhya(ConciliacaoPojo conciliacaoPojo) {
        return null != conciliacaoPojo.getPagamentoFinVO();
    }

    private FinanceiroVO criarReceitaLocacao(BhEstPontoVendaVO pontoVendaVO, Pagamentos pagamentoPojo,
                                             TipoOperacaoVO tipoOperacaoLanc) {
        try{
            verificarCamposObrigatoriosReceita(pontoVendaVO);

            final Timestamp dataVenda = pagamentoPojo.getDataVenda();
            final Timestamp dataPrevistaPagamento = pagamentoPojo.getDataPrevistaPagto();

            final FinanceiroVO financeiroVO = financeiroDAO.newVO();
            financeiroVO.setBh_IdTransacao(pagamentoPojo.getId().toString());
            financeiroVO.setNumNota(BigDecimalUtil.getValueOrZero(pagamentoPojo.getRefoId()).intValue());
            financeiroVO.setCodEmp(pontoVendaVO.getCodEmp());
            financeiroVO.setCodParc(pontoVendaVO.getCodParcAdmin());
            financeiroVO.setOrigem("F");
            financeiroVO.setRecDesp(BigDecimal.ONE.intValue());
            financeiroVO.setProvisao("N");
            financeiroVO.setDtNeg(dataVenda);
            financeiroVO.setDtVenc(dataPrevistaPagamento);
            financeiroVO.setVlrDesDob(pagamentoPojo.getValorBruto());
            financeiroVO.setCodTipOper(tipoOperacaoLanc.getCodTipOper());
            financeiroVO.setDhTipOper(tipoOperacaoLanc.getDhAlter());
            financeiroVO.setCodNat(Objects.requireNonNull(pontoVendaVO.getCodNatRec()));
            financeiroVO.setCodCenCus(Objects.requireNonNull(pontoVendaVO.getCodCenCusRec()));
            financeiroVO.setCodBco(pontoVendaVO.getVo().asBigDecimalOrZero("ContaBancaria.CODBCO").intValue());
            financeiroVO.setCodCtaBcoInt(pontoVendaVO.getCodCtaBcoIntRec());
            financeiroVO.setDesdobramento(pagamentoPojo.getParcela().toString());
            financeiroVO.setBh_Con_Nsu(pagamentoPojo.getNsu());
            financeiroVO.setBh_Con_CodAut(pagamentoPojo.getAutorizacao());
            financeiroVO.setBh_Con_Tid(pagamentoPojo.getTid());
            financeiroVO.setCodTipTit(Objects.requireNonNull(pontoVendaVO.getCodTipTitRec()));
            final BigDecimal valorTaxa = BigDecimalUtil.getValueOrZero(pagamentoPojo.getValorTaxa());
            financeiroVO.setCartaoDesc(valorTaxa.setScale(4, RoundingMode.HALF_UP));
            financeiroVO.setHistorico(
                String.format("Referente ao adiantamento do aluguel de ponto de venda %s de NSU %s.",
                    pagamentoPojo.getTerminal(),
                    pagamentoPojo.getNsu())
            );
            financeiroDAO.save(financeiroVO);
            return financeiroVO;
        }catch (IllegalStateException e){
            throw e;
        }catch (Exception e){
            throw new IllegalStateException("Falha ao gerar financeiro receita.",
                e.getCause() == null ? e : e.getCause());
        }
    }

    private FinanceiroVO criarDespesaLocacao(BhEstPontoVendaVO pontoVendaVO, Pagamentos pagamentoPojo,
                                             TipoOperacaoVO tipoOperacaoLanc, Integer codParcPontoVendaLocado) {
        try{

            FinanceiroVO financeiroVO = financeiroDAO.findByEstabelecimentoAndNsuDespesa(
                pagamentoPojo.getTerminal(),
                pagamentoPojo.getNsu(),
                pagamentoPojo.getDataVenda()
            );

            final Timestamp dateVenda = pagamentoPojo.getDataVenda();
            final Timestamp dataPrevistaPagamento = pagamentoPojo.getDataPrevistaPagto();

            verificarCamposObrigatoriosDespesa(pontoVendaVO);

            final BigDecimal codBancoDespesa = pontoVendaVO.getVo()
                .asBigDecimalOrZero("ContaBancariaDespesa.CODBCO");

            Objects.requireNonNull(pagamentoPojo.getTotalParcelas(), "Total de parcelas n\u00e3o informado.");
            Objects.requireNonNull(pagamentoPojo.getValorBruto(), "Valor bruto n\u00e3o informado.");

            BigDecimal valorBrutoParcela = pagamentoPojo.getValorBruto();

            if(financeiroVO == null){
                financeiroVO = financeiroDAO.newVO();
                financeiroVO.setVlrDesDob(BigDecimal.ZERO);
            }

            financeiroVO.setBh_IdTransacao(pagamentoPojo.getId().toString());
            financeiroVO.setBhTerminal(pagamentoPojo.getTerminal());
            financeiroVO.setBh_Con_Nsu(pagamentoPojo.getNsu());
            financeiroVO.setNumNota(BigDecimalUtil.getValueOrZero(pagamentoPojo.getRefoId()).intValue());
            financeiroVO.setCodEmp(pontoVendaVO.getCodEmp());
            financeiroVO.setCodParc(codParcPontoVendaLocado);
            financeiroVO.setOrigem("F");
            financeiroVO.setRecDesp(BigDecimal.ONE.negate().intValue());
            financeiroVO.setProvisao("N");
            financeiroVO.setDtNeg(dateVenda);
            financeiroVO.setDtVenc(dataPrevistaPagamento);
            financeiroVO.setVlrDesDob(financeiroVO.getVlrDesDob().add(valorBrutoParcela));
            financeiroVO.setCodTipOper(tipoOperacaoLanc.getCodTipOper());
            financeiroVO.setDhTipOper(tipoOperacaoLanc.getDhAlter());
            financeiroVO.setCodNat(Objects.requireNonNull(pontoVendaVO.getCodNatDes()));
            financeiroVO.setCodCenCus(Objects.requireNonNull(pontoVendaVO.getCodCenCusDes()));
            financeiroVO.setCodBco(codBancoDespesa.intValue());
            financeiroVO.setCodCtaBcoInt(pontoVendaVO.getCodCtaBcoIntDes());
            financeiroVO.setDesdobramento("0");
            financeiroVO.setHistorico(
                String.format("Referente ao adiantamento do aluguel de ponto de venda %s de NSU %s.",
                    pagamentoPojo.getTerminal(),
                    pagamentoPojo.getNsu())
            );
            financeiroVO.setCodTipTit(Objects.requireNonNull(pontoVendaVO.getCodTipTitDes()));
            financeiroDAO.save(financeiroVO);
            return financeiroVO;
        }catch (IllegalStateException e){
            throw e;
        }catch (Exception e){
            throw new IllegalStateException("Falha ao gerar financeiro despesa.",
                e.getCause() == null ? e : e.getCause());
        }

    }

    private void verificarCamposObrigatoriosReceita(BhEstPontoVendaVO pontoVendaVO) {
        StringBuilder camposNaoPreenchidos = new StringBuilder();
        camposNaoPreenchidos.append(pontoVendaVO.getCodTipTitRec() == null ? "Tipo de T\u00edtulo | " : "");
        camposNaoPreenchidos.append(pontoVendaVO.getCodCenCusRec() == null ? "Centro de Resultado | " : "");
        camposNaoPreenchidos.append(pontoVendaVO.getCodNatRec() == null ? "Natureza | " : "");
        camposNaoPreenchidos.append(pontoVendaVO.getCodCtaBcoIntRec() == null ? "Conta" : "");
        if(camposNaoPreenchidos.length() > 0){
            camposNaoPreenchidos
                .insert(0, "(Loca\u00e7\u00e3o Ponto de Venda) Favor preencher os campos de receita: ");
            throw new IllegalStateException(camposNaoPreenchidos.toString());
        }
    }

    private void verificarCamposObrigatoriosDespesa(BhEstPontoVendaVO pontoVendaVO) {
        StringBuilder camposNaoPreenchidos = new StringBuilder();
        camposNaoPreenchidos.append(pontoVendaVO.getCodTipTitDes() == null ? "Tipo de T\u00edtulo | " : "");
        camposNaoPreenchidos.append(pontoVendaVO.getCodCenCusDes() == null ? "Centro de Resultado | " : "");
        camposNaoPreenchidos.append(pontoVendaVO.getCodNatDes() == null ? "Natureza | " : "");
        camposNaoPreenchidos.append(pontoVendaVO.getCodCtaBcoIntDes() == null ? "Conta" : "");
        if(camposNaoPreenchidos.length() > 0){
            camposNaoPreenchidos
                .insert(0, "(Loca\u00e7\u00e3o Ponto de Venda) Favor preencher os campos de despesa: ");
            throw new IllegalStateException(camposNaoPreenchidos.toString());
        }
    }

    public void confirmarAdiantamento(FinanceiroVO receitaVO, FinanceiroVO despesaVO) throws Exception {
        //necessario pois a despesa eh aglutinada
        final AcertoFreteVO acertoFreteJaExistenteVO = acertoFreteDAO.findByNuFin(despesaVO.getNuFin());

        int numeroAcerto;
        if(acertoFreteJaExistenteVO != null){
            numeroAcerto = acertoFreteJaExistenteVO.getNuAcerto();
        }else{
            numeroAcerto = ComercialUtils.getProximoNumeroAcertoFrete(GenericDAO.dwfFacade).intValue();
        }

        final List<FinanceiroVO> financeirosVOs = new ArrayList<>();
        financeirosVOs.add(receitaVO);
        financeirosVOs.add(despesaVO);

        for (FinanceiroVO financeiroVO : financeirosVOs) {
            final AcertoFreteVO acertoFreteVO = acertoFreteDAO.newVO();
            acertoFreteVO.setTipAcerto("A");
            acertoFreteVO.setNuFin(financeiroVO.getNuFin());
            acertoFreteVO.setNuAcerto(numeroAcerto);
            acertoFreteVO.setDhalter(dataAgora);
            acertoFreteVO.setNuFin(financeiroVO.getNuFin());
            acertoFreteDAO.save(acertoFreteVO);

            financeiroVO.setNuCompens(numeroAcerto);
            financeiroVO.setNumDupl(numeroAcerto);
            financeiroVO.setDesdobDupl("ZZ");
            financeiroDAO.save(financeiroVO);
        }

    }

    private void alimentarFeedBack(ConciliacaoPojo conciliacaoPojo) {
        conciliacaoPojo.setPagamentoLocacaoPontoVenda(true);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(
            conciliacaoPojo.getAluguelPontoVendaFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setSucesso("Venda ponto de venda adiantada com sucesso (Sem baixa).");
        conciliacaoPojo.setAluguelPontoVendaFeedBackPojo(feedBackPojo);
    }

    private void alimentarFeedBackErro(ConciliacaoPojo conciliacaoPojo, Exception e) {
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(
            conciliacaoPojo.getAluguelPontoVendaFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setFalha(e.getMessage(), e);
        conciliacaoPojo.setAluguelPontoVendaFeedBackPojo(feedBackPojo);
    }
}
