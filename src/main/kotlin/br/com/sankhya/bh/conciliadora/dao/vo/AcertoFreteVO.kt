package br.com.sankhya.bh.conciliadora.dao.vo

import br.com.lugh.dao.WrapperVO
import br.com.lugh.dsl.metadados.pojo.Delegate
import br.com.lugh.dsl.metadados.pojo.DelegateNotNull
import br.com.lugh.dsl.metadados.pojo.Pojo
import java.sql.Timestamp

class AcertoFreteVO(vo: WrapperVO): Pojo(vo) {
    var nuAcerto: Int by DelegateNotNull()
    var sequencia: Int by DelegateNotNull()
    var codUsu: Int by DelegateNotNull()
    var nuNota: Int? by Delegate()
    var nuFin: Int? by Delegate()
    var nuFinOrig: Int? by Delegate()
    var dhalter: Timestamp? by Delegate()
    var tipAcerto: String? by Delegate()
    var nuEdi: Int? by Delegate()
}
