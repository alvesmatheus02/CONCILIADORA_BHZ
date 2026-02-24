package br.com.sankhya.bh.conciliadora.api.models.pojo;

import com.squareup.moshi.Json;

public class VendaSistema {

	@Json(name = "Empresa")
	private String empresa;

	@Json(name = "NroParcela")
	private Integer nroParcela;

	@Json(name = "Divergencia")
	private String divergencia;

	@Json(name = "AdqId")
	private Integer adqId;

	@Json(name = "DataPagto")
	private Object dataPagto;

	@Json(name = "Adquirente")
	private String adquirente;

	@Json(name = "ValorBruto")
	private Object valorBruto;

	@Json(name = "Taxa")
	private Object taxa;

	@Json(name = "CodigoMeioCaptura")
	private Integer codigoMeioCaptura;

	@Json(name = "ValorLiquido")
	private Object valorLiquido;

	@Json(name = "IdPagamento")
	private String idPagamento;

	@Json(name = "Autorizacao")
	private String autorizacao;

	@Json(name = "MeioCaptura")
	private String meioCaptura;

	@Json(name = "ValorPago")
	private Object valorPago;

	@Json(name = "SistemaCliente")
	private Object sistemaCliente;

	@Json(name = "Produto")
	private String produto;

	@Json(name = "ProdutoCliente")
	private String produtoCliente;

	@Json(name = "DataPrevistaPagto")
	private String dataPrevistaPagto;

	@Json(name = "Status")
	private Integer status;

	@Json(name = "TotalParcelas")
	private Integer totalParcelas;

	@Json(name = "Cnpj")
	private String cnpj;

	@Json(name = "Terminal")
	private Object terminal;

	@Json(name = "Tid")
	private String tid;

	@Json(name = "CodigoSistemaCliente")
	private Object codigoSistemaCliente;

	@Json(name = "Lote")
	private Integer lote;

	@Json(name = "DataVenda")
	private String dataVenda;

	@Json(name = "Nsu")
	private String nsu;

	@Json(name = "Antecipado")
	private Object antecipado;

	@Json(name = "CodigoProduto")
	private Integer codigoProduto;

	@Json(name = "Id")
	private Long id;

	@Json(name = "RefoId")
	private Integer refoId;

	public String getEmpresa(){
		return empresa;
	}

	public void setEmpresa(String empresa){
		this.empresa = empresa;
	}

	public Integer getNroParcela(){
		return nroParcela;
	}

	public void setNroParcela(Integer nroParcela){
		this.nroParcela = nroParcela;
	}

	public String getDivergencia(){
		return divergencia;
	}

	public void setDivergencia(String divergencia){
		this.divergencia = divergencia;
	}

	public Integer getAdqId(){
		return adqId;
	}

	public void setAdqId(Integer adqId){
		this.adqId = adqId;
	}

	public Object getDataPagto(){
		return dataPagto;
	}

	public void setDataPagto(Object dataPagto){
		this.dataPagto = dataPagto;
	}

	public String getAdquirente(){
		return adquirente;
	}

	public void setAdquirente(String adquirente){
		this.adquirente = adquirente;
	}

	public Object getValorBruto(){
		return valorBruto;
	}

	public void setValorBruto(Object valorBruto){
		this.valorBruto = valorBruto;
	}

	public Object getTaxa(){
		return taxa;
	}

	public void setTaxa(Object taxa){
		this.taxa = taxa;
	}

	public Integer getCodigoMeioCaptura(){
		return codigoMeioCaptura;
	}

	public void setCodigoMeioCaptura(Integer codigoMeioCaptura){
		this.codigoMeioCaptura = codigoMeioCaptura;
	}

	public Object getValorLiquido(){
		return valorLiquido;
	}

	public void setValorLiquido(Object valorLiquido){
		this.valorLiquido = valorLiquido;
	}

	public String getIdPagamento(){
		return idPagamento;
	}

	public void setIdPagamento(String idPagamento){
		this.idPagamento = idPagamento;
	}

	public String getAutorizacao(){
		return autorizacao;
	}

	public void setAutorizacao(String autorizacao){
		this.autorizacao = autorizacao;
	}

	public String getMeioCaptura(){
		return meioCaptura;
	}

	public void setMeioCaptura(String meioCaptura){
		this.meioCaptura = meioCaptura;
	}

	public Object getValorPago(){
		return valorPago;
	}

	public void setValorPago(Object valorPago){
		this.valorPago = valorPago;
	}

