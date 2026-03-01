package br.com.sankhya.bh.conciliadora.regra.models.pojo;

import br.com.sankhya.bh.conciliadora.api.models.pojo.Pagamentos;
import br.com.sankhya.jape.vo.DynamicVO;
import com.google.gson.JsonElement;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;

public class ConciliacaoPojo {

    /* GERAL */
    private BigDecimal geralCodEmp;
    private BigDecimal geralCodParcAdmin;
    private String geralNuEstabelecimento;
    private Timestamp geralDtInicio;
    private Timestamp geralDtFim;
    private String geralSucesso;
    private ErroPojo geralErro;
    private Boolean geralRastreado;
    private DynamicVO geralEmpresaVO;
    private String tipoPagamento;

    /* RASTREIO */
    private BigDecimal rastreioNufin;
    private String rastreioTid;
    private BigDecimal rastreioParcela;
    private String rastreioCnpj;
    private String rastreioNsu;
    private BigDecimal rastreioAutorizacao;
    private Timestamp rastreioDtVenda;
    private BigDecimal rastreioVlrBruto;

    /* VENDAS */
    private String vendaResponseBody;
    private DynamicVO vendaEstabelecimentoVO;

    /*  PAGAMENTO e PAGINACAO */
    private DynamicVO pagamentoEstabelecimentoVO;
    private HashMap<String,String> pagamentoPaginacaoFilter;
    private JsonElement   pagamentoResponseBody;
    private PagamentoPojo pagamentoPojo;
    private PaginacaoPojo pagamentoPaginacaoPojo;
    private String pagamentoCnpj;
    private FeedBackPojo pagamentoFeedBackPojo;
    private Timestamp pagamentoDataSolicitada;
    private DynamicVO pagamentoFinVO;
    private Boolean pagamentoBaixado;
    private Boolean pagamentoConciliado;
    private Boolean pagamentoLocacaoPontoVenda;
    private Boolean pagamentoArquivoJaCriado;
    private boolean ehParaConciliar = true;


    /* CANCELAMENTO */
    private HashMap<String,String> cancelamentoPaginacaoFilter;
    private FeedBackPojo cancelamentoFeedBackPojo;
    private JsonElement   cancelamentoResponseBody;
    private Timestamp cancelamentoData;
    private CancelamentoPojo cancelamentoPojo;
    private Boolean cancelamentoCancelado;

    /* ALUGUEL PONTO DE VENDA */
    private Pagamentos vendasNaoEnviadasPojo;
    private FeedBackPojo aluguelPontoVendaFeedBackPojo;

    public BigDecimal getGeralCodEmp() {
        return geralCodEmp;
    }

    public void setGeralCodEmp(BigDecimal geralCodEmp) {
        this.geralCodEmp = geralCodEmp;
    }

    public BigDecimal getGeralCodParcAdmin() {
        return geralCodParcAdmin;
    }

    public void setGeralCodParcAdmin(BigDecimal geralCodParcAdmin) {
        this.geralCodParcAdmin = geralCodParcAdmin;
    }

    public String getGeralNuEstabelecimento() {
        return geralNuEstabelecimento;
    }

    public void setGeralNuEstabelecimento(String geralNuEstabelecimento) {
        this.geralNuEstabelecimento = geralNuEstabelecimento;
    }

    public Timestamp getGeralDtInicio() {
        return geralDtInicio;
    }

    public void setGeralDtInicio(Timestamp geralDtInicio) {
        this.geralDtInicio = geralDtInicio;
    }

    public Timestamp getGeralDtFim() {
        return geralDtFim;
    }

    public void setGeralDtFim(Timestamp geralDtFim) {
        this.geralDtFim = geralDtFim;
    }

    public String getGeralSucesso() {
        return geralSucesso;
    }

    public void setGeralSucesso(String geralSucesso) {
        this.geralSucesso = geralSucesso;
    }

    public ErroPojo getGeralErro() {
        return geralErro;
    }

    public void setGeralErro(ErroPojo geralErro) {
        this.geralErro = geralErro;
    }

