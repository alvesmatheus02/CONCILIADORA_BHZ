package br.com.sankhya.bh.conciliadora.regra.services;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.ConciliacaoFactory;
import br.com.sankhya.bh.conciliadora.regra.commons.GenericChainController;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ErroPojo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class EnvioVendaService extends GenericChainController {

    private final String est;
    private final BigDecimal codEmp;
    private final BigDecimal codParc;

    public EnvioVendaService(String est, BigDecimal codEmp, BigDecimal codParc) {
        super();
        this.est = est;
        this.codEmp = codEmp;
        this.codParc = codParc;
    }

    public void enviar(Timestamp dt) throws Exception {

        final ConciliacaoPojo conciliacaoPojo = new ConciliacaoPojo();

        try{

            super.openTransaction();

            conciliacaoPojo.setGeralNuEstabelecimento(this.est);
            conciliacaoPojo.setGeralCodEmp(this.codEmp);
            conciliacaoPojo.setGeralCodParcAdmin(this.codParc);
            conciliacaoPojo.setGeralDtFim(dt);
            conciliacaoPojo.setGeralDtInicio(dt);


            super.hnd.execWithTX(() -> {
                ChainResponsability chainEnvioVendas = ConciliacaoFactory.getEnvioVenda();
                chainEnvioVendas.linkWith(ConciliacaoFactory.getLogger());
                chainEnvioVendas.run(conciliacaoPojo);
            });

        }catch(Exception e){
            super.hnd.execWithTX(() -> {
                conciliacaoPojo.setGeralErro( new ErroPojo(e.getMessage(),e) );
                ChainResponsability chainLogger = ConciliacaoFactory.getLogger();
                chainLogger.run(conciliacaoPojo);
            });
        }finally{
            super.closeTransaction();
        }

    }

}
