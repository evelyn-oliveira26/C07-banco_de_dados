package br.inatel.c07;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Operações da tabela Produto
public class ProdutoDAO extends ConnectionDAO {

    // CREATE
    public boolean inserir(Produto produto) {
        connectToDb();
        String sql = "INSERT INTO Produto (nome, descricao, categoria, valor) VALUES (?, ?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, produto.getNome());
            pst.setString(2, produto.getDescricao());
            pst.setString(3, produto.getCategoria());
            pst.setDouble(4, produto.getValor());
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserir o produto", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // READ: busca geral
    public List<Produto> listarTodos() {
        List<Produto> produtos = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Produto ORDER BY codigo_produto";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                produtos.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("listar os produtos", e);
        } finally {
            fecharRecursos();
        }
        return produtos;
    }

    // READ: busca por filtro (parte do nome)
    public List<Produto> buscarPorNome(String nome) {
        return buscar("SELECT * FROM Produto WHERE nome LIKE ? ORDER BY codigo_produto", "%" + nome + "%");
    }

    // READ: busca por filtro (parte da categoria)
    public List<Produto> buscarPorCategoria(String categoria) {
        return buscar("SELECT * FROM Produto WHERE categoria LIKE ? ORDER BY codigo_produto", "%" + categoria + "%");
    }

    // READ: busca por filtro (código)
    public Produto buscarPorCodigo(int codigo) {
        connectToDb();
        String sql = "SELECT * FROM Produto WHERE codigo_produto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            rs = pst.executeQuery();
            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException e) {
            mostrarErro("buscar o produto", e);
        } finally {
            fecharRecursos();
        }
        return null;
    }

    // UPDATE com filtro (código)
    public boolean atualizar(Produto produto) {
        connectToDb();
        String sql = "UPDATE Produto SET nome = ?, descricao = ?, categoria = ?, valor = ? WHERE codigo_produto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, produto.getNome());
            pst.setString(2, produto.getDescricao());
            pst.setString(3, produto.getCategoria());
            pst.setDouble(4, produto.getValor());
            pst.setInt(5, produto.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizar o produto", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // UPDATE sem filtro: reajusta o valor de TODOS os produtos.
    // Devolve quantas linhas foram alteradas.
    public int reajustarTodosValores(double percentual) {
        connectToDb();
        String sql = "UPDATE Produto SET valor = valor * (1 + ? / 100)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setDouble(1, percentual);
            return pst.executeUpdate();
        } catch (SQLException e) {
            mostrarErro("reajustar os valores", e);
            return 0;
        } finally {
            fecharRecursos();
        }
    }

    // DELETE: sempre com filtro (código)
    public boolean remover(int codigo) {
        connectToDb();
        String sql = "DELETE FROM Produto WHERE codigo_produto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover o produto", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    private List<Produto> buscar(String sql, String valor) {
        List<Produto> produtos = new ArrayList<>();
        connectToDb();
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, valor);
            rs = pst.executeQuery();
            while (rs.next()) {
                produtos.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os produtos", e);
        } finally {
            fecharRecursos();
        }
        return produtos;
    }

    private Produto montar(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getInt("codigo_produto"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getString("categoria"),
                rs.getDouble("valor"));
    }
}
