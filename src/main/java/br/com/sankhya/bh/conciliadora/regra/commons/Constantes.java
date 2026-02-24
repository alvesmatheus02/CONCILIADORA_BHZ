package br.com.sankhya.bh.conciliadora.regra.commons;

import br.com.lugh.dao.MGEParameters;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.modelcore.util.MGECoreParameter;

import java.math.BigDecimal;

public class Constantes {

    public static final String VERSAO_LAYOUT_ENVIO_VENDAS = "3";

    public static final String ERRO_VENDAS_VENDA_NAO_ENCONTRADA = "N\u00e3o foram encontradas vendas para envio. \n Verifique a view BH_CON_GET_FIN_VENDAS. ";
    public static final String ERRO_PAGAMENTOS_REGISTROS_NAO_ENCONTRADOS = "N\u00e3o h\u00e1 registros de pagamentos dispon\u00edveis.";

    static BigDecimal PARAM_CODUSU_PADRAO_AGENDADORES;
    static BigDecimal PARAM_DIAS_RETROACAO_PAGAMENTO;

    static Boolean PARAM_EXECUTAR_JOB_PAGAMENTO;
    static Boolean PARAM_EXECUTAR_JOB_CANCELAMENTO;
    static Boolean PARAM_EXECUTAR_JOB_TAXA_ALUGUEL;

    public static BigDecimal getPagamentoTopBaixa(){
        BigDecimal param = MGEParameters
            .requiredAsBigDecimal("conciliadora", "br.com.sankhya.bh.conciliadora.topbaixa");
        if(param.intValue() == 0){
            throw new IllegalStateException("Par\u00e2metro BH_CONTOPBAIXA deve ter valor maior que zero. "+ param);
        }
        return param;
    }

    public static BigDecimal getCodUsuPadraoParaOsJobs() throws Exception {
        if(PARAM_CODUSU_PADRAO_AGENDADORES == null)
            try{
                PARAM_CODUSU_PADRAO_AGENDADORES = SkwUtils.objectToBigDecimal(MGECoreParameter.getParameter("BH_CONUSUPDR"));
            }catch (Exception e){
                ExceptionUtils.disparaErro("Erro ao buscar por par\u00e2metro: BH_CONUSUPDR.");
            }

        return PARAM_CODUSU_PADRAO_AGENDADORES;
    }

    public static BigDecimal getDiasRetroacaoBuscaAPI() throws Exception {
        return MGEParameters
            .requiredAsBigDecimal("conciliadora", "br.com.sankhya.bh.conciliadora.diaretapi");
    }

    public static Boolean ehParaBuscarPagamentos() throws Exception {
        if(PARAM_EXECUTAR_JOB_PAGAMENTO == null)
            try{
                PARAM_EXECUTAR_JOB_PAGAMENTO = MGEParameters.asBoolean("conciliadora",
                    "br.com.sankhya.bh.conciliadora.buscapagamento");
            }catch (Exception e){
                ExceptionUtils.disparaErro("Erro ao buscar por par\u00e2metro: BH_CONBUSCAPAG.");
            }

        return PARAM_EXECUTAR_JOB_PAGAMENTO;
    }

    public static Boolean ehParaBuscarCancelamentos() throws Exception {
        if(PARAM_EXECUTAR_JOB_CANCELAMENTO == null)
            try{
                PARAM_EXECUTAR_JOB_CANCELAMENTO = MGEParameters.asBoolean("conciliadora",
                    "br.com.sankhya.bh.conciliadora.buscacancelamento");
            }catch (Exception e){
                ExceptionUtils.disparaErro("Erro ao buscar por par\u00e2metro: BH_CONBUSCACAN.");
            }

        return PARAM_EXECUTAR_JOB_CANCELAMENTO;
    }


    public static Boolean ehParaBuscarTaxasAluguel() throws Exception {
        if(PARAM_EXECUTAR_JOB_TAXA_ALUGUEL == null)
            try{
                PARAM_EXECUTAR_JOB_TAXA_ALUGUEL = MGEParameters.asBoolean("conciliadora",
                    "br.com.sankhya.bh.conciliadora.buscataxaaluguel");
            }catch (Exception e){
                ExceptionUtils.disparaErro("Erro ao buscar por par\u00e2metro: BH_CONBUSCATAX.");
            }

        return PARAM_EXECUTAR_JOB_TAXA_ALUGUEL;
    }

    public static Boolean ehParaBuscarLocacaoPV(){
        return MGEParameters
            .requiredAsBoolean("conciliadora", "br.com.sankhya.bh.conciliadora.aluguelpv");
    }

    public static Boolean ehParaConciliar() {
        Boolean toResult = MGEParameters
            .asBoolean("conciliadora", "br.com.sankhya.bh.conciliadora.financeiro.concilia");
        if (toResult == null) {
            return true;
        }
        return toResult;
    }

    public static BigDecimal getPagamentoTopTaxaAluguel(){
        BigDecimal param = MGEParameters
            .requiredAsBigDecimal("conciliadora", "br.com.sankhya.bh.conciliadora.topbaixatxaluguel");
        if(param.intValue() == 0){
            throw new IllegalStateException("Par\u00e2metro BH_CONTOPBTXAL deve ter valor maior que zero. "+ param);
        }
        return param;
    }

    /**
     * Criado em implatacao para o cliente Tuan.
     * Abordagem para corrigir erros humanos na operacao.
     * Quando o operador em um POS erra o valor da transacao no Sankhya.
     * Despois de nota emitida, o Sankhya nao permite a mudanca dos valores e nem deve.
     * O desconto e acrescimo foi a alternativa pensada para estes casos.
     * Alinhado junto a consultor da unidade Sao Jose - Flavio.
     * Com o parametro ativado, vamos contemplar o valor de desconto/acrescimo para chegar no valor bruto.
     */
    public static Boolean getSomarDescontoAcrescimoEmVlrDesdob(){
        return MGEParameters
            .requiredAsBoolean("conciliadora", "br.com.sankhya.bh.conciliadora.somadescacresvlrdesdob");
    }

}
