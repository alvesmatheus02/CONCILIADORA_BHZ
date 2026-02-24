package br.com.sankhya.bh.conciliadora.regra.models.pojo;


import br.com.sankhya.bh.conciliadora.utils.SkwUtils;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PagamentoPojo {

    BigDecimal Id;
    String IdPagamento;
    BigDecimal RefoId;
    String Empresa;
    String Estabelecimento;
    String Cnpj;
    String DataPagamento;
    String DataPrevistaPagamento;
    String DataVenda;
    BigDecimal AdqId;
    String Adquirente;
    String Autorizacao;
    String Nsu;
    String Tid;
    BigDecimal Parcela;
    BigDecimal TotalParcelas;
    BigDecimal CodigoProduto;
    String Produto;
    String ResumoVenda;
    BigDecimal ValorBruto;
    BigDecimal Taxa;
    BigDecimal ValorLiquido;
    boolean IdtAntecipacao;
    BigDecimal Banco;
    String Agencia;
    String Conta;
    String Terminal;
    BigDecimal IdTipoTransacao;
    String TipoTransacao;
    BigDecimal iDStatus;
    String Status;
    String Divergencias;
    BigDecimal ValorLiquidoVenda;
    String Observacao;
    String MotivoAjuste;
    BigDecimal ValorTaxaAntecipacao;
    BigDecimal TaxaAntecipacao;
    BigDecimal TaxaAntecipacaoMensal;
    BigDecimal ValorTaxa;
    String ContaAdquirente;
    BigDecimal IdModalidade;
    String Modalidade;

    private Timestamp toTimestamp(String data) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date parsedDate = dateFormat.parse(data);
        return new java.sql.Timestamp(parsedDate.getTime());
    }

    public BigDecimal getId() {
        return Id;
    }

    public void setId(BigDecimal id) {
        Id = id;
    }

    public String getIdPagamento() {
        return IdPagamento;
    }

    public void setIdPagamento(String idPagamento) {
        IdPagamento = idPagamento;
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

    public String getEstabelecimento() {
        return Estabelecimento;
    }

    public void setEstabelecimento(String estabelecimento) {
        Estabelecimento = estabelecimento;
    }

    public String getCnpj() {
        return Cnpj;
    }

    public void setCnpj(String cnpj) {
        Cnpj = cnpj;
    }

    public Timestamp getDataPagamento(){
        return SkwUtils.objectToTimestamp(DataPagamento);
    }

    public void setDataPagamento(String dataPagamento) {
        DataPagamento = dataPagamento;
    }

    public String getDataPrevistaPagamento() {
        return DataPrevistaPagamento;
    }

    public void setDataPrevistaPagamento(String dataPrevistaPagamento) {
        DataPrevistaPagamento = dataPrevistaPagamento;
    }

    public String getDataVenda() {
        return DataVenda;
    }

    public void setDataVenda(String dataVenda) {
        DataVenda = dataVenda;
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

    public BigDecimal getParcela() {
        return Parcela;
    }

    public void setParcela(BigDecimal parcela) {
        Parcela = parcela;
    }

    public BigDecimal getTotalParcelas() {
        return TotalParcelas;
    }

    public void setTotalParcelas(BigDecimal totalParcelas) {
        TotalParcelas = totalParcelas;
    }

    public BigDecimal getCodigoProduto() {
        return CodigoProduto;
    }

    public void setCodigoProduto(BigDecimal codigoProduto) {
        CodigoProduto = codigoProduto;
    }

    public String getProduto() {
        return Produto;
    }

    public void setProduto(String produto) {
        Produto = produto;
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

    public BigDecimal getTaxa() {
        return Taxa;
    }

    public void setTaxa(BigDecimal taxa) {
        Taxa = taxa;
    }

    public BigDecimal getValorLiquido() {
        return ValorLiquido;
    }

    public void setValorLiquido(BigDecimal valorLiquido) {
        ValorLiquido = valorLiquido;
    }

    public boolean isIdtAntecipacao() {
        return IdtAntecipacao;
    }

    public void setIdtAntecipacao(boolean idtAntecipacao) {
        IdtAntecipacao = idtAntecipacao;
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

    public String getTerminal() {
        return Terminal;
    }

    public void setTerminal(String terminal) {
        Terminal = terminal;
    }

    public BigDecimal getIdTipoTransacao() {
        return IdTipoTransacao;
    }

    public void setIdTipoTransacao(BigDecimal idTipoTransacao) {
        IdTipoTransacao = idTipoTransacao;
    }

    public String getTipoTransacao() {
        return TipoTransacao;
    }

    public void setTipoTransacao(String tipoTransacao) {
        TipoTransacao = tipoTransacao;
    }

    public BigDecimal getiDStatus() {
        return iDStatus;
    }

    public void setiDStatus(BigDecimal iDStatus) {
        this.iDStatus = iDStatus;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public String getDivergencias() {
        return Divergencias;
    }

    public void setDivergencias(String divergencias) {
        Divergencias = divergencias;
    }

    public BigDecimal getValorLiquidoVenda() {
        return ValorLiquidoVenda;
    }

    public void setValorLiquidoVenda(BigDecimal valorLiquidoVenda) {
        ValorLiquidoVenda = valorLiquidoVenda;
    }

    public String getObservacao() {
        return Observacao;
    }

    public void setObservacao(String observacao) {
        Observacao = observacao;
    }

    public String getMotivoAjuste() {
        return MotivoAjuste;
    }

    public void setMotivoAjuste(String motivoAjuste) {
        MotivoAjuste = motivoAjuste;
    }

    public BigDecimal getValorTaxaAntecipacao() {
        return ValorTaxaAntecipacao;
    }

    public void setValorTaxaAntecipacao(BigDecimal valorTaxaAntecipacao) {
        ValorTaxaAntecipacao = valorTaxaAntecipacao;
    }

    public BigDecimal getTaxaAntecipacao() {
        return TaxaAntecipacao;
    }

    public void setTaxaAntecipacao(BigDecimal taxaAntecipacao) {
        TaxaAntecipacao = taxaAntecipacao;
    }

    public BigDecimal getTaxaAntecipacaoMensal() {
        return TaxaAntecipacaoMensal;
    }

    public void setTaxaAntecipacaoMensal(BigDecimal taxaAntecipacaoMensal) {
        TaxaAntecipacaoMensal = taxaAntecipacaoMensal;
    }

    public BigDecimal getValorTaxa() {
        return ValorTaxa;
    }

    public void setValorTaxa(BigDecimal valorTaxa) {
        ValorTaxa = valorTaxa;
    }

    public String getContaAdquirente() {
        return ContaAdquirente;
    }

    public void setContaAdquirente(String contaAdquirente) {
        ContaAdquirente = contaAdquirente;
    }

    public BigDecimal getIdModalidade() {
        return IdModalidade;
    }

    public void setIdModalidade(BigDecimal idModalidade) {
        IdModalidade = idModalidade;
    }

    public String getModalidade() {
        return Modalidade;
    }

    public void setModalidade(String modalidade) {
        Modalidade = modalidade;
    }

    @Override
    public String toString() {
        return "PagamentoPojo{" +
            "Id=" + Id +
            ", IdPagamento='" + IdPagamento + '\'' +
            ", RefoId=" + RefoId +
            ", Empresa='" + Empresa + '\'' +
            ", Estabelecimento='" + Estabelecimento + '\'' +
            ", Cnpj='" + Cnpj + '\'' +
            ", DataPagamento='" + DataPagamento + '\'' +
            ", DataPrevistaPagamento='" + DataPrevistaPagamento + '\'' +
            ", DataVenda='" + DataVenda + '\'' +
            ", AdqId=" + AdqId +
            ", Adquirente='" + Adquirente + '\'' +
            ", Autorizacao='" + Autorizacao + '\'' +
            ", Nsu='" + Nsu + '\'' +
            ", Tid='" + Tid + '\'' +
            ", Parcela=" + Parcela +
            ", TotalParcelas=" + TotalParcelas +
            ", CodigoProduto=" + CodigoProduto +
            ", Produto='" + Produto + '\'' +
            ", ResumoVenda='" + ResumoVenda + '\'' +
            ", ValorBruto=" + ValorBruto +
            ", Taxa=" + Taxa +
            ", ValorLiquido=" + ValorLiquido +
            ", IdtAntecipacao=" + IdtAntecipacao +
            ", Banco=" + Banco +
            ", Agencia='" + Agencia + '\'' +
            ", Conta='" + Conta + '\'' +
            ", Terminal='" + Terminal + '\'' +
            ", IdTipoTransacao=" + IdTipoTransacao +
            ", TipoTransacao='" + TipoTransacao + '\'' +
            ", iDStatus=" + iDStatus +
            ", Status='" + Status + '\'' +
            ", Divergencias='" + Divergencias + '\'' +
            ", ValorLiquidoVenda=" + ValorLiquidoVenda +
            ", Observacao='" + Observacao + '\'' +
            ", MotivoAjuste='" + MotivoAjuste + '\'' +
            ", ValorTaxaAntecipacao=" + ValorTaxaAntecipacao +
            ", TaxaAntecipacao=" + TaxaAntecipacao +
            ", TaxaAntecipacaoMensal=" + TaxaAntecipacaoMensal +
            ", ValorTaxa=" + ValorTaxa +
            ", ContaAdquirente='" + ContaAdquirente + '\'' +
            ", IdModalidade=" + IdModalidade +
            ", Modalidade='" + Modalidade + '\'' +
            '}';
    }

}

