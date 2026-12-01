package br.inatel.c07;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Operações da tabela Empresa
public class EmpresaDAO extends ConnectionDAO {

    // CREATE
    public boolean inserir(Empresa empresa) {
        connectToDb();
        String sql = "INSERT INTO Empresa (nome, cnpj, endereco, telefone) VALUES (?, ?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, empresa.getNome());
            pst.setString(2, empresa.getCnpj());
            pst.setString(3, empresa.getEndereco());
            pst.setString(4, empresa.getTelefone());
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserir a empresa", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // READ: busca geral
    public List<Empresa> listarTodas() {
        List<Empresa> empresas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Empresa ORDER BY codigo_empresa";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                empresas.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("listar as empresas", e);
        } finally {
            fecharRecursos();
        }
        return empresas;
    }

    // READ: busca por filtro (parte do nome)
    public List<Empresa> buscarPorNome(String nome) {
        List<Empresa> empresas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Empresa WHERE nome LIKE ? ORDER BY codigo_empresa";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, "%" + nome + "%");
            rs = pst.executeQuery();
            while (rs.next()) {
                empresas.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar as empresas", e);
        } finally {
            fecharRecursos();
        }
        return empresas;
    }

    // READ: busca por filtro (código)
    public Empresa buscarPorCodigo(int codigo) {
        connectToDb();
        String sql = "SELECT * FROM Empresa WHERE codigo_empresa = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            rs = pst.executeQuery();
            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException e) {
            mostrarErro("buscar a empresa", e);
        } finally {
            fecharRecursos();
        }
        return null;
    }

    // UPDATE com filtro (código)
    public boolean atualizar(Empresa empresa) {
        connectToDb();
        String sql = "UPDATE Empresa SET nome = ?, cnpj = ?, endereco = ?, telefone = ? WHERE codigo_empresa = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, empresa.getNome());
            pst.setString(2, empresa.getCnpj());
            pst.setString(3, empresa.getEndereco());
            pst.setString(4, empresa.getTelefone());
            pst.setInt(5, empresa.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizar a empresa", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // DELETE: sempre com filtro (código)
    public boolean remover(int codigo) {
        connectToDb();
        String sql = "DELETE FROM Empresa WHERE codigo_empresa = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover a empresa", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Transforma a linha atual do ResultSet em um objeto Empresa
    private Empresa montar(ResultSet rs) throws SQLException {
        return new Empresa(
                rs.getInt("codigo_empresa"),
                rs.getString("nome"),
                rs.getString("cnpj"),
                rs.getString("endereco"),
                rs.getString("telefone"));
    }
}
