package br.com.sankhya.bh.conciliadora.regra.commons.interfaces;

import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;

public interface RegraLogger {
    void gravarFeedBack(ConciliacaoPojo conciliacaoPojo) throws Exception;
    void gravarFalha(ConciliacaoPojo conciliacaoPojo) throws Exception;
    void gravarErroGeral(ConciliacaoPojo conciliacaoPojo) throws Exception;
}
