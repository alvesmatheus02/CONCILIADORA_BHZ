package br.com.sankhya.bh.conciliadora.regra.controllers.pojo

import java.sql.Timestamp
import java.time.LocalDate

data class EnvioVendasPojo (
    var dtIni: String,
    var dtFin: String? = null,
    var nsu: String? = null,
    var tid: String? = null,
    var estabelecimentos: List<EstabelecimentoPojo> = emptyList(),
)
