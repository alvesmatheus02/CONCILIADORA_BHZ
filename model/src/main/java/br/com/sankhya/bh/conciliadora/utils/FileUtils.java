package br.com.sankhya.bh.conciliadora.utils;

import br.com.sankhya.modelcore.util.MGECoreParameter;

import java.io.File;
import java.io.FileWriter;

public class FileUtils {

    private String pathBase;

    public FileUtils() throws Exception {
        try{
            this.pathBase = MGECoreParameter.getParameterAsString("SERVDIRMOD");
            if(!this.pathBase.endsWith("/"))
                this.pathBase += "/";
        }catch (Exception e){
            ExceptionUtils.disparaErro( "Erro ao capturar o parâmetro SERVDIRMOD.%n", e.getMessage());
        }
    }

    public boolean criarArquivo(String pathArquivo, String conteudo) throws Exception {
        File file;
        FileWriter arq = null;
        String pathCompleto;
        try{
            pathCompleto = String.format("%s%s",this.pathBase, pathArquivo);
            file = new File(pathCompleto);
            if(file.getParentFile().exists()){
                file.getParentFile().mkdirs();
            }
            arq = new FileWriter(file);
            arq.write(conteudo);
            return true;
        }catch (Exception e){
            ExceptionUtils.disparaErro("Erro ao gerar arquivo no repositório local. - %s", e.getMessage());
        }finally {
            if(arq != null ) arq.close();
        }
        return false;
    }
}
