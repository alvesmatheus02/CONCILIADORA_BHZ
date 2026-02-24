package br.com.sankhya.bh.conciliadora.regra.controllers.pojo

import java.sql.Timestamp

data class EnvioVendasPojo (
    var dtIni: Timestamp,
    var dtFin: Timestamp? = null,
    var nsu: String? = null,
    var tid: String? = null,
    var estabelecimentos: List<EstabelecimentoPojo> = emptyList(),
)
