package br.com.sankhya.bh.conciliadora.regra.models.pojo;

import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.jape.vo.DynamicVO;
import com.sankhya.util.TimeUtils;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;

public class VendasPojo {
    private final String idEmpresa;
    private final String sSenha;
    private final String dataInicial;
    private final String dataFinal;
    private final String versao;
    private final String lote;
    private final String nomeSistema;
    private final Collection<Registro> sDadosXML;

    public VendasPojo(Timestamp dataIni, Timestamp dataFin, Collection<DynamicVO> vendas, DynamicVO estVO) {
        this.idEmpresa = estVO.asBigDecimalOrZero("IDEMP").toString();
        this.sSenha = estVO.asString("SENHAEMP");
        this.versao = Constantes.VERSAO_LAYOUT_ENVIO_VENDAS;
        this.lote = String.valueOf(estVO.asBigDecimal("CODPARCADMIN"));
        this.nomeSistema = "Sankhya-Om";

        this.dataInicial = TimeUtils.formataDDMMYYYY(dataIni == null ? TimeUtils.getNow() : dataIni);
        this.dataFinal = TimeUtils.formataDDMMYYYY(dataFin == null ? TimeUtils.getNow() : dataFin);

        this.sDadosXML = new ArrayList<>();

        vendas.forEach( venda -> sDadosXML.add(new Registro(venda)));

    }

    public class Registro {
        final BigDecimal produto;
        final String descricaoTipoProduto;
        final String codigoAutorizacao;
        final String dataVenda;
        final String dataVencimento;
        final BigDecimal valorVendaParcela;
        final BigDecimal valorLiquidoParcela;
        final BigDecimal totalVenda;
        final BigDecimal taxa;
        final String parcela;
        final BigDecimal totalDeParcelas;
        final String nsu;
        final BigDecimal meioCaptura;
        final String tid;
        final BigDecimal nuFin;
        final BigDecimal operadora;
        final String modalidade;

        public Registro(DynamicVO venda){
            this.produto = SkwUtils.objectToBigDecimal(venda.getProperty("PRODUTO"));
            this.descricaoTipoProduto = venda.asString("DESCRICAOTIPOPRODUTO");
            this.codigoAutorizacao = venda.asString("CODIGOAUTORIZACAO");
            this.dataVenda = venda.asString("DATAVENDA");
            this.dataVencimento = venda.asString("DATAVENCIMENTO");
            this.valorVendaParcela = SkwUtils.objectToBigDecimal(venda.getProperty("VALORVENDAPARCELA"));
            this.valorLiquidoParcela = SkwUtils.objectToBigDecimal(venda.getProperty("VALORLIQUIDOPARCELA"));
            this.totalVenda = SkwUtils.objectToBigDecimal(venda.getProperty("TOTALVENDA"));
            this.taxa = SkwUtils.objectToBigDecimal(venda.getProperty("TAXA"));
            this.parcela = SkwUtils.objectToString(venda.getProperty("PARCELA"));
            this.totalDeParcelas = SkwUtils.objectToBigDecimal(venda.getProperty("TOTALDEPARCELAS"));
            this.nsu = venda.asString("NSU") == null ? "" :  venda.asString("NSU");
            this.meioCaptura = SkwUtils.objectToBigDecimal(venda.getProperty("MEIOCAPTURA"));
            this.nuFin = SkwUtils.objectToBigDecimal(venda.getProperty("IDENTIFICADORPAGAMENTO"));
            this.tid = venda.asString("TID") == null ? "" :  venda.asString("TID");
            this.operadora = SkwUtils.objectToBigDecimal(venda.getProperty("OPERADORA"));
            this.modalidade = venda.asString("MODALIDADE");
        }
    }

