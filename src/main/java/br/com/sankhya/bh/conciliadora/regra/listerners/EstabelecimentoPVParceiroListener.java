package br.com.sankhya.bh.conciliadora.regra.listerners;

import br.com.lughconsultoria.sankhyaw.services.boot.Listener;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojoKt;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.ControleCadastroPontoVenda;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.PersistenceEventAdapter;
import br.com.sankhya.jape.vo.DynamicVO;

import java.sql.Timestamp;

@Listener(instanceNames = "BhParceiroPontoVenda")
public class EstabelecimentoPVParceiroListener extends PersistenceEventAdapter {

    private void validarCadastroDeDatas(PersistenceEvent event) {
        final DynamicVO vo = (DynamicVO) event.getVo();
        final EstabelecimentoPojo estabelecimentoPojo = EstabelecimentoPojoKt.toEstabelecimentoPojo(vo);
        final String codPontoVenda = vo.asString("PONTOVENDA");

        final Timestamp dtIni = vo.asTimestamp("DTINI");
        final Timestamp dtFin = vo.asTimestamp("DTFIN");

        new ControleCadastroPontoVenda()
            .verificarDatas(event.getJdbcWrapper(), estabelecimentoPojo, codPontoVenda, dtIni, dtFin);
    }

    @Override
    public void beforeInsert(PersistenceEvent event){
        validarCadastroDeDatas(event);
    }

    @Override
    public void beforeUpdate(PersistenceEvent event){
        validarCadastroDeDatas(event);
    }
}
