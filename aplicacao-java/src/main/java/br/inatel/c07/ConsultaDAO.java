package br.inatel.c07;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Consultas com JOIN que juntam várias tabelas (uma para cada tipo de relacionamento)
public class ConsultaDAO extends ConnectionDAO {

    // 1:N -> Empresa tem vários Setores, Setor tem vários Empregados.
    // LEFT JOIN no responsável: quem não tem chefe (NULL) também aparece.
    public List<String> empregadosPorSetorEEmpresa() {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT e.nome AS empregado, e.cargo, s.nome AS setor, emp.nome AS empresa, "
                + "r.nome AS responsavel "
                + "FROM Empregado e "
                + "INNER JOIN Setor s ON s.codigo_setor = e.codigo_setor "
                + "INNER JOIN Empresa emp ON emp.codigo_empresa = s.codigo_empresa "
                + "LEFT JOIN Empregado r ON r.codigo_empregado = e.codigo_responsavel "
                + "ORDER BY emp.nome, s.nome, e.nome";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                String responsavel = rs.getString("responsavel");
                linhas.add(rs.getString("empregado") + " (" + rs.getString("cargo") + ")"
                        + " | setor: " + rs.getString("setor")
                        + " | empresa: " + rs.getString("empresa")
                        + " | responsável: " + (responsavel == null ? "-" : responsavel));
            }
        } catch (SQLException e) {
            mostrarErro("executar a consulta", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }

    // 1:1 -> cada Projeto tem um produto principal, e cada Produto é principal de no máximo um Projeto.
    // LEFT JOIN: os produtos que não têm projeto também aparecem.
    public List<String> produtosEProjetos() {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT p.nome AS produto, pj.nome AS projeto, pj.orcamento "
                + "FROM Produto p "
                + "LEFT JOIN Projeto pj ON pj.codigo_produto = p.codigo_produto "
                + "ORDER BY p.nome";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                String projeto = rs.getString("projeto");
                linhas.add(rs.getString("produto") + " -> "
                        + (projeto == null ? "sem projeto"
                                : "projeto: " + projeto + String.format(" (R$ %,.2f)", rs.getDouble("orcamento"))));
            }
        } catch (SQLException e) {
            mostrarErro("executar a consulta", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }

    // N:M -> um Empregado participa de vários Projetos e um Projeto tem vários Empregados.
    // O JOIN passa pela tabela intermediária Participacao_Projeto.
    public List<String> participantesDosProjetos() {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT pj.nome AS projeto, e.nome AS empregado, e.cargo "
                + "FROM Participacao_Projeto pp "
                + "INNER JOIN Projeto pj ON pj.codigo_projeto = pp.codigo_projeto "
                + "INNER JOIN Empregado e ON e.codigo_empregado = pp.codigo_empregado "
                + "ORDER BY pj.nome, e.nome";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                linhas.add(rs.getString("projeto") + " | " + rs.getString("empregado")
                        + " (" + rs.getString("cargo") + ")");
            }
        } catch (SQLException e) {
            mostrarErro("executar a consulta", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }

    // N:M -> um Produto aparece em várias Produções e uma Produção tem vários Produtos.
    // O JOIN passa por Detalhe_Producao e os resultados são agrupados por produto.
    public List<String> totalFabricadoPorProduto() {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT p.nome AS produto, COUNT(pr.codigo_producao) AS qtd_producoes, "
                + "SUM(d.quantidade_produto) AS total_fabricado, "
                + "SUM(d.quantidade_produto * p.valor) AS valor_produzido "
                + "FROM Produto p "
                + "INNER JOIN Detalhe_Producao d ON d.codigo_produto = p.codigo_produto "
                + "INNER JOIN Producao pr ON pr.codigo_producao = d.codigo_producao "
                + "GROUP BY p.codigo_produto, p.nome "
                + "ORDER BY valor_produzido DESC";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                linhas.add(rs.getString("produto")
                        + " | " + rs.getInt("qtd_producoes") + " produções"
                        + " | " + rs.getInt("total_fabricado") + " unidades"
                        + String.format(" | R$ %,.2f", rs.getDouble("valor_produzido")));
            }
        } catch (SQLException e) {
            mostrarErro("executar a consulta", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }

    // Usa a view resumo_producao e a function valor_producao criadas no banco (entrega 2)
    public List<String> resumoProducao() {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM resumo_producao ORDER BY codigo_producao";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                // valor_total vem NULL quando a produção ainda não tem produtos
                Double valor = rs.getObject("valor_total") == null ? null : rs.getDouble("valor_total");
                linhas.add("[" + rs.getInt("codigo_producao") + "] " + rs.getDate("data") + " - " + rs.getString("turno")
                        + " | " + rs.getString("setor") + " | " + rs.getString("empresa")
                        + " | " + rs.getInt("quantidade_produzida") + " unidades"
                        + " | " + (valor == null ? "sem produtos" : String.format("R$ %,.2f", valor)));
            }
        } catch (SQLException e) {
            mostrarErro("executar a consulta", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }
}
