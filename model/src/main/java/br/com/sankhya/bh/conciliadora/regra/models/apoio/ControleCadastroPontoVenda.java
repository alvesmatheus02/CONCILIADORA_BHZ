package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class ControleCadastroPontoVenda {

    public void verificarDatas(JdbcWrapper jdbc, EstabelecimentoPojo estabelecimentoPojo,
                               String codPontoVenda, Timestamp dtIni, Timestamp dtFin) {
        if (dtFin.compareTo(dtIni) <= 0) {
            throw new IllegalStateException("Data final precisa ser maior que a inicial.");
        }
        if(ehPeriodoDuplicado(jdbc, estabelecimentoPojo, codPontoVenda, dtIni, dtFin)) {
            throw new IllegalStateException("Per\u00edodo inv\u00e1lido. J\u00e1 existe este per\u00edodo.");
        }
    }

    public void verificarSePontoVendajaExiste(JdbcWrapper jdbc, EstabelecimentoPojo estabelecimentoPojo,
                                                 String codPontoVenda) {
        NativeSql nativeSql = null;
        try{
            nativeSql = new NativeSql(jdbc);
            nativeSql.loadSql(this.getClass(), "sql/verificarSePVJaExiste.sql");
            nativeSql.setNamedParameter("CODEMP", estabelecimentoPojo.getCodEmp());
            nativeSql.setNamedParameter("CODPARCADMIN", estabelecimentoPojo.getCodParcAdmin());
            nativeSql.setNamedParameter("ESTABELECIMENTO", estabelecimentoPojo.getEstabelecimento());
            nativeSql.setNamedParameter("PONTOVENDA", codPontoVenda);
            final ResultSet rsJaExistePontoVenda = nativeSql.executeQuery();
            if(rsJaExistePontoVenda.next()){
                throw new IllegalStateException("Ponto de venda j\u00e1 cadastrado neste estabelecimento.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao localizar recursos sql/verificarSePVJaExiste.sql", e);
        } catch (Exception e) {
            throw new IllegalStateException("Falha geral ao executar consulta sql/verificarSePVJaExiste.sql", e);
        } finally {
            NativeSql.releaseResources(nativeSql);
        }
    }

    private boolean ehPeriodoDuplicado(JdbcWrapper jdbc, EstabelecimentoPojo estabelecimentoPojo,
                                       String codPontoVenda, Timestamp dtIni, Timestamp dtFin){
        NativeSql nativeSql = null;
        try{
            nativeSql = new NativeSql(jdbc);
            nativeSql.loadSql(this.getClass(), "sql/verificarDatas.sql");
            nativeSql.setNamedParameter("CODEMP", estabelecimentoPojo.getCodEmp());
            nativeSql.setNamedParameter("CODPARCADMIN", estabelecimentoPojo.getCodParcAdmin());
            nativeSql.setNamedParameter("ESTABELECIMENTO", estabelecimentoPojo.getEstabelecimento());
            nativeSql.setNamedParameter("PONTOVENDA", codPontoVenda);
            nativeSql.setNamedParameter("DTINI", dtIni);
            nativeSql.setNamedParameter("DTFIN", dtFin);
            final ResultSet rsDatasInvalidas = nativeSql.executeQuery();
            return rsDatasInvalidas.next();
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao localizar recursos sql/verificarDatas.sql", e);
        } catch (Exception e) {
            throw new IllegalStateException("Falha geral ao executar consulta sql/verificarDatas.sql", e);
        } finally {
            NativeSql.releaseResources(nativeSql);
        }
    }

}
