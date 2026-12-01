package br.inatel.c07;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Operações da tabela Producao e da tabela intermediária Detalhe_Producao (N:M com Produto)
public class ProducaoDAO extends ConnectionDAO {

    // CREATE: a quantidade começa em 0 e é preenchida pelo trigger
    public boolean inserir(Producao producao) {
        connectToDb();
        String sql = "INSERT INTO Producao (data, quantidade_produzida, turno, codigo_setor) VALUES (?, 0, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setDate(1, Date.valueOf(producao.getData()));
            pst.setString(2, producao.getTurno());
            pst.setInt(3, producao.getCodigoSetor());
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserir a produção", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // READ: busca geral
    public List<Producao> listarTodas() {
        List<Producao> producoes = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Producao ORDER BY codigo_producao";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                producoes.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("listar as produções", e);
        } finally {
            fecharRecursos();
        }
        return producoes;
    }

    // READ: busca por filtro (data)
    public List<Producao> buscarPorData(LocalDate data) {
        List<Producao> producoes = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Producao WHERE data = ? ORDER BY codigo_producao";
        try {
            pst = connection.prepareStatement(sql);
            pst.setDate(1, Date.valueOf(data));
            rs = pst.executeQuery();
            while (rs.next()) {
                producoes.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar as produções", e);
        } finally {
            fecharRecursos();
        }
        return producoes;
    }

    // READ: busca por filtro (setor)
    public List<Producao> buscarPorSetor(int codigoSetor) {
        List<Producao> producoes = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Producao WHERE codigo_setor = ? ORDER BY codigo_producao";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoSetor);
            rs = pst.executeQuery();
            while (rs.next()) {
                producoes.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar as produções", e);
        } finally {
            fecharRecursos();
        }
        return producoes;
    }

    // READ: busca por filtro (código)
    public Producao buscarPorCodigo(int codigo) {
        connectToDb();
        String sql = "SELECT * FROM Producao WHERE codigo_producao = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            rs = pst.executeQuery();
            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException e) {
            mostrarErro("buscar a produção", e);
        } finally {
            fecharRecursos();
        }
        return null;
    }

    // UPDATE com filtro (código). A quantidade não é alterada aqui: quem cuida dela é o trigger.
    public boolean atualizar(Producao producao) {
        connectToDb();
        String sql = "UPDATE Producao SET data = ?, turno = ?, codigo_setor = ? WHERE codigo_producao = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setDate(1, Date.valueOf(producao.getData()));
            pst.setString(2, producao.getTurno());
            pst.setInt(3, producao.getCodigoSetor());
            pst.setInt(4, producao.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizar a produção", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // DELETE: sempre com filtro (código)
    public boolean remover(int codigo) {
        connectToDb();
        String sql = "DELETE FROM Producao WHERE codigo_producao = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover a produção (remova antes os produtos dela)", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // ---------- Detalhe_Producao (N:M entre Producao e Produto) ----------

    // Adiciona um produto à produção. O trigger detalhe_producao_insert atualiza o total.
    public boolean adicionarProduto(int codigoProducao, int codigoProduto, int quantidade) {
        connectToDb();
        String sql = "INSERT INTO Detalhe_Producao (codigo_producao, codigo_produto, quantidade_produto) "
                + "VALUES (?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoProducao);
            pst.setInt(2, codigoProduto);
            pst.setInt(3, quantidade);
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("adicionar o produto à produção", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Remove um produto da produção (filtro pela chave composta). O trigger detalhe_producao_delete atualiza o total.
    public boolean removerProduto(int codigoProducao, int codigoProduto) {
        connectToDb();
        String sql = "DELETE FROM Detalhe_Producao WHERE codigo_producao = ? AND codigo_produto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoProducao);
            pst.setInt(2, codigoProduto);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover o produto da produção", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Lista os produtos de uma produção (JOIN N:M passando por Detalhe_Producao)
    public List<String> listarProdutos(int codigoProducao) {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT p.codigo_produto, p.nome, d.quantidade_produto "
                + "FROM Detalhe_Producao d "
                + "INNER JOIN Produto p ON p.codigo_produto = d.codigo_produto "
                + "WHERE d.codigo_producao = ? "
                + "ORDER BY p.nome";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoProducao);
            rs = pst.executeQuery();
            while (rs.next()) {
                linhas.add("[" + rs.getInt("codigo_produto") + "] " + rs.getString("nome")
                        + " - " + rs.getInt("quantidade_produto") + " unidades");
            }
        } catch (SQLException e) {
            mostrarErro("listar os produtos da produção", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }

    private Producao montar(ResultSet rs) throws SQLException {
        return new Producao(
                rs.getInt("codigo_producao"),
                rs.getDate("data").toLocalDate(),
                rs.getInt("quantidade_produzida"),
                rs.getString("turno"),
                rs.getInt("codigo_setor"));
    }
}
