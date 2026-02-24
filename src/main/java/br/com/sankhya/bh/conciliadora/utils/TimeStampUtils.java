package br.com.sankhya.bh.conciliadora.utils;

import com.sankhya.util.TimeUtils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class TimeStampUtils extends TimeUtils {
    public static String formataYYYYMMDD(Object data) {
        return formata(data, "yyyy-MM-dd");
    }

    public static String formataDDMMYYYY(Object data) {
        return formata(data, "dd-MM-yyyy");
    }

    public static String formata(Object data, String pattern) {
        SimpleDateFormat frmData = new SimpleDateFormat(pattern);
        return frmData.format(data);
    }

    public static Timestamp somaDia(Timestamp dt) {
        return new Timestamp(TimeUtils.add(dt.getTime(), 1, Calendar.DAY_OF_MONTH));
    }

    public static Timestamp somaDia(Timestamp dt, int dias) {
        return new Timestamp(TimeUtils.add(dt.getTime(), dias, Calendar.DAY_OF_MONTH));
    }


    public static Timestamp ontem() {
        return new Timestamp(TimeUtils.add(TimeStampUtils.getNow().getTime(), -1, Calendar.DAY_OF_MONTH));
    }

    public static Timestamp retroagirDiasAHoje(int diasRetroacao) {
        if(diasRetroacao > 0){
            diasRetroacao = diasRetroacao * -1;
        }
        return new Timestamp(TimeUtils.add(TimeStampUtils.getToday(), diasRetroacao, Calendar.DAY_OF_MONTH));
    }
}
