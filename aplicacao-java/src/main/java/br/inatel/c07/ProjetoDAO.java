package br.inatel.c07;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Operações da tabela Projeto e da tabela intermediária Participacao_Projeto (N:M com Empregado)
public class ProjetoDAO extends ConnectionDAO {

    // CREATE
    public boolean inserir(Projeto projeto) {
        connectToDb();
        String sql = "INSERT INTO Projeto (nome, descricao, data_inicio, data_termino, orcamento, "
                + "codigo_empresa, codigo_produto) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            preencher(projeto);
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserir o projeto", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // READ: busca geral
    public List<Projeto> listarTodos() {
        List<Projeto> projetos = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Projeto ORDER BY codigo_projeto";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                projetos.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("listar os projetos", e);
        } finally {
            fecharRecursos();
        }
        return projetos;
    }

    // READ: busca por filtro (parte do nome)
    public List<Projeto> buscarPorNome(String nome) {
        List<Projeto> projetos = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Projeto WHERE nome LIKE ? ORDER BY codigo_projeto";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, "%" + nome + "%");
            rs = pst.executeQuery();
            while (rs.next()) {
                projetos.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os projetos", e);
        } finally {
            fecharRecursos();
        }
        return projetos;
    }

    // READ: busca por filtro (empresa)
    public List<Projeto> buscarPorEmpresa(int codigoEmpresa) {
        List<Projeto> projetos = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Projeto WHERE codigo_empresa = ? ORDER BY codigo_projeto";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoEmpresa);
            rs = pst.executeQuery();
            while (rs.next()) {
                projetos.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os projetos", e);
        } finally {
            fecharRecursos();
        }
        return projetos;
    }

    // READ: busca por filtro (código)
    public Projeto buscarPorCodigo(int codigo) {
        connectToDb();
        String sql = "SELECT * FROM Projeto WHERE codigo_projeto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            rs = pst.executeQuery();
            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException e) {
            mostrarErro("buscar o projeto", e);
        } finally {
            fecharRecursos();
        }
        return null;
    }

    // UPDATE com filtro (código)
    public boolean atualizar(Projeto projeto) {
        connectToDb();
        String sql = "UPDATE Projeto SET nome = ?, descricao = ?, data_inicio = ?, data_termino = ?, "
                + "orcamento = ?, codigo_empresa = ?, codigo_produto = ? WHERE codigo_projeto = ?";
        try {
            pst = connection.prepareStatement(sql);
            preencher(projeto);
            pst.setInt(8, projeto.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizar o projeto", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // DELETE: sempre com filtro (código)
    public boolean remover(int codigo) {
        connectToDb();
        String sql = "DELETE FROM Projeto WHERE codigo_projeto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover o projeto (remova antes os participantes dele)", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // ---------- Participacao_Projeto (N:M entre Empregado e Projeto) ----------

    public boolean adicionarParticipante(int codigoProjeto, int codigoEmpregado) {
        connectToDb();
        String sql = "INSERT INTO Participacao_Projeto (codigo_empregado, codigo_projeto) VALUES (?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoEmpregado);
            pst.setInt(2, codigoProjeto);
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("adicionar o participante", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Remove a participação (filtro pela chave composta): o empregado e o projeto continuam cadastrados
    public boolean removerParticipante(int codigoProjeto, int codigoEmpregado) {
        connectToDb();
        String sql = "DELETE FROM Participacao_Projeto WHERE codigo_empregado = ? AND codigo_projeto = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoEmpregado);
            pst.setInt(2, codigoProjeto);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover o participante", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Lista os participantes de um projeto (JOIN N:M passando por Participacao_Projeto)
    public List<String> listarParticipantes(int codigoProjeto) {
        List<String> linhas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT e.codigo_empregado, e.nome, e.cargo "
                + "FROM Participacao_Projeto pp "
                + "INNER JOIN Empregado e ON e.codigo_empregado = pp.codigo_empregado "
                + "WHERE pp.codigo_projeto = ? "
                + "ORDER BY e.nome";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoProjeto);
            rs = pst.executeQuery();
            while (rs.next()) {
                linhas.add("[" + rs.getInt("codigo_empregado") + "] " + rs.getString("nome")
                        + " - " + rs.getString("cargo"));
            }
        } catch (SQLException e) {
            mostrarErro("listar os participantes", e);
        } finally {
            fecharRecursos();
        }
        return linhas;
    }

    // Preenche os 7 primeiros parâmetros (?) do INSERT e do UPDATE, que são os mesmos
    private void preencher(Projeto projeto) throws SQLException {
        pst.setString(1, projeto.getNome());
        pst.setString(2, projeto.getDescricao());
        pst.setDate(3, Date.valueOf(projeto.getDataInicio()));
        pst.setDate(4, Date.valueOf(projeto.getDataTermino()));
        pst.setDouble(5, projeto.getOrcamento());
        pst.setInt(6, projeto.getCodigoEmpresa());
        pst.setInt(7, projeto.getCodigoProduto());
    }

    private Projeto montar(ResultSet rs) throws SQLException {
        return new Projeto(
                rs.getInt("codigo_projeto"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getDate("data_inicio").toLocalDate(),
                rs.getDate("data_termino").toLocalDate(),
                rs.getDouble("orcamento"),
                rs.getInt("codigo_empresa"),
                rs.getInt("codigo_produto"));
    }
}
