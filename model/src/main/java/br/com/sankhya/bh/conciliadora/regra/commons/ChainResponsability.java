package br.com.sankhya.bh.conciliadora.regra.commons;

import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;

public abstract class ChainResponsability {
    private ChainResponsability next;

    /**
     * Builds chains of middleware objects.
     */
    public ChainResponsability linkWith(ChainResponsability next) {
        this.next = next;
        return next;
    }

    /**
     * Subclasses will implement this method with concrete checks.
     */

    public abstract boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception;

    protected boolean runNext(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if (next == null) {
            return true;
        }
        return next.run(conciliacaoPojo);
    }

}