    public String toXmlString(){
        StringBuilder xml = new StringBuilder();
        xml
                .append("<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:ns1=\"http://tempuri.org/\" xmlns:ns2=\"https://webservice.conciliadora.com.br/WSConciliadoraCliente/WSCACliente.svc?singleWsdl\">\n")
                .append("    <SOAP-ENV:Body>\n")
                .append("        <ns1:XmlVendaCliente>\n")
                .append("\t        <ns1:idEmpresa>").append(this.idEmpresa).append("</ns1:idEmpresa>\n")
                .append("\t        <ns1:sSenha>").append(this.sSenha).append("</ns1:sSenha>\n")
                .append("\t        <ns1:sDadosXML>\n")
                .append("\t        &lt;registros&gt;\n")
                .append("                &lt;cabecalho&gt;\n")
                .append("                    &lt;Empresa&gt;").append(this.idEmpresa).append("&lt;/Empresa&gt;\n")
                .append("                    &lt;DataInicial&gt;").append(this.dataInicial).append("&lt;/DataInicial&gt;\n")
                .append("                    &lt;DataFinal&gt;").append(this.dataFinal).append("&lt;/DataFinal&gt;\n")
                .append("                    &lt;Versao&gt;").append(this.versao).append("&lt;/Versao&gt;\n")
                .append("                    &lt;Lote&gt;").append(this.lote).append("&lt;/Lote&gt;\n")
                .append("                    &lt;NomeSistema&gt;").append(this.nomeSistema).append("&lt;/NomeSistema&gt;\n")
                .append("                &lt;/cabecalho&gt;\n");

        for(Registro registro : sDadosXML){
            xml
                .append("                &lt;registro&gt;\n")
                .append("                    &lt;Produto&gt;").append(registro.produto).append("&lt;/Produto&gt;\n")
                .append("                    &lt;CodigoAutorizacao&gt;").append(registro.codigoAutorizacao).append("&lt;/CodigoAutorizacao&gt;\n")
                .append("                    &lt;IdentificadorPagamento&gt;").append(registro.nuFin).append("&lt;/IdentificadorPagamento&gt;\n")
                .append("                    &lt;DescricaoTipoProduto&gt;").append(registro.descricaoTipoProduto).append("&lt;/DescricaoTipoProduto&gt;\n")
                .append("                    &lt;DataVenda&gt;").append(registro.dataVenda).append("&lt;/DataVenda&gt;\n")
                .append("                    &lt;DataVencimento&gt;").append(registro.dataVencimento).append("&lt;/DataVencimento&gt;\n")
                .append("                    &lt;ValorVendaParcela&gt;").append(registro.valorVendaParcela).append("&lt;/ValorVendaParcela&gt;\n")
                .append("                    &lt;ValorLiquidoParcela&gt;").append(registro.valorLiquidoParcela).append("&lt;/ValorLiquidoParcela&gt;\n")
                .append("                    &lt;TotalVenda&gt;").append(registro.totalVenda).append("&lt;/TotalVenda&gt;\n")
                .append("                    &lt;Taxa&gt;").append(registro.taxa).append("&lt;/Taxa&gt;\n")
                .append("                    &lt;Parcela&gt;").append(registro.parcela).append("&lt;/Parcela&gt;\n")
                .append("                    &lt;TotalDeParcelas&gt;").append(registro.totalDeParcelas).append("&lt;/TotalDeParcelas&gt;\n")
                .append("                    &lt;NSU&gt;").append(registro.nsu).append("&lt;/NSU&gt;\n")
                .append("                    &lt;TID&gt;").append(registro.tid).append("&lt;/TID&gt;\n")
                .append("                    &lt;MeioCaptura&gt;").append(registro.meioCaptura).append("&lt;/MeioCaptura&gt;\n")
                .append("                    &lt;Operadora&gt;").append(registro.operadora).append("&lt;/Operadora&gt;\n")
                .append("                    &lt;Modalidade&gt;").append(registro.modalidade).append("&lt;/Modalidade&gt;\n")
                .append("                &lt;/registro&gt;\n");
        }

        xml
                .append("            &lt;/registros&gt;\n")
                .append("            </ns1:sDadosXML>\n")
                .append("        </ns1:XmlVendaCliente>\n")
                .append("    </SOAP-ENV:Body>\n")
                .append("</SOAP-ENV:Envelope>");

        return xml.toString();
    }
}
