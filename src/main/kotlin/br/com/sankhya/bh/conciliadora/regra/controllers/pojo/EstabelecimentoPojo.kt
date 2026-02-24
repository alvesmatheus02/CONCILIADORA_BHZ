package br.com.sankhya.bh.conciliadora.regra.controllers.pojo

import br.com.sankhya.jape.vo.DynamicVO
import java.math.BigDecimal
import java.sql.Timestamp

class EstabelecimentoPojo (
    val estabelecimento: String,
    val codEmp: BigDecimal,
    val codParcAdmin: BigDecimal,
    var dtultPag: Timestamp? = null
)

fun DynamicVO.toEstabelecimentoPojo() = EstabelecimentoPojo(
    estabelecimento = this.asString("ESTABELECIMENTO"),
    codEmp = this.asBigDecimal("CODEMP"),
    codParcAdmin = this.asBigDecimal("CODPARCADMIN")
)
