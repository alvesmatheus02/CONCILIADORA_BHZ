package br.com.sankhya.bh.conciliadora.utils;

import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.vo.DynamicVOPojo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

public class ResultSetUtils {

    /**
     * Coleta os dados do resultset, os transforma em um DynamicVO respeitando os tipos e, logo após, fecha os recursos utilizados.
     * @param rs ResultSet com dados origem
     * @return Collection com os dados do ResultSet
     */
    public static Collection<DynamicVO> rsToDynamicVO(ResultSet rs) throws Exception {
        Collection<DynamicVO> dynamics = new ArrayList<>();
        try{
            while (rs.next()){
                converterRsEmDynamic(rs, dynamics);
            }
        }finally {
            rs.close();
        }
        return dynamics;
    }

    /**
     * Coleta os dados do resultset, os transforma em um DynamicVO respeitando os tipos e, logo após, fecha os recursos utilizados.
     * @param rs ResultSet com dados origem
     * @return Dynamic com os dados do ResultSet
     */
    public static DynamicVO rsToOneDynamicVO(ResultSet rs) throws Exception {
        Collection<DynamicVO> dynamics = new ArrayList<>();
        try{
            if (rs.next()){
                converterRsEmDynamic(rs, dynamics);
            }
        }finally {
            rs.close();
        }
        return dynamics.stream().findFirst().orElse(null);
    }

    private static void converterRsEmDynamic(ResultSet rs, Collection<DynamicVO> dynamics) throws SQLException {
        DynamicVO dynamicVO = new DynamicVOPojo();
        int i = 1;
        int numColunas = rs.getMetaData().getColumnCount();
        while (i <= numColunas){
            if(
                "float".equals(rs.getMetaData().getColumnTypeName(i))
                    || "int".equals(rs.getMetaData().getColumnTypeName(i))
                    || "smallint".equals(rs.getMetaData().getColumnTypeName(i))
                    || "numeric".equals(rs.getMetaData().getColumnTypeName(i))
                    || "bigint".equals(rs.getMetaData().getColumnTypeName(i))
            )
            {
                dynamicVO.setProperty(rs.getMetaData().getColumnName(i), rs.getBigDecimal(rs.getMetaData().getColumnName(i)));
            }else{
                if("datetime".equals(rs.getMetaData().getColumnTypeName(i)) || "date".equals(rs.getMetaData().getColumnTypeName(i)) ){
                    dynamicVO.setProperty(rs.getMetaData().getColumnName(i), rs.getTimestamp(rs.getMetaData().getColumnName(i)));
                }else{
                    dynamicVO.setProperty(rs.getMetaData().getColumnName(i), rs.getString(rs.getMetaData().getColumnName(i)));
                }
            }
            i++;
        }
        dynamics.add(dynamicVO);
    }
}
