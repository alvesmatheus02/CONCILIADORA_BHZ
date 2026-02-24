package br.com.sankhya.bh.conciliadora.dao

import br.com.lugh.dao.GenericDAO
import br.com.sankhya.bh.conciliadora.dao.vo.BhEstPontoVendaVO

class BhEstPontoVendaDAO:GenericDAO<BhEstPontoVendaVO>("BhPontoVendaEstabelecimento", BhEstPontoVendaVO::class.java) {
    fun findByPk(codEmp: Int, codParcAdmin: Int, estabelecimento: String, pontoVenda: String): BhEstPontoVendaVO {
        return BhEstPontoVendaVO(
            requireNotNull(
                facadeW.findByFinder(entityName,
                    " PONTOVENDA = ? AND ESTABELECIMENTO = ? AND CODPARCADMIN = ? AND CODEMP = ? ",
                    pontoVenda,
                    estabelecimento,
                    codParcAdmin,
                    codEmp
                ).firstOrNull(),
            ){
                """
                    Ponto de venda não encontrado.
                    Terminal:        $pontoVenda
                    Estabelecimento: $estabelecimento
                    Cod.  Parceiro:  $codParcAdmin
                """
            }
        )
    }

    fun findAllPontosVenda(codEmp: Int, codParcAdmin: Int, estabelecimento: String): Collection<BhEstPontoVendaVO> {
        return find {
            it.where = " ESTABELECIMENTO = ? AND CODPARCADMIN = ? AND CODEMP = ? "
            it.parameters = arrayOf(estabelecimento, codParcAdmin, codEmp)
        }
    }

}