    public Boolean getGeralRastreado() {
        return geralRastreado;
    }

    public void setGeralRastreado(Boolean geralRastreado) {
        this.geralRastreado = geralRastreado;
    }

    public DynamicVO getGeralEmpresaVO() {
        return geralEmpresaVO;
    }

    public void setGeralEmpresaVO(DynamicVO geralEmpresaVO) {
        this.geralEmpresaVO = geralEmpresaVO;
    }

    public String getTipoPagamento() {
        return tipoPagamento;
    }

    public void setTipoPagamento(String tipoPagamento) {
        this.tipoPagamento = tipoPagamento;
    }

    public BigDecimal getRastreioNufin() {
        return rastreioNufin;
    }

    public void setRastreioNufin(BigDecimal rastreioNufin) {
        this.rastreioNufin = rastreioNufin;
    }

    public String getRastreioTid() {
        return rastreioTid;
    }

    public void setRastreioTid(String rastreioTid) {
        this.rastreioTid = rastreioTid;
    }

    public BigDecimal getRastreioParcela() {
        return rastreioParcela;
    }

    public void setRastreioParcela(BigDecimal rastreioParcela) {
        this.rastreioParcela = rastreioParcela;
    }

    public String getRastreioCnpj() {
        return rastreioCnpj;
    }

    public void setRastreioCnpj(String rastreioCnpj) {
        this.rastreioCnpj = rastreioCnpj;
    }

    public String getRastreioNsu() {
        return rastreioNsu;
    }

    public void setRastreioNsu(String rastreioNsu) {
        this.rastreioNsu = rastreioNsu;
    }

    public BigDecimal getRastreioAutorizacao() {
        return rastreioAutorizacao;
    }

    public void setRastreioAutorizacao(BigDecimal rastreioAutorizacao) {
        this.rastreioAutorizacao = rastreioAutorizacao;
    }

    public Timestamp getRastreioDtVenda() {
        return rastreioDtVenda;
    }

    public void setRastreioDtVenda(Timestamp rastreioDtVenda) {
        this.rastreioDtVenda = rastreioDtVenda;
    }

    public BigDecimal getRastreioVlrBruto() {
        return rastreioVlrBruto;
    }

    public void setRastreioVlrBruto(BigDecimal rastreioVlrBruto) {
        this.rastreioVlrBruto = rastreioVlrBruto;
    }

    public String getVendaResponseBody() {
        return vendaResponseBody;
    }

    public void setVendaResponseBody(String vendaResponseBody) {
        this.vendaResponseBody = vendaResponseBody;
    }

    public DynamicVO getVendaEstabelecimentoVO() {
        return vendaEstabelecimentoVO;
    }

    public void setVendaEstabelecimentoVO(DynamicVO vendaEstabelecimentoVO) {
        this.vendaEstabelecimentoVO = vendaEstabelecimentoVO;
    }

    public DynamicVO getPagamentoEstabelecimentoVO() {
        return pagamentoEstabelecimentoVO;
    }

    public void setPagamentoEstabelecimentoVO(DynamicVO pagamentoEstabelecimentoVO) {
        this.pagamentoEstabelecimentoVO = pagamentoEstabelecimentoVO;
    }

    public HashMap<String, String> getPagamentoPaginacaoFilter() {
        return pagamentoPaginacaoFilter;
    }

    public void setPagamentoPaginacaoFilter(HashMap<String, String> pagamentoPaginacaoFilter) {
        this.pagamentoPaginacaoFilter = pagamentoPaginacaoFilter;
    }

    public JsonElement getPagamentoResponseBody() {
        return pagamentoResponseBody;
    }

    public void setPagamentoResponseBody(JsonElement pagamentoResponseBody) {
        this.pagamentoResponseBody = pagamentoResponseBody;
    }

    public PagamentoPojo getPagamentoPojo() {
        return pagamentoPojo;
    }

    public void setPagamentoPojo(PagamentoPojo pagamentoPojo) {
        this.pagamentoPojo = pagamentoPojo;
    }

