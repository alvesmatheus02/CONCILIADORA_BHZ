package br.com.sankhya.bh.conciliadora.regra.models.pojo;

public class ErroPojo {
    private final String mensagem;
    private final Exception exception;

    public ErroPojo(String mensagem, Exception exception) {
        this.mensagem = mensagem;
        this.exception = exception;
    }

    public String getMensagem() {
        return mensagem;
    }

    public Exception getException() {
        return exception;
    }
}
