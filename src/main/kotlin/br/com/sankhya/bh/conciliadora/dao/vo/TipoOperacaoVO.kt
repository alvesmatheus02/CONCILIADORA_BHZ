package br.com.sankhya.bh.conciliadora.dao.vo


import br.com.lugh.dao.WrapperVO
import br.com.lugh.dsl.metadados.pojo.DelegateNotNull
import br.com.lugh.dsl.metadados.pojo.Pojo
import java.sql.Timestamp

@SuppressWarnings("unused")
class TipoOperacaoVO(vo: WrapperVO) : Pojo(vo) {
     var codTipOper: Int by DelegateNotNull()
     var dhAlter: Timestamp by DelegateNotNull()
}