	public Object getSistemaCliente(){
		return sistemaCliente;
	}

	public void setSistemaCliente(Object sistemaCliente){
		this.sistemaCliente = sistemaCliente;
	}

	public String getProduto(){
		return produto;
	}

	public void setProduto(String produto){
		this.produto = produto;
	}

	public String getProdutoCliente(){
		return produtoCliente;
	}

	public void setProdutoCliente(String produtoCliente){
		this.produtoCliente = produtoCliente;
	}

	public String getDataPrevistaPagto(){
		return dataPrevistaPagto;
	}

	public void setDataPrevistaPagto(String dataPrevistaPagto){
		this.dataPrevistaPagto = dataPrevistaPagto;
	}

	public Integer getStatus(){
		return status;
	}

	public void setStatus(Integer status){
		this.status = status;
	}

	public Integer getTotalParcelas(){
		return totalParcelas;
	}

	public void setTotalParcelas(Integer totalParcelas){
		this.totalParcelas = totalParcelas;
	}

	public String getCnpj(){
		return cnpj;
	}

	public void setCnpj(String cnpj){
		this.cnpj = cnpj;
	}

	public Object getTerminal(){
		return terminal;
	}

	public void setTerminal(Object terminal){
		this.terminal = terminal;
	}

	public String getTid(){
		return tid;
	}

	public void setTid(String tid){
		this.tid = tid;
	}

	public Object getCodigoSistemaCliente(){
		return codigoSistemaCliente;
	}

	public void setCodigoSistemaCliente(Object codigoSistemaCliente){
		this.codigoSistemaCliente = codigoSistemaCliente;
	}

	public Integer getLote(){
		return lote;
	}

	public void setLote(Integer lote){
		this.lote = lote;
	}

	public String getDataVenda(){
		return dataVenda;
	}

	public void setDataVenda(String dataVenda){
		this.dataVenda = dataVenda;
	}

	public String getNsu(){
		return nsu;
	}

	public void setNsu(String nsu){
		this.nsu = nsu;
	}

	public Object getAntecipado(){
		return antecipado;
	}

	public void setAntecipado(Object antecipado){
		this.antecipado = antecipado;
	}

	public Integer getCodigoProduto(){
		return codigoProduto;
	}

	public void setCodigoProduto(Integer codigoProduto){
		this.codigoProduto = codigoProduto;
	}

	public Long getId(){
		return id;
	}

	public void setId(Long id){
		this.id = id;
	}

	public Integer getRefoId(){
		return refoId;
	}

	public void setRefoId(Integer refoId){
		this.refoId = refoId;
	}

	@Override
 	public String toString(){
		return
			"ValueItem{" +
			"empresa = '" + empresa + '\'' +
			",nroParcela = '" + nroParcela + '\'' +
			",divergencia = '" + divergencia + '\'' +
			",adqId = '" + adqId + '\'' +
			",dataPagto = '" + dataPagto + '\'' +
			",adquirente = '" + adquirente + '\'' +
			",valorBruto = '" + valorBruto + '\'' +
			",taxa = '" + taxa + '\'' +
			",codigoMeioCaptura = '" + codigoMeioCaptura + '\'' +
			",valorLiquido = '" + valorLiquido + '\'' +
			",idPagamento = '" + idPagamento + '\'' +
			",autorizacao = '" + autorizacao + '\'' +
			",meioCaptura = '" + meioCaptura + '\'' +
			",valorPago = '" + valorPago + '\'' +
			",sistemaCliente = '" + sistemaCliente + '\'' +
			",produto = '" + produto + '\'' +
			",produtoCliente = '" + produtoCliente + '\'' +
			",dataPrevistaPagto = '" + dataPrevistaPagto + '\'' +
			",status = '" + status + '\'' +
			",totalParcelas = '" + totalParcelas + '\'' +
			",cnpj = '" + cnpj + '\'' +
			",terminal = '" + terminal + '\'' +
			",tid = '" + tid + '\'' +
			",codigoSistemaCliente = '" + codigoSistemaCliente + '\'' +
			",lote = '" + lote + '\'' +
			",dataVenda = '" + dataVenda + '\'' +
			",nsu = '" + nsu + '\'' +
			",antecipado = '" + antecipado + '\'' +
			",codigoProduto = '" + codigoProduto + '\'' +
			",id = '" + id + '\'' +
			",refoId = '" + refoId + '\'' +
			"}";
		}
}
