package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraLogger;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.FileUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;

import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;

public class Logger extends ChainResponsability implements RegraLogger {

    private final String PATH_ARQUIVOS_ENVIO_VENDAS = "conciliadora/envio";

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if(conciliacaoPojo.getGeralErro() != null){
            gravarErroGeral(conciliacaoPojo);
        }else{
            if(conciliacaoPojo.getGeralSucesso() != null)
                gravarFeedBack(conciliacaoPojo);
        }
        return false;
    }

    @Override
    public void gravarFeedBack(ConciliacaoPojo c) throws Exception {

        criarLogEmArquivo(c, PATH_ARQUIVOS_ENVIO_VENDAS, c.getVendaResponseBody());

        HashMap<String, Object> chaves = new HashMap<>();
        chaves.put("CODEMP",c.getGeralCodEmp());
        chaves.put("CODPARCADMIN",c.getGeralCodParcAdmin());
        chaves.put("ESTABELECIMENTO",c.getGeralNuEstabelecimento());
        chaves.put("DATA", TimeStampUtils.clearTime(c.getGeralDtInicio()));

        HashMap<String, Object> values = new HashMap<>();
        values.put("RETORNO", SkwUtils.cortarString(c.getGeralSucesso(),4000).toCharArray());

        GenericDAO.updateOrCreateJape(EntityNames.AD_EST_VENDA, chaves, values);
    }

    @Override
    public void gravarErroGeral(ConciliacaoPojo c) throws Exception {
        HashMap<String, Object> values = new HashMap<>();
        values.put("REGISTRO", SkwUtils.cortarString(c.toString(), 4000).toCharArray());
        values.put("STACK", ExceptionUtils.getStack(c.getGeralErro().getException(), 4000).toCharArray());
        values.put("CODEMP",c.getGeralCodEmp());
        values.put("CODPARCADMIN",c.getGeralCodParcAdmin());
        values.put("ESTABELECIMENTO",c.getGeralNuEstabelecimento());

        GenericDAO.createJape(EntityNames.AD_LOGGER, values);
    }

    private void criarLogEmArquivo(ConciliacaoPojo c, String path, String conteudo) throws Exception {
        File f = new File(path);
        if(!f.exists())
            f.mkdirs();
        FileUtils fileUtils = new FileUtils();
        fileUtils.criarArquivo(
            String.format(
                "%s/Dia%s_Empresa%s_Est%s.xml",
                path,
                TimeStampUtils.formata(c.getGeralDtInicio(), "ddMMyyyy"),
                c.getGeralCodEmp(),
                c.getGeralNuEstabelecimento()
            ),
            conteudo
        );
    }

    @Override
    public void gravarFalha(ConciliacaoPojo conciliacaoPojo) {
    }


    public static void limparLogsObsoletos(BigDecimal dias) throws Exception {
        GenericDAO.delete(EntityNames.AD_EST_VENDA, "(dbDate() - ?) >= DATA ", dias);
    }
}
