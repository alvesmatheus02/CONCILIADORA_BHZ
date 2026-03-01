package br.com.sankhya.bh.conciliadora.regra.models.pojo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class CancelamentoPojo {

    private BigDecimal IdVendaCancelada;
    private BigDecimal RefoId;
    private String Empresa;
    private BigDecimal AdqId;
    private String Adquirente;
    private String DataVenda;
    private String DataPagto;
    private String DataCancelamento;
    private BigDecimal CodigoProduto;
    private BigDecimal CodProduto;
    private String DescrProduto;
    private String Autorizacao;
    private String Nsu;
    private String Tid;
    private String TerminalVenda;
    private String ResumoVenda;
    private BigDecimal ValorBruto;
    private BigDecimal TaxaValor;
    private BigDecimal OutrasDespesas;
    private BigDecimal ValorLiquido;
    private String Estabelecimento;
    private String Cartao;
    private BigDecimal NumParcela;
    private BigDecimal TotalParcelas;
    private BigDecimal Banco;
    private String Agencia;
    private String Conta;
    private String Motivo;

    public BigDecimal getIdVendaCancelada() {
        return IdVendaCancelada;
    }

    public void setIdVendaCancelada(BigDecimal idVendaCancelada) {
        IdVendaCancelada = idVendaCancelada;
    }

    public BigDecimal getRefoId() {
        return RefoId;
    }

    public void setRefoId(BigDecimal refoId) {
        RefoId = refoId;
    }

    public String getEmpresa() {
        return Empresa;
    }

    public void setEmpresa(String empresa) {
        Empresa = empresa;
    }

    public BigDecimal getAdqId() {
        return AdqId;
    }

    public void setAdqId(BigDecimal adqId) {
        AdqId = adqId;
    }

    public String getAdquirente() {
        return Adquirente;
    }

    public void setAdquirente(String adquirente) {
        Adquirente = adquirente;
    }

    public String getDataVenda() {
        return DataVenda;
    }

    public void setDataVenda(String dataVenda) {
        DataVenda = dataVenda;
    }

    public String getDataPagto() {
        return DataPagto;
    }

    public void setDataPagto(String dataPagto) {
        DataPagto = dataPagto;
    }

    public String getDataCancelamento() {
        return DataCancelamento;
    }

    public void setDataCancelamento(String dataCancelamento) {
        DataCancelamento = dataCancelamento;
    }

    public BigDecimal getCodigoProduto() {
        return CodigoProduto;
    }

    public void setCodigoProduto(BigDecimal codigoProduto) {
        CodigoProduto = codigoProduto;
    }

    public BigDecimal getCodProduto() {
        return CodProduto;
    }

    public void setCodProduto(BigDecimal codProduto) {
        CodProduto = codProduto;
    }

    public String getDescrProduto() {
        return DescrProduto;
    }

    public void setDescrProduto(String descrProduto) {
        DescrProduto = descrProduto;
    }

    public String getAutorizacao() {
        return Autorizacao;
    }

    public void setAutorizacao(String autorizacao) {
        Autorizacao = autorizacao;
    }

    public String getNsu() {
        return Nsu;
    }

    public void setNsu(String nsu) {
        Nsu = nsu;
    }

    public String getTid() {
        return Tid;
    }

    public void setTid(String tid) {
        Tid = tid;
    }

    public String getTerminalVenda() {
        return TerminalVenda;
    }

    public void setTerminalVenda(String terminalVenda) {
        TerminalVenda = terminalVenda;
    }

    public String getResumoVenda() {
        return ResumoVenda;
    }

    public void setResumoVenda(String resumoVenda) {
        ResumoVenda = resumoVenda;
    }

    public BigDecimal getValorBruto() {
        return ValorBruto;
    }

    public void setValorBruto(BigDecimal valorBruto) {
        ValorBruto = valorBruto;
    }

    public BigDecimal getTaxaValor() {
        return TaxaValor;
    }

    public void setTaxaValor(BigDecimal taxaValor) {
        TaxaValor = taxaValor;
    }

    public BigDecimal getOutrasDespesas() {
        return OutrasDespesas;
    }

    public void setOutrasDespesas(BigDecimal outrasDespesas) {
        OutrasDespesas = outrasDespesas;
    }

    public BigDecimal getValorLiquido() {
        return ValorLiquido;
    }

    public void setValorLiquido(BigDecimal valorLiquido) {
        ValorLiquido = valorLiquido;
    }

    public String getEstabelecimento() {
        return Estabelecimento;
    }

    public void setEstabelecimento(String estabelecimento) {
        Estabelecimento = estabelecimento;
    }

    public String getCartao() {
        return Cartao;
    }

    public void setCartao(String cartao) {
        Cartao = cartao;
    }

    public BigDecimal getNumParcela() {
        return NumParcela;
    }

    public void setNumParcela(BigDecimal numParcela) {
        NumParcela = numParcela;
    }

    public BigDecimal getTotalParcelas() {
        return TotalParcelas;
    }

    public void setTotalParcelas(BigDecimal totalParcelas) {
        TotalParcelas = totalParcelas;
    }

    public BigDecimal getBanco() {
        return Banco;
    }

    public void setBanco(BigDecimal banco) {
        Banco = banco;
    }

    public String getAgencia() {
        return Agencia;
    }

    public void setAgencia(String agencia) {
        Agencia = agencia;
    }

    public String getConta() {
        return Conta;
    }

    public void setConta(String conta) {
        Conta = conta;
    }

    public String getMotivo() {
        return Motivo;
    }

    public void setMotivo(String motivo) {
        Motivo = motivo;
    }

    @Override
    public String toString() {
        return "CancelamentoPojo{" +
            "IdVendaCancelada=" + IdVendaCancelada +
            ", RefoId=" + RefoId +
            ", Empresa='" + Empresa + '\'' +
            ", AdqId=" + AdqId +
            ", Adquirente='" + Adquirente + '\'' +
            ", DataVenda='" + DataVenda + '\'' +
            ", DataPagto='" + DataPagto + '\'' +
            ", DataCancelamento='" + DataCancelamento + '\'' +
            ", CodigoProduto=" + CodigoProduto +
            ", CodProduto=" + CodProduto +
            ", DescrProduto='" + DescrProduto + '\'' +
            ", Autorizacao='" + Autorizacao + '\'' +
            ", Nsu='" + Nsu + '\'' +
            ", Tid='" + Tid + '\'' +
            ", TerminalVenda='" + TerminalVenda + '\'' +
            ", ResumoVenda='" + ResumoVenda + '\'' +
            ", ValorBruto=" + ValorBruto +
            ", TaxaValor=" + TaxaValor +
            ", OutrasDespesas=" + OutrasDespesas +
            ", ValorLiquido=" + ValorLiquido +
            ", Estabelecimento='" + Estabelecimento + '\'' +
            ", Cartao='" + Cartao + '\'' +
            ", NumParcela=" + NumParcela +
            ", TotalParcelas=" + TotalParcelas +
            ", Banco=" + Banco +
            ", Agencia='" + Agencia + '\'' +
            ", Conta='" + Conta + '\'' +
            ", Motivo='" + Motivo + '\'' +
            '}';
    }
}
