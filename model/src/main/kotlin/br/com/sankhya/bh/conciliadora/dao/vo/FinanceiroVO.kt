package br.com.sankhya.bh.conciliadora.dao.vo

import br.com.lugh.dao.WrapperVO
import br.com.lugh.dsl.metadados.pojo.Delegate
import br.com.lugh.dsl.metadados.pojo.DelegateNotNull
import br.com.lugh.dsl.metadados.pojo.Pojo
import java.math.BigDecimal
import java.sql.Timestamp

class FinanceiroVO(vo: WrapperVO): Pojo(vo) {
    var nuFin: Int by DelegateNotNull()
    var codEmp: Int by DelegateNotNull()
    var codParc: Int by DelegateNotNull()
    var nuNota: Int? by Delegate()
    var numNota: Int? by Delegate()
    var serieNota: String? by Delegate()
    var origem: String? by Delegate()
    var recDesp: Int by DelegateNotNull()
    var provisao: String? by Delegate()
    var dtNeg: Timestamp by DelegateNotNull()
    var dtVenc: Timestamp by DelegateNotNull()
    var vlrDesDob: BigDecimal by DelegateNotNull()
    var vlrDesc: BigDecimal by DelegateNotNull()
    var vlrJur: BigDecimal by DelegateNotNull()
    var codTipOper: Int by DelegateNotNull()
    var dhTipOper: Timestamp by DelegateNotNull()
    var codNat: Int by DelegateNotNull()
    var codCenCus: Int by DelegateNotNull()
    var codBco: Int by DelegateNotNull()
    var codCtaBcoInt: Int? by Delegate()
    var desdobramento: String? by Delegate()
    var nuCompens: Int? by Delegate()
    var numDupl: Int? by Delegate()
    var desdobDupl: String? by Delegate()
    var bh_IdTransacao: String? by Delegate()
    var bhTerminal: String? by Delegate()
    var bh_Con_Nsu: String? by Delegate()
    var bh_Con_CodAut: String? by Delegate()
    var bh_Con_Tid: String? by Delegate()
    var cartaoDesc: BigDecimal? by Delegate()
    var historico: String? by Delegate()
    var codTipTit: Int by DelegateNotNull()
    var bhConStatusMensagem: String? by Delegate(50)
    var bhConDivergencia: String? by Delegate(100)
    var bhConDtPag: Timestamp? by Delegate()
}
