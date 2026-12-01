package br.inatel.c07;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Classe base de todos os DAOs: guarda os dados de acesso ao banco,
// abre a conexão e fecha os recursos depois de cada operação.
public abstract class ConnectionDAO {

    Connection connection;        // Conexão com o banco
    PreparedStatement pst;        // Comando SQL com parâmetros (?)
    Statement st;                 // Comando SQL simples (sem parâmetros)
    ResultSet rs;                 // Resultado das consultas (SELECT)

    // Dados de acesso: ajuste a senha para a do seu MySQL.
    // (System.getenv só permite trocar os valores sem editar o código)
    String host = env("DB_HOST", "localhost");
    String port = env("DB_PORT", "3306");
    String database = env("DB_NAME", "trabalho_bd");
    String user = env("DB_USER", "root");
    String password = env("DB_PASSWORD", "root");
    String url = "jdbc:mysql://" + host + ":" + port + "/" + database;

    // Abre a conexão com o banco
    public Connection connectToDb() {
        try {
            connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            connection = null;
            System.out.println("Erro ao conectar com o banco de dados: " + e.getMessage());
        }
        return connection;
    }

    // Usado no início do programa para saber se o banco está acessível
    public boolean testarConexao() {
        boolean conectou = connectToDb() != null;
        fecharRecursos();
        return conectou;
    }

    // Fecha tudo o que foi aberto na operação (chamado no finally de cada método)
    protected void fecharRecursos() {
        try {
            if (rs != null) rs.close();
            if (pst != null) pst.close();
            if (st != null) st.close();
            if (connection != null) connection.close();
        } catch (SQLException e) {
            System.out.println("Erro ao fechar recursos: " + e.getMessage());
        }
        rs = null;
        pst = null;
        st = null;
        connection = null;
    }

    // Traduz os erros mais comuns das regras do banco para uma mensagem clara
    protected void mostrarErro(String acao, SQLException e) {
        switch (e.getErrorCode()) {
            case 1451 -> System.out.println("Não foi possível " + acao
                    + ": existem registros de outras tabelas ligados a este (chave estrangeira).");
            case 1452 -> System.out.println("Não foi possível " + acao
                    + ": um dos códigos informados não existe na tabela relacionada (chave estrangeira).");
            case 1062 -> System.out.println("Não foi possível " + acao
                    + ": já existe um registro com esse valor (campo UNIQUE ou chave primária).");
            default -> System.out.println("Erro ao " + acao + ": " + e.getMessage());
        }
    }

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor != null ? valor : padrao;
    }
}
