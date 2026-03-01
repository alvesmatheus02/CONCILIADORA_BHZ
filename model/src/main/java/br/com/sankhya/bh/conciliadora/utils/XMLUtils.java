package br.com.sankhya.bh.conciliadora.utils;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

public class XMLUtils {

    public static List<String> responseEnvioVendasToMap(String response) throws Exception {
        Document doc;
        List<String> mapRetornoXml;

        int indexIni = response.indexOf("<XmlVendaClienteResult>");
        int indexFim = response.indexOf("</XmlVendaClienteResult>");

        if(indexIni > 0 && indexFim > indexIni){

            String xmlString =
                response
                    .substring(indexIni,indexFim)
                    .replaceAll("<XmlVendaClienteResult>", "")
                    .replaceAll("</XmlVendaClienteResult>","")
                    .replaceAll("&amp;","&")
                    .replaceAll("&lt;","<")
                    .replaceAll("&gt;",">")
                    .replaceAll("&quot;","'");

            doc = convertStringToDocument(xmlString);

            mapRetornoXml = new ArrayList<String>();
            mapRetornoXml.addAll(nodeXmlToHashMap(doc, "Mensagem", null));
            mapRetornoXml.addAll(nodeXmlToHashMap(doc, "ErroArquivo", "Erro"));
            return mapRetornoXml;

        }
        mapRetornoXml = new ArrayList<>();
        mapRetornoXml.add(String.format("Retorno de vendas não pode ser tratado.%n%s", response));
        return mapRetornoXml;
    }

    public static List<String> nodeXmlToHashMap(Document doc, String nameElement, String nameAtr){
        List<String> retorno = new ArrayList<>();

        doc.getDocumentElement().normalize();
        NodeList nList = doc.getElementsByTagName(nameElement);
        for (int i = 0; i < nList.getLength(); i++) {
            Node nNode = nList.item(i);
            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                if(nameAtr == null){
                    retorno.add(nNode.getTextContent());
                }else{
                    Element elem = (Element) nNode;
                    retorno.add(elem.getAttribute(nameAtr));
                }
            }
        }

        return retorno;
    }

    public static Document convertStringToDocument(String xmlStr) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        builder = factory.newDocumentBuilder();
        return builder.parse( new InputSource( new StringReader( xmlStr ) ) );
    }

    public static String convertDocumentToString(Document doc) {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer;
        try {
            transformer = tf.newTransformer();
            // below code to remove XML declaration
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
            return writer.getBuffer().toString();
        } catch (TransformerException e) {
            e.printStackTrace();
        }

        return null;
    }
}
