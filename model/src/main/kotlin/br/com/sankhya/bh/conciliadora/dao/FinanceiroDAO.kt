package br.com.sankhya.bh.conciliadora.dao

import br.com.lugh.dao.GenericDAO
import br.com.lugh.dao.select
import br.com.lugh.dao.update
import br.com.sankhya.bh.conciliadora.dao.vo.FinanceiroVO
import br.com.sankhya.jape.dao.JdbcWrapper
import java.math.BigDecimal
import java.sql.ResultSet
import java.sql.Timestamp

class FinanceiroDAO:GenericDAO<FinanceiroVO>("Financeiro", FinanceiroVO::class.java) {
    fun findByPk(nuFin: Int) =
        FinanceiroVO(
            requireNotNull(
                facadeW.findByFinder(entityName, " NUFIN = ? ", nuFin.toBigDecimal()).firstOrNull(),
            ){
                "Erro ao buscar Financeiro pela chave Primária PK[nuFin=$nuFin]"
            }
        )

    fun findByIdTransacao(idTransacao: String, codEmp: Int): FinanceiroVO? {
        return findOne {
            it.where = """
                    nullValue(BH_IDTRANSACAO,'') = ? AND CODEMP = ?
            """.trimIndent()
            it.parameters = arrayOf(idTransacao, codEmp)
        }
    }

    fun findByEstabelecimentoAndNsuDespesa(terminal: String, nsu: String, dataVenda: Timestamp): FinanceiroVO? {
        return findOne {
            it.where = """
                    nullValue(BHTERMINAL,'') = ?
                AND nullValue(BH_CON_NSU,'') = ?
                AND NUMDUPL IS NOT NULL
                AND RECDESP = -1
                AND onlyDate(DTNEG) = onlyDate(?) -- performance
            """
            it.parameters = arrayOf(terminal, nsu, dataVenda)
        }
    }

    fun atualizarParceiros(jdbc: JdbcWrapper){
        jdbc.select(
            """
               SELECT
                    FIN.NUFIN,
                    CAB.CODPARC as BH_CODPARCORIG,
                    TIT.CODPARCTEF
               FROM TGFFIN FIN
               INNER JOIN TGFCAB CAB ON CAB.NUNOTA = FIN.NUNOTA
               INNER JOIN TGFTIT TIT ON TIT.CODTIPTIT = FIN.CODTIPTIT
               WHERE
                   TIT.CODPARCTEF > 0
               AND FIN.BH_CODPARCORIG IS NULL
               AND FIN.NUNOTA IS NOT NULL
               AND FIN.RECDESP = 1
               AND FIN.DTNEG > dbDate() - 15
            """
        ){
            while (it.next()){
                jdbc.update(
                    """
                UPDATE TGFFIN
                SET BH_CODPARCORIG = :BH_CODPARCORIG, CODPARC = :CODPARCTEF
                WHERE
                    NUFIN = :NUFIN
            """,
                    mapOf(
                        "NUFIN" to it.getBigDecimal("NUFIN"),
                        "BH_CODPARCORIG" to it.getBigDecimal("BH_CODPARCORIG"),
                        "CODPARCTEF" to it.getBigDecimal("CODPARCTEF"),
                    )
                )
            }
        }
    }

}
