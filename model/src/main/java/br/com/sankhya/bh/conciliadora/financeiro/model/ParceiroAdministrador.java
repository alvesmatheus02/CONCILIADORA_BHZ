package br.com.sankhya.bh.conciliadora.financeiro.model;

import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.jape.dao.JdbcWrapper;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;

public class ParceiroAdministrador {

    private static final StringBuilder conteudoScriptPLSQL = new StringBuilder();
    private static final StringBuilder conteudoScriptSQLServer = new StringBuilder();

    static {
        String nomeArquivoPl = "atualizaParceiroAdmPLSQL.sql";
        try (BufferedReader reader = new BufferedReader(new FileReader(nomeArquivoPl))){
            String linha;
            while ((linha = reader.readLine()) != null) {
                conteudoScriptPLSQL.append(linha);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        String nomeArquivoServer = "atualizaParceiroAdmSQLServer.sql";
        try (BufferedReader reader = new BufferedReader(new FileReader(nomeArquivoServer))){
            String linha;
            while ((linha = reader.readLine()) != null) {
                conteudoScriptSQLServer.append(linha);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Corrige o parceiro nos titulos que possuam parceiro administrador na tela "Tipo Titulo"
     * Alem disso, grava o parceiro original em campo da extensao para consultas futuras.
     * @throws Exception
     */
    public void corrigirFinanceiros() throws Exception {
        JdbcWrapper jdbcWrapper = GenericDAO.getJdbcWrapper();
        if(jdbcWrapper != null){
            Connection connection = jdbcWrapper.getConnection();
            try(Statement statement = connection.createStatement()){
                if (GenericDAO.ehOracle()) {
                    statement.execute(conteudoScriptPLSQL.toString());
                }else{
                    statement.execute(conteudoScriptSQLServer.toString());
                }
            }
        }
    }

}
