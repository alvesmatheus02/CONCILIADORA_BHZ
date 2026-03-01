package br.com.sankhya.bh.conciliadora.utils;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SkwUtils {

    public static Timestamp objectToTimestamp(Object data){
        try{
            Timestamp dataReferencia;
            Date dataReferenciaiParam = new SimpleDateFormat("yyyy-MM-dd").parse(String.valueOf(data));
            if(data == null || dataReferenciaiParam == null){
                return null;
            }else{
                return new Timestamp(dataReferenciaiParam.getTime());
            }
        }catch (Exception e){
            throw new IllegalStateException("Erro ao converter data.", e);
        }
    }

    public static BigDecimal objectToBigDecimal(Object o){
        return o == null ? BigDecimal.ZERO : stringToBigDecimal(o.toString());
    }

    public static Integer objectToInteger(Object o){
        return o == null ? Integer.valueOf(0) : Integer.valueOf(o.toString());
    }

    public static BigDecimal stringToBigDecimal(String s){
        return s == null ? BigDecimal.ZERO : new BigDecimal(
            s
                .replaceAll("[;:?!-]", "")
                .replaceAll(",", "\\.")
        );
    }

    public static String objectToString(Object o){
        return o == null ? "" : o.toString();
    }

    public static Object isnull(Object o, Object defaultt){
        return o == null ? defaultt : o;
    }

    public static String cortarString(String s, int tamanho){
        if(s != null && s.length() > tamanho){
            return s.substring(0,(tamanho - 1));
        }
        return s;
    }

    public static String booleanToSOuN(boolean value){
        return value ? "S" : "N";
    }
}
