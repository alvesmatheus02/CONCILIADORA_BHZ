package br.com.sankhya.bh.conciliadora.financeiro.model;

import br.com.sankhya.bh.conciliadora.api.controllers.APIController;
import br.com.sankhya.bh.conciliadora.api.models.pojo.VendaSistema;
import br.com.sankhya.bh.conciliadora.dao.FinanceiroDAO;
import br.com.sankhya.bh.conciliadora.dao.vo.FinanceiroVO;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author Guilherme Alves
 * Criada para facilitar a gestao do status de conciliacao diretamente do Sankhya.
 * Anteriormente era necessario acessar o portal da conciliadora para obter essas informacoes.
 * Os campos no financeiro sao somente informativos. Nao ha logica ligada a eles na operacao de conciliacao.
 */
public class StatusConciliacao {

    private final FinanceiroDAO financeiroDAO;
    private final FinanceiroVO financeiroVO;

    private StatusConciliacao(FinanceiroVO financeiroVO) {
        this.financeiroVO = financeiroVO;
        this.financeiroDAO = (FinanceiroDAO) GenericDAO.fromDAOClazz(FinanceiroDAO.class);
    }

    public static StatusConciliacao fromNuFin(BigDecimal nuFin){
        FinanceiroDAO financeiroDAO = (FinanceiroDAO) GenericDAO.fromDAOClazz(FinanceiroDAO.class);
        FinanceiroVO financeiroVO = financeiroDAO.findByPk(nuFin.intValue());
        return new StatusConciliacao(financeiroVO);
    }

    public Optional<VendaSistema> getVendaNaConciliadoraPorNuFin() throws Exception {
        int nuFin = financeiroVO.getNuFin();
        Timestamp dtNeg = financeiroVO.getDtNeg();
        List<VendaSistema> vendasSistema = APIController
            .consultarConciliacaoSistema(dtNeg, nuFin)
            .getVendasEnviadas();
        if(vendasSistema.isEmpty()){
            financeiroVO.setBhConDivergencia("Id. Pagamento/Nro. Financeiro n\u00e3o encontrado.");
            financeiroDAO.save(financeiroVO);
            return Optional.empty();
        }
        int unicoRegistroBuscaPorId = 0;
        return Optional.of(vendasSistema.get(unicoRegistroBuscaPorId));
    }

    @NotNull
    private String calcularStatus(Integer status) {
        if (status == 0) {
            return "Venda conciliada";
        }
        return "Venda pendente de concilia\u00e7\u00e3o";
    }

    public void atualizarStatusNoFinanceiro(VendaSistema vendaEmConciliadora){
        try{
            String divergencia = vendaEmConciliadora.getDivergencia();
            financeiroVO.setBhConDivergencia(divergencia);
            financeiroVO.setBhConStatusMensagem(calcularStatus(vendaEmConciliadora.getStatus()));
            if ("-".equals(divergencia)) {
                if(!Objects.isNull(vendaEmConciliadora.getDataPagto())){
                    Timestamp dataPagamento = SkwUtils.objectToTimestamp(vendaEmConciliadora.getDataPagto());
                    financeiroVO.setBhConDtPag(dataPagamento);
                }
            }
        }catch (Exception e){
            financeiroVO.setBhConDivergencia(e.getMessage());
        }finally {
            financeiroDAO.save(financeiroVO);
        }
    }
}
