package br.inatel.c07;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Operações da tabela Setor
public class SetorDAO extends ConnectionDAO {

    // CREATE
    public boolean inserir(Setor setor) {
        connectToDb();
        String sql = "INSERT INTO Setor (nome, localizacao, descricao, codigo_empresa) VALUES (?, ?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, setor.getNome());
            pst.setString(2, setor.getLocalizacao());
            pst.setString(3, setor.getDescricao());
            pst.setInt(4, setor.getCodigoEmpresa());
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserir o setor", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // READ: busca geral
    public List<Setor> listarTodos() {
        List<Setor> setores = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Setor ORDER BY codigo_setor";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                setores.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("listar os setores", e);
        } finally {
            fecharRecursos();
        }
        return setores;
    }

    // READ: busca por filtro (parte do nome)
    public List<Setor> buscarPorNome(String nome) {
        List<Setor> setores = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Setor WHERE nome LIKE ? ORDER BY codigo_setor";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, "%" + nome + "%");
            rs = pst.executeQuery();
            while (rs.next()) {
                setores.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os setores", e);
        } finally {
            fecharRecursos();
        }
        return setores;
    }

    // READ: busca por filtro (empresa)
    public List<Setor> buscarPorEmpresa(int codigoEmpresa) {
        List<Setor> setores = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Setor WHERE codigo_empresa = ? ORDER BY codigo_setor";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoEmpresa);
            rs = pst.executeQuery();
            while (rs.next()) {
                setores.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os setores", e);
        } finally {
            fecharRecursos();
        }
        return setores;
    }

    // READ: busca por filtro (código)
    public Setor buscarPorCodigo(int codigo) {
        connectToDb();
        String sql = "SELECT * FROM Setor WHERE codigo_setor = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            rs = pst.executeQuery();
            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException e) {
            mostrarErro("buscar o setor", e);
        } finally {
            fecharRecursos();
        }
        return null;
    }

    // UPDATE com filtro (código)
    public boolean atualizar(Setor setor) {
        connectToDb();
        String sql = "UPDATE Setor SET nome = ?, localizacao = ?, descricao = ?, codigo_empresa = ? "
                + "WHERE codigo_setor = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, setor.getNome());
            pst.setString(2, setor.getLocalizacao());
            pst.setString(3, setor.getDescricao());
            pst.setInt(4, setor.getCodigoEmpresa());
            pst.setInt(5, setor.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizar o setor", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // DELETE: sempre com filtro (código)
    public boolean remover(int codigo) {
        connectToDb();
        String sql = "DELETE FROM Setor WHERE codigo_setor = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover o setor", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    private Setor montar(ResultSet rs) throws SQLException {
        return new Setor(
                rs.getInt("codigo_setor"),
                rs.getString("nome"),
                rs.getString("localizacao"),
                rs.getString("descricao"),
                rs.getInt("codigo_empresa"));
    }
}
