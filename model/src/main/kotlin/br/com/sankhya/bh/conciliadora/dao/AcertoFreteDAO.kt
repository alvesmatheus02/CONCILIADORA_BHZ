 package br.com.sankhya.bh.conciliadora.dao

import br.com.lugh.dao.GenericDAO
import br.com.sankhya.bh.conciliadora.dao.vo.AcertoFreteVO

class AcertoFreteDAO:GenericDAO<AcertoFreteVO>("AcertoFrete", AcertoFreteVO::class.java) {

    fun findByNuFin(despesaVONuFin: Int): AcertoFreteVO? {
        return findOne {
            it.where = "  NUFIN = ? "
            it.parameters = arrayOf(despesaVONuFin)
        }
    }

}
