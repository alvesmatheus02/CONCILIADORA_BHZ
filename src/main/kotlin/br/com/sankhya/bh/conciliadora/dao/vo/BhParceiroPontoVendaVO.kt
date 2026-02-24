package br.com.sankhya.bh.conciliadora.dao.vo

import br.com.lugh.dao.WrapperVO
import br.com.lugh.dsl.metadados.pojo.DelegateNotNull
import br.com.lugh.dsl.metadados.pojo.Pojo
import java.sql.Timestamp

class BhParceiroPontoVendaVO(vo: WrapperVO): Pojo(vo) {
    var codEmp: Int by DelegateNotNull()
    var codParcAdmin: Int by DelegateNotNull()
    var estabelecimento: Int by DelegateNotNull()
    var pontoVenda: Int by DelegateNotNull()
    var sequencia: Int by DelegateNotNull()
    var dtIni: Timestamp by DelegateNotNull()
    var dtFin: Timestamp by DelegateNotNull()
    var codParc: Int by DelegateNotNull()
}
