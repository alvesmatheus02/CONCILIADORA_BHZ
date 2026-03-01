package br.com.sankhya.bh.conciliadora.api.models.pojo;

import br.com.sankhya.bh.conciliadora.utils.SkwUtils;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Pagamentos {
    private String Estabelecimento;
    private String Empresa;
    private Boolean Cancelado;
    private Integer AdqId;
    private String Adquirente;
    private String Modalidade;
    private String Cartao;
    private BigDecimal ValorBruto;
    private BigDecimal ValorTaxa;
    private Integer Banco;
    private Object Observacao;
    private String Agencia;
    private BigDecimal ValorLiquido;
    private Object IdPagamento;
    private String Autorizacao;
    private Object ValorPago;
    private Object Pago;
    private BigDecimal PercentualTaxa;
    private String Produto;
    private Object DataPrevistaPagto;
    private Object Status;
    private Integer TotalParcelas;
    private Object DataPagamento;
    private Object OutrasDespesas;
    private String Cnpj;
    private Object Pedido;
    private String Conta;
    private String Terminal;
    private String Tid;
    private Object DataVenda;
    private String Nsu;
    private Object Cancelamento;
    private Integer Parcela;
    private Integer CodigoProduto;
    private String HoraTransacao;
    private Integer CodigoModalidade;
    private BigDecimal Id;
    private BigDecimal RefoId;
    private String ResumoVenda;
    private Boolean Rejeitado;

    public Timestamp getDataPrevistaPagto() {
        return SkwUtils.objectToTimestamp(DataPrevistaPagto);
    }

    public Timestamp getDataPagamento() {
        return SkwUtils.objectToTimestamp(DataPagamento);
    }

    public Timestamp getDataVenda(){
        return SkwUtils.objectToTimestamp(DataVenda);
    }

    public String getEstabelecimento() {
        return Estabelecimento;
    }

    public void setEstabelecimento(String estabelecimento) {
        Estabelecimento = estabelecimento;
    }

    public String getEmpresa() {
        return Empresa;
    }

    public void setEmpresa(String empresa) {
        Empresa = empresa;
    }

    public Boolean getCancelado() {
        return Cancelado;
    }

    public void setCancelado(Boolean cancelado) {
        Cancelado = cancelado;
    }

    public Integer getAdqId() {
        return AdqId;
    }

    public void setAdqId(Integer adqId) {
        AdqId = adqId;
    }

    public String getAdquirente() {
        return Adquirente;
    }

    public void setAdquirente(String adquirente) {
        Adquirente = adquirente;
    }

    public String getModalidade() {
        return Modalidade;
    }

    public void setModalidade(String modalidade) {
        Modalidade = modalidade;
    }

    public String getCartao() {
        return Cartao;
    }

    public void setCartao(String cartao) {
        Cartao = cartao;
    }

    public BigDecimal getValorBruto() {
        return ValorBruto;
    }

    public void setValorBruto(BigDecimal valorBruto) {
        ValorBruto = valorBruto;
    }

    public BigDecimal getValorTaxa() {
        return ValorTaxa;
    }

    public void setValorTaxa(BigDecimal valorTaxa) {
        ValorTaxa = valorTaxa;
    }

    public Integer getBanco() {
        return Banco;
    }

    public void setBanco(Integer banco) {
        Banco = banco;
    }

    public Object getObservacao() {
        return Observacao;
    }

    public void setObservacao(Object observacao) {
        Observacao = observacao;
    }

    public String getAgencia() {
        return Agencia;
    }

    public void setAgencia(String agencia) {
        Agencia = agencia;
    }

    public BigDecimal getValorLiquido() {
        return ValorLiquido;
    }

    public void setValorLiquido(BigDecimal valorLiquido) {
        ValorLiquido = valorLiquido;
    }

    public Object getIdPagamento() {
        return IdPagamento;
    }

    public void setIdPagamento(Object idPagamento) {
        IdPagamento = idPagamento;
    }

    public String getAutorizacao() {
        return Autorizacao;
    }

    public void setAutorizacao(String autorizacao) {
        Autorizacao = autorizacao;
    }

    public Object getValorPago() {
        return ValorPago;
    }

    public void setValorPago(Object valorPago) {
        ValorPago = valorPago;
    }

    public Object getPago() {
        return Pago;
    }

    public void setPago(Object pago) {
        Pago = pago;
    }

    public BigDecimal getPercentualTaxa() {
        return PercentualTaxa;
    }

    public void setPercentualTaxa(BigDecimal percentualTaxa) {
        PercentualTaxa = percentualTaxa;
    }

    public String getProduto() {
        return Produto;
    }

    public void setProduto(String produto) {
        Produto = produto;
    }

    public void setDataPrevistaPagto(Object dataPrevistaPagto) {
        DataPrevistaPagto = dataPrevistaPagto;
    }

    public Object getStatus() {
        return Status;
    }

    public void setStatus(Object status) {
        Status = status;
    }

    public Integer getTotalParcelas() {
        return TotalParcelas;
    }

    public void setTotalParcelas(Integer totalParcelas) {
        TotalParcelas = totalParcelas;
    }

    public void setDataPagamento(Object dataPagamento) {
        DataPagamento = dataPagamento;
    }

    public Object getOutrasDespesas() {
        return OutrasDespesas;
    }

    public void setOutrasDespesas(Object outrasDespesas) {
        OutrasDespesas = outrasDespesas;
    }

    public String getCnpj() {
        return Cnpj;
    }

    public void setCnpj(String cnpj) {
        Cnpj = cnpj;
    }

    public Object getPedido() {
        return Pedido;
    }

    public void setPedido(Object pedido) {
        Pedido = pedido;
    }

    public String getConta() {
        return Conta;
    }

    public void setConta(String conta) {
        Conta = conta;
    }

    public String getTerminal() {
        return Terminal;
    }

    public void setTerminal(String terminal) {
        Terminal = terminal;
    }

    public String getTid() {
        return Tid;
    }

    public void setTid(String tid) {
        Tid = tid;
    }

    public void setDataVenda(Object dataVenda) {
        DataVenda = dataVenda;
    }

    public String getNsu() {
        return Nsu;
    }

    public void setNsu(String nsu) {
        Nsu = nsu;
    }

    public Object getCancelamento() {
        return Cancelamento;
    }

    public void setCancelamento(Object cancelamento) {
        Cancelamento = cancelamento;
    }

    public Integer getParcela() {
        return Parcela;
    }

    public void setParcela(Integer parcela) {
        Parcela = parcela;
    }

    public Integer getCodigoProduto() {
        return CodigoProduto;
    }

    public void setCodigoProduto(Integer codigoProduto) {
        CodigoProduto = codigoProduto;
    }

    public String getHoraTransacao() {
        return HoraTransacao;
    }

    public void setHoraTransacao(String horaTransacao) {
        HoraTransacao = horaTransacao;
    }

    public Integer getCodigoModalidade() {
        return CodigoModalidade;
    }

    public void setCodigoModalidade(Integer codigoModalidade) {
        CodigoModalidade = codigoModalidade;
    }

    public BigDecimal getId() {
        return Id;
    }

    public void setId(BigDecimal id) {
        Id = id;
    }

    public BigDecimal getRefoId() {
        return RefoId;
    }

    public void setRefoId(BigDecimal refoId) {
        RefoId = refoId;
    }

    public String getResumoVenda() {
        return ResumoVenda;
    }

    public void setResumoVenda(String resumoVenda) {
        ResumoVenda = resumoVenda;
    }

    public Boolean getRejeitado() {
        return Rejeitado;
    }

    public void setRejeitado(Boolean rejeitado) {
        Rejeitado = rejeitado;
    }

    @Override
    public String toString() {
        return "Pagamentos{" +
            "Estabelecimento='" + Estabelecimento + '\'' +
            ", Empresa='" + Empresa + '\'' +
            ", Cancelado=" + Cancelado +
            ", AdqId=" + AdqId +
            ", Adquirente='" + Adquirente + '\'' +
            ", Modalidade='" + Modalidade + '\'' +
            ", Cartao='" + Cartao + '\'' +
            ", ValorBruto=" + ValorBruto +
            ", ValorTaxa=" + ValorTaxa +
            ", Banco=" + Banco +
            ", Observacao=" + Observacao +
            ", Agencia='" + Agencia + '\'' +
            ", ValorLiquido=" + ValorLiquido +
            ", IdPagamento=" + IdPagamento +
            ", Autorizacao='" + Autorizacao + '\'' +
            ", ValorPago=" + ValorPago +
            ", Pago=" + Pago +
            ", PercentualTaxa=" + PercentualTaxa +
            ", Produto='" + Produto + '\'' +
            ", DataPrevistaPagto=" + DataPrevistaPagto +
            ", Status=" + Status +
            ", TotalParcelas=" + TotalParcelas +
            ", DataPagamento=" + DataPagamento +
            ", OutrasDespesas=" + OutrasDespesas +
            ", Cnpj='" + Cnpj + '\'' +
            ", Pedido=" + Pedido +
            ", Conta='" + Conta + '\'' +
            ", Terminal='" + Terminal + '\'' +
            ", Tid='" + Tid + '\'' +
            ", DataVenda=" + DataVenda +
            ", Nsu='" + Nsu + '\'' +
            ", Cancelamento=" + Cancelamento +
            ", Parcela=" + Parcela +
            ", CodigoProduto=" + CodigoProduto +
            ", HoraTransacao='" + HoraTransacao + '\'' +
            ", CodigoModalidade=" + CodigoModalidade +
            ", Id=" + Id +
            ", RefoId=" + RefoId +
            ", ResumoVenda='" + ResumoVenda + '\'' +
            ", Rejeitado=" + Rejeitado +
            '}';
    }
}
