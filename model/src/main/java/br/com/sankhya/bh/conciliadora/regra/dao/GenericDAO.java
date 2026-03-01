package br.com.sankhya.bh.conciliadora.regra.dao;

import br.com.sankhya.bh.conciliadora.utils.ResultSetUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.JapeWrapper;
import br.com.sankhya.jape.wrapper.fluid.FluidCreateVO;
import br.com.sankhya.jape.wrapper.fluid.FluidUpdateVO;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class GenericDAO {

    private static JdbcWrapper jdbcWrapper;
    private static NativeSql nativeSql;
    public static EntityFacade dwfFacade;
    public static HashMap<String, Object> daosLugh = new HashMap<>();


    public static Object fromDAOClazz(Class<?> clazzDAO){
        try{
            if(daosLugh.containsKey(clazzDAO.getName())){
                return daosLugh.get(clazzDAO.getName());
            }
            final Object dao = clazzDAO.getConstructor().newInstance();
            daosLugh.put(clazzDAO.getName(), dao);
            return dao;
        }catch (Exception e){
            throw new IllegalStateException("Falha ao instanciar DAO.", e);
        }
    }

    public static DynamicVO createJape(String entity, Map<String, Object> valuesMap) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);
        FluidCreateVO createVO = dao.create();
        valuesMap.forEach(createVO::set);
        return createVO.save();
    }

    public static void updateOrCreateJape(String entity, Map<String, Object> chavesMap, Map<String, Object> valuesMap) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);

        String where = buildWhereFromMap(chavesMap).toString();
        DynamicVO vo = dao.findOne(where);
        if(vo != null){
            if("S".equals(vo.asString("SUCESSO")) || vo.asBigDecimal("NUFIN") != null ){
                FluidUpdateVO updateVO = dao.prepareToUpdate(vo);
                String stack = "Financeiro já baixado anteriormente. Retorno ignorado.\n" +vo.asString("STACK") ;
                updateVO.set("STACK",SkwUtils.cortarString(stack, 4000).toCharArray());
                updateVO.update();
            } else {
                FluidUpdateVO updateVO = dao.prepareToUpdate(vo);
                valuesMap.forEach(updateVO::set);
                updateVO.update();
            }
        }else{
            valuesMap.putAll(chavesMap);
            createJape(entity,valuesMap);
        }
    }

    public static void updateJape(String entity, HashMap<String, Object> chavesMap, HashMap<String, Object> valuesMap) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);
        String where = buildWhereFromMap(chavesMap).toString();
        DynamicVO vo = dao.findOne(where);
        FluidUpdateVO updateVO = dao.prepareToUpdate(vo);
        valuesMap.forEach(updateVO::set);
        updateVO.update();
    }
    public static void updateJapeByPK(String entity, HashMap<String, Object> valuesMap, Object... pks) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);
        //DynamicVO vo = findByPkJape(entity,pks);
        FluidUpdateVO updateVO = dao.prepareToUpdateByPK(pks);
        valuesMap.forEach(updateVO::set);
        updateVO.update();
    }

    public static void updateJapeByVO(String entity, Map<String, Object> valuesMap, DynamicVO vo) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);
        //DynamicVO vo = findByPkJape(entity,pks);
        FluidUpdateVO updateVO = dao.prepareToUpdate(vo);
        valuesMap.forEach(updateVO::set);
        updateVO.update();
    }

    public static void delete(String entity, String criteria, Object... params) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);
        dao.delete(criteria, params);
    }

    public static DynamicVO findByPkJape(String entity, Object... pks) throws Exception {
        boolean pksNulas = Arrays.toString(pks).contains("[null]");
        if(pksNulas)
            return null;
        JapeWrapper dao = JapeFactory.dao(entity);
        return dao.findByPK(pks);
    }

    public static DynamicVO findOneJape(String entity, Map<String, Object> chavesMap) throws Exception {
        JapeWrapper dao = JapeFactory.dao(entity);
        String where = buildWhereFromMap(chavesMap).toString();
        return dao.findOne(where);
    }

    public static Collection<DynamicVO> findViewNative(String view, HashMap<String, Object> chavesMap) throws Exception {
        verificarConnection();
        GenericDAO.nativeSql.resetSqlBuf();
        GenericDAO.nativeSql.cleanParameters();
        String where = buildWhereFromMap(chavesMap).toString();
        NativeSql nativeSql = GenericDAO.nativeSql.appendSql(String.format("SELECT * FROM %s WHERE %s", view, where));
        return ResultSetUtils.rsToDynamicVO(nativeSql.executeQuery());
    }

    public static DynamicVO findOneViewNative(String view, HashMap<String, Object> chavesMap) throws Exception {

        verificarConnection();

        GenericDAO.nativeSql.resetSqlBuf();
        GenericDAO.nativeSql.cleanParameters();

        GenericDAO.nativeSql.appendSql(" SELECT ");
        GenericDAO.nativeSql.appendSql(ehSQLServer() ? " TOP 1 " : " ");
        GenericDAO.nativeSql.appendSql(" * ");
        GenericDAO.nativeSql.appendSql(" FROM ");
        GenericDAO.nativeSql.appendSql(view);
        GenericDAO.nativeSql.appendSql(" WHERE ");
        GenericDAO.nativeSql.appendSql(buildWhereFromMap(chavesMap).toString());
        GenericDAO.nativeSql.appendSql(ehOracle() ? " AND ROWNUM = 1"  : " ");

        return ResultSetUtils.rsToOneDynamicVO(GenericDAO.nativeSql.executeQuery());
    }

    /**
     * Responsável por verificar se a conexão foi fechada e, se sim, restabeler a mesma.
     * Não descobrimos até o momento a causa destes fechamentos repetinos.
     * Ainda em estudo. A conexão simplesmente fecha entre os registros da transação.
     * A classe ser estática, não é a razão disso, testamos também com métodos não estáticos.
     * O mesmo problema aconteceu na consolidação de giro, onde todos os métodos e atributos são de classe (não estáticos).
     * O erro é SQLException: Invalid state, the Connection object is closed (Somente com o NativeSQL)
     */
    private static void verificarConnection() throws SQLException {
        final Connection conn = GenericDAO.jdbcWrapper.getConnection();
        final boolean connFechada = ( conn == null ) || ( conn.isClosed() );
        if(connFechada){
            GenericDAO.closeNativeSql();
            GenericDAO.openNativeSql();
        }
    }

    public static boolean updateNative(String tabela, HashMap<String, Object> chavesMap, HashMap<String, Object> valuesMap) throws Exception {

        verificarConnection();

        final StringBuilder update = new StringBuilder();

        update.append(" UPDATE ").append(tabela).append(" SET ");
        // Resultado -> UPDATE TABELA SET

        update.append(buildCollunsFromMap(valuesMap, ", ", true));
        // Resultado -> UPDATE TABELA SET CAMPO = VALOR, CAMPO = 'VALOR'

        update.append(" WHERE ");
        // Resultado -> UPDATE TABELA SET CAMPO = VALOR, CAMPO = 'VALOR' WHERE

        update.append(buildWhereFromMap(chavesMap));
        // Resultado -> UPDATE TABELA SET CAMPO = VALOR, CAMPO = 'VALOR' WHERE CHAVE = 1 AND CHAVE = '2' AND 1 = 1

        GenericDAO.nativeSql.resetSqlBuf();
        GenericDAO.nativeSql.cleanParameters();
        return GenericDAO.nativeSql.executeUpdate(update.toString());
    }

    private static StringBuilder buildCollunsFromMap(HashMap<String, Object> valuesMap, String separador, boolean imprimirValor) {
        StringBuilder values = new StringBuilder();
        valuesMap
            .forEach( (key, value) -> {
                boolean temAspas = tipoPrecisaDeAspas(value);
                values.append(key);
                if(imprimirValor){
                    values.append(" = ");
                    values.append( temAspas ? "'" : "").append(value).append( temAspas ? "'" : "");
                }
                values.append(separador);
            });

        int index = values.lastIndexOf(separador);
        values.replace(index, index + separador.length(), "");

        return values;
    }

    private static StringBuilder buildWhereFromMap(Map<String, Object> whereMap) {
        StringBuilder where = new StringBuilder(" ");
        whereMap
            .forEach((key, value) -> {
                boolean temAspas = tipoPrecisaDeAspas(value);
                where.append( key ).append(" = ");
                where.append( temAspas ? "'" : "");
                where.append( formatar(value) );
                where.append( temAspas ? "'" : "");
                where.append( " AND " );
            });
        where.append(" 1 = 1");
        return where;
    }

    public static void openNativeSql(){
        GenericDAO.dwfFacade = EntityFacadeFactory.getDWFFacade();
        GenericDAO.jdbcWrapper = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
        GenericDAO.nativeSql = new NativeSql(GenericDAO.jdbcWrapper);
    }

    public static void closeNativeSql(){
        NativeSql.releaseResources(GenericDAO.nativeSql);
        GenericDAO.jdbcWrapper.closeSession();
    }

    public static boolean ehOracle() {
        return GenericDAO.jdbcWrapper.isOracle();
    }

    public static boolean ehSQLServer() {
        return GenericDAO.jdbcWrapper.isSQLServer();
    }

    private static boolean tipoPrecisaDeAspas(Object o){
       return o instanceof String || o instanceof Timestamp;
    }

    private static Object formatar(Object o) {
        try{
            if(o instanceof Timestamp){
                return TimeStampUtils.formataDDMMYYYY(SkwUtils.objectToTimestamp(o));
            }
        }catch (Exception e){
        }

        return o;
    }

    public static JdbcWrapper getJdbcWrapper() {
        return jdbcWrapper;
    }
}
