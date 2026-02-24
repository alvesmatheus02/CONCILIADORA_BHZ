package br.com.sankhya.bh.conciliadora.utils;

import br.com.sankhya.extensions.actionbutton.ContextoAcao;

import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;

public class ExceptionUtils {
    public static String getStack(Exception ex){
        StringWriter errors = new StringWriter();
        ex.printStackTrace(new PrintWriter(errors));
        return errors.toString();
    }

    public static String getStack(Exception ex, int tamanho){
        String stack = getStack(ex);
        if(stack.length() > tamanho){
            return stack.substring(0,(tamanho - 1));
        }
        return stack;
    }

    public static void disparaErro(String format, Object ... args) throws Exception {
        throw new Exception(String.format(format, args));
    }

    public static void disparaErro(Exception e) throws Exception {
        throw new Exception(e);
    }

    public static void disparaMensagem(ContextoAcao contexto, String mensagem){
        StringBuilder mensagemTratada = new StringBuilder();
        mensagemTratada.append("<font size='12'>");
        mensagemTratada.append("<div style='text-align:center;' >");
        mensagemTratada.append("<br><br>").append("<b>").append("----------- Aviso -------------").append("</b>");
        mensagemTratada.append("</font>");
        mensagemTratada.append("<br>").append("<br>");
        mensagemTratada.append("<font size='11'>");
        mensagemTratada.append(mensagem);
        mensagemTratada.append("</div>");
        mensagemTratada.append("<br>").append("<br>");
        mensagemTratada.append("<font>");

        contexto.setMensagemRetorno(mensagemTratada.toString());
    }

    public static void verificaNuloOuLevantaExcecao(Object valor, String mensagem, Object... params){
        if(valor == null)
            throw new IllegalStateException(String.format(mensagem, params));
    }
}