    public PaginacaoPojo getPagamentoPaginacaoPojo() {
        return pagamentoPaginacaoPojo;
    }

    public void setPagamentoPaginacaoPojo(PaginacaoPojo pagamentoPaginacaoPojo) {
        this.pagamentoPaginacaoPojo = pagamentoPaginacaoPojo;
    }

    public String getPagamentoCnpj() {
        return pagamentoCnpj;
    }

    public void setPagamentoCnpj(String pagamentoCnpj) {
        this.pagamentoCnpj = pagamentoCnpj;
    }

    public FeedBackPojo getPagamentoFeedBackPojo() {
        return pagamentoFeedBackPojo;
    }

    public void setPagamentoFeedBackPojo(FeedBackPojo pagamentoFeedBackPojo) {
        this.pagamentoFeedBackPojo = pagamentoFeedBackPojo;
    }

    public Timestamp getPagamentoDataSolicitada() {
        return pagamentoDataSolicitada;
    }

    public void setPagamentoDataSolicitada(Timestamp pagamentoDataSolicitada) {
        this.pagamentoDataSolicitada = pagamentoDataSolicitada;
    }

    public DynamicVO getPagamentoFinVO() {
        return pagamentoFinVO;
    }

    public void setPagamentoFinVO(DynamicVO pagamentoFinVO) {
        this.pagamentoFinVO = pagamentoFinVO;
    }

    public Boolean getPagamentoBaixado() {
        return pagamentoBaixado;
    }

    public void setPagamentoBaixado(Boolean pagamentoBaixado) {
        this.pagamentoBaixado = pagamentoBaixado;
    }

    public Boolean getPagamentoConciliado() {
        return pagamentoConciliado;
    }

    public void setPagamentoConciliado(Boolean pagamentoConciliado) {
        this.pagamentoConciliado = pagamentoConciliado;
    }

    public Boolean getPagamentoLocacaoPontoVenda() {
        return pagamentoLocacaoPontoVenda;
    }

    public void setPagamentoLocacaoPontoVenda(Boolean pagamentoLocacaoPontoVenda) {
        this.pagamentoLocacaoPontoVenda = pagamentoLocacaoPontoVenda;
    }

    public Boolean getPagamentoArquivoJaCriado() {
        return pagamentoArquivoJaCriado;
    }

    public void setPagamentoArquivoJaCriado(Boolean pagamentoArquivoJaCriado) {
        this.pagamentoArquivoJaCriado = pagamentoArquivoJaCriado;
    }

    public HashMap<String, String> getCancelamentoPaginacaoFilter() {
        return cancelamentoPaginacaoFilter;
    }

    public void setCancelamentoPaginacaoFilter(HashMap<String, String> cancelamentoPaginacaoFilter) {
        this.cancelamentoPaginacaoFilter = cancelamentoPaginacaoFilter;
    }

    public FeedBackPojo getCancelamentoFeedBackPojo() {
        return cancelamentoFeedBackPojo;
    }

    public void setCancelamentoFeedBackPojo(FeedBackPojo cancelamentoFeedBackPojo) {
        this.cancelamentoFeedBackPojo = cancelamentoFeedBackPojo;
    }

    public JsonElement getCancelamentoResponseBody() {
        return cancelamentoResponseBody;
    }

    public void setCancelamentoResponseBody(JsonElement cancelamentoResponseBody) {
        this.cancelamentoResponseBody = cancelamentoResponseBody;
    }

    public Timestamp getCancelamentoData() {
        return cancelamentoData;
    }

    public void setCancelamentoData(Timestamp cancelamentoData) {
        this.cancelamentoData = cancelamentoData;
    }

    public CancelamentoPojo getCancelamentoPojo() {
        return cancelamentoPojo;
    }

    public void setCancelamentoPojo(CancelamentoPojo cancelamentoPojo) {
        this.cancelamentoPojo = cancelamentoPojo;
    }

    public Boolean getCancelamentoCancelado() {
        return cancelamentoCancelado;
    }

    public void setCancelamentoCancelado(Boolean cancelamentoCancelado) {
        this.cancelamentoCancelado = cancelamentoCancelado;
    }

