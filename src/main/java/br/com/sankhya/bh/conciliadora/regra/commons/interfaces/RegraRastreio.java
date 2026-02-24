package br.com.sankhya.bh.conciliadora.regra.commons.interfaces;

import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;

public interface RegraRastreio {
    boolean rastrear(ConciliacaoPojo conciliacaoPojo) throws Exception;
}
