package br.com.sankhya.bh.conciliadora.dao

import br.com.lugh.dao.GenericDAO
import br.com.sankhya.bh.conciliadora.dao.vo.TipoOperacaoVO
import java.sql.Timestamp

class TipoOperacaoDAO: GenericDAO<TipoOperacaoVO>("TipoOperacao", TipoOperacaoVO::class.java) {
    fun findByPk(codTipOper: Int, dhTipOper: Timestamp) =
        TipoOperacaoVO(
            requireNotNull(
                facadeW.findByFinder(entityName, " DHTIPOPER = ? AND CODTIPOPER = ? ",
                    dhTipOper, codTipOper.toBigDecimal()).firstOrNull(),
            ){
                "Erro ao buscar TipoOperacao pela chave Primária PK[codTipOper=$codTipOper,dhTipOper=$dhTipOper]"
            }
        )

    fun findByCodTipOper(codTipoOper: Int) = findOne {
        it.where = """
                CODTIPOPER = ?
            AND DHALTER = (SELECT MAX(T1.DHALTER) FROM TGFTOP T1 WHERE T1.CODTIPOPER = this.CODTIPOPER)
            """
        it.parameters = arrayOf(codTipoOper)
    }
}
