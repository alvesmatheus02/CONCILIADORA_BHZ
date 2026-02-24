package br.com.sankhya.bh.conciliadora.dao.vo

import br.com.lugh.dao.WrapperVO
import br.com.lugh.dsl.metadados.pojo.Delegate
import br.com.lugh.dsl.metadados.pojo.DelegateNotNull
import br.com.lugh.dsl.metadados.pojo.Pojo

class BhEstPontoVendaVO(vo: WrapperVO): Pojo(vo) {
    var codEmp: Int by DelegateNotNull()
    var codParcAdmin: Int by DelegateNotNull()
    var estabelecimento: String by DelegateNotNull()
    var pontoVenda: String by DelegateNotNull()
    var codTipTitRec: Int? by Delegate()
    var codTipTitDes: Int? by Delegate()
    var codCenCusRec: Int? by Delegate()
    var codCenCusDes: Int? by Delegate()
    var codNatRec: Int? by Delegate()
    var codNatDes: Int? by Delegate()
    var codCtaBcoIntRec: Int? by Delegate()
    var codCtaBcoIntDes: Int? by Delegate()
    var codTipOperLanc: Int? by Delegate()
}
