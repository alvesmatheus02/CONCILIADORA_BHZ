package br.com.sankhya.bh.conciliadora.regra.commons.interfaces;

import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;

public interface RegraCancelamento {
    void cancelar(ConciliacaoPojo conciliacaoPojo) throws Exception;
}
