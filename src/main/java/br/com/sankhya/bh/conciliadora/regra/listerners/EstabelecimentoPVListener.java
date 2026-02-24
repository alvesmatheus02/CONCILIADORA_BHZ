package br.com.sankhya.bh.conciliadora.regra.listerners;

import br.com.lughconsultoria.sankhyaw.services.boot.Listener;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojoKt;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.ControleCadastroPontoVenda;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.PersistenceEventAdapter;
import br.com.sankhya.jape.vo.DynamicVO;

@Listener(instanceNames = "BhPontoVendaEstabelecimento")
public class EstabelecimentoPVListener extends PersistenceEventAdapter {

    private void verificarSePVJaFoiCadastrado(PersistenceEvent event) {
        final DynamicVO vo = (DynamicVO) event.getVo();
        final EstabelecimentoPojo estabelecimentoPojo = EstabelecimentoPojoKt.toEstabelecimentoPojo(vo);
        final String codPontoVenda = vo.asString("PONTOVENDA");

        new ControleCadastroPontoVenda()
            .verificarSePontoVendajaExiste(event.getJdbcWrapper(), estabelecimentoPojo, codPontoVenda);
    }

    @Override
    public void beforeInsert(PersistenceEvent event){
        verificarSePVJaFoiCadastrado(event);
    }

}