    public Pagamentos getVendasNaoEnviadasPojo() {
        return vendasNaoEnviadasPojo;
    }

    public void setVendasNaoEnviadasPojo(Pagamentos vendasNaoEnviadasPojo) {
        this.vendasNaoEnviadasPojo = vendasNaoEnviadasPojo;
    }

    public FeedBackPojo getAluguelPontoVendaFeedBackPojo() {
        return aluguelPontoVendaFeedBackPojo;
    }

    public void setAluguelPontoVendaFeedBackPojo(FeedBackPojo aluguelPontoVendaFeedBackPojo) {
        this.aluguelPontoVendaFeedBackPojo = aluguelPontoVendaFeedBackPojo;
    }

    @Override
    public String toString() {
        return "ConciliacaoPojo{" +
            "geralCodEmp=" + geralCodEmp +
            ", geralCodParcAdmin=" + geralCodParcAdmin +
            ", geralNuEstabelecimento='" + geralNuEstabelecimento + '\'' +
            ", geralDtInicio=" + geralDtInicio +
            ", geralDtFim=" + geralDtFim +
            ", geralSucesso='" + geralSucesso + '\'' +
            ", geralErro=" + geralErro +
            ", geralRastreado=" + geralRastreado +
            ", geralEmpresaVO=" + geralEmpresaVO +
            ", tipoPagamento='" + tipoPagamento + '\'' +
            ", rastreioNufin=" + rastreioNufin +
            ", rastreioTid='" + rastreioTid + '\'' +
            ", rastreioParcela=" + rastreioParcela +
            ", rastreioCnpj='" + rastreioCnpj + '\'' +
            ", rastreioNsu='" + rastreioNsu + '\'' +
            ", rastreioAutorizacao=" + rastreioAutorizacao +
            ", rastreioDtVenda=" + rastreioDtVenda +
            ", rastreioVlrBruto=" + rastreioVlrBruto +
            ", vendaResponseBody='" + vendaResponseBody + '\'' +
            ", vendaEstabelecimentoVO=" + vendaEstabelecimentoVO +
            ", pagamentoEstabelecimentoVO=" + pagamentoEstabelecimentoVO +
            ", pagamentoPaginacaoFilter=" + pagamentoPaginacaoFilter +
            ", pagamentoResponseBody=" + pagamentoResponseBody +
            ", pagamentoPojo=" + pagamentoPojo +
            ", pagamentoPaginacaoPojo=" + pagamentoPaginacaoPojo +
            ", pagamentoCnpj='" + pagamentoCnpj + '\'' +
            ", pagamentoFeedBackPojo=" + pagamentoFeedBackPojo +
            ", pagamentoDataSolicitada=" + pagamentoDataSolicitada +
            ", pagamentoFinVO=" + pagamentoFinVO +
            ", pagamentoBaixado=" + pagamentoBaixado +
            ", pagamentoConciliado=" + pagamentoConciliado +
            ", pagamentoLocacaoPontoVenda=" + pagamentoLocacaoPontoVenda +
            ", pagamentoArquivoJaCriado=" + pagamentoArquivoJaCriado +
            ", cancelamentoPaginacaoFilter=" + cancelamentoPaginacaoFilter +
            ", cancelamentoFeedBackPojo=" + cancelamentoFeedBackPojo +
            ", cancelamentoResponseBody=" + cancelamentoResponseBody +
            ", cancelamentoData=" + cancelamentoData +
            ", cancelamentoPojo=" + cancelamentoPojo +
            ", cancelamentoCancelado=" + cancelamentoCancelado +
            ", vendasNaoEnviadasPojo=" + vendasNaoEnviadasPojo +
            ", aluguelPontoVendaFeedBackPojo=" + aluguelPontoVendaFeedBackPojo +
            '}';
    }

    public Boolean ehParaConciliar() {
        return ehParaConciliar;
    }

    public void setEhParaConciliar(Boolean ehParaConciliar) {
        this.ehParaConciliar = ehParaConciliar;
    }
}
