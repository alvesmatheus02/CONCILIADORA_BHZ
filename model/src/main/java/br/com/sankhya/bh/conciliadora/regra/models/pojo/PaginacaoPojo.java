package br.com.sankhya.bh.conciliadora.regra.models.pojo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PaginacaoPojo {
    private static final int REGISTROS_POR_PAGINA = 500;

    /**
     * Representa o nro. da linhas a serem buscadas.
     * Exemplo:
     * Similar ao rownum no banco oracle.
     * ROWNUM <= top
     */
    private final Integer top;
    /**
     * Representa o a quantidade de registros a pular.
     * Exemplo: Similar ao rownum no banco oracle.
     * ROWNUM > skip
     */
    private Integer skip;
    /**
     * Quantidade total de registros a serem paginados.
     */
    private Integer qtdRegistros;
    /**
     * Quantidade total de paginas a serem paginadas.
     */
    private Integer qtdPaginasPendentes;
    /**
     * Se a paginal atual eh ou nao a primeira.
     */
    private Boolean primeiraPagina;

    public PaginacaoPojo(Integer top) {
        this.primeiraPagina = true;
        this.top = top;
        this.skip = 0;
        this.qtdRegistros = 0;
    }

    public PaginacaoPojo() {
        this(REGISTROS_POR_PAGINA);
    }

    public boolean temRegistros(){
        return qtdRegistros > 0;
    }

    /**
     * Verifica e aponta para a proxima pagina.
     * Exemplo: next do ResultSet.
     */
    public boolean next(){
        if(qtdPaginasPendentes > 0){
            if(primeiraPagina){
                primeiraPagina = false;
                skip = 0;
            }else{
                skip += top;
            }
            qtdPaginasPendentes--;
            return true;
        }
        return false;
    }

    public void setQtdRegistros(Integer totalRegistros) {
        BigDecimal paginasPorRegistro = BigDecimal.valueOf(totalRegistros.floatValue() / top.floatValue());
        this.qtdPaginasPendentes = paginasPorRegistro.setScale(0,RoundingMode.UP).intValue();
        this.qtdRegistros = totalRegistros;
    }

    public Integer getTopAtual(){
        return top;
    }

    public Integer getSkipAtual(){
        return skip;
    }

    public Integer getQtdRegistros() {
        return qtdRegistros;
    }
}

