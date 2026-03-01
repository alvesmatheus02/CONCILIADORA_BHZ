package br.com.sankhya.bh.conciliadora.regra.models.pojo;


public class FeedBackPojo {
    private String mensagem;
    private Exception exception;
    private boolean sucesso;

    public String getMensagem() {
        return mensagem;
    }

    public FeedBackPojo setSucesso(String mensagem) {
        this.mensagem = mensagem;
        this.sucesso = true;
        this.exception = null;
        return this;
    }

    public FeedBackPojo setFalha(String mensagem, Exception exception) {
        this.mensagem = mensagem;
        this.sucesso = false;
        this.exception = exception;
        return this;
    }

    public boolean getSucesso() {
        return this.sucesso;
    }

    public boolean temErro(){
        return this.exception != null;
    }

    public Exception getException() {
        return exception;
    }

    @Override
    public String toString() {
        StringBuilder retorno = new StringBuilder();
        retorno.append("Sucesso: ").append(this.sucesso ? "Sim" : "Nao ").append("\n");
        retorno.append("Mensagem: ").append(this.mensagem).append("\n");
        if(!this.sucesso) retorno.append("Excecao: ").append(this.exception != null ? this.exception.getMessage() : "Sem dados.");
        return retorno.toString();
    }
}
