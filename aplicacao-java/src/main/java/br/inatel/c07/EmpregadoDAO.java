package br.inatel.c07;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Operações da tabela Empregado
public class EmpregadoDAO extends ConnectionDAO {

    // CREATE
    public boolean inserir(Empregado emp) {
        connectToDb();
        String sql = "INSERT INTO Empregado (nome, cpf, data_nascimento, cargo, salario, codigo_setor, "
                + "codigo_responsavel) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, emp.getNome());
            pst.setString(2, emp.getCpf());
            pst.setDate(3, Date.valueOf(emp.getDataNascimento()));
            pst.setString(4, emp.getCargo());
            pst.setDouble(5, emp.getSalario());
            pst.setInt(6, emp.getCodigoSetor());
            setResponsavel(7, emp.getCodigoResponsavel());
            pst.execute();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserir o empregado", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // READ: busca geral
    public List<Empregado> listarTodos() {
        List<Empregado> empregados = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Empregado ORDER BY codigo_empregado";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                empregados.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("listar os empregados", e);
        } finally {
            fecharRecursos();
        }
        return empregados;
    }

    // READ: busca por filtro (parte do nome)
    public List<Empregado> buscarPorNome(String nome) {
        return buscar("SELECT * FROM Empregado WHERE nome LIKE ? ORDER BY codigo_empregado", "%" + nome + "%");
    }

    // READ: busca por filtro (parte do cargo)
    public List<Empregado> buscarPorCargo(String cargo) {
        return buscar("SELECT * FROM Empregado WHERE cargo LIKE ? ORDER BY codigo_empregado", "%" + cargo + "%");
    }

    // READ: busca por filtro (setor)
    public List<Empregado> buscarPorSetor(int codigoSetor) {
        List<Empregado> empregados = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM Empregado WHERE codigo_setor = ? ORDER BY codigo_empregado";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigoSetor);
            rs = pst.executeQuery();
            while (rs.next()) {
                empregados.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os empregados", e);
        } finally {
            fecharRecursos();
        }
        return empregados;
    }

    // READ: busca por filtro (código)
    public Empregado buscarPorCodigo(int codigo) {
        connectToDb();
        String sql = "SELECT * FROM Empregado WHERE codigo_empregado = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            rs = pst.executeQuery();
            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException e) {
            mostrarErro("buscar o empregado", e);
        } finally {
            fecharRecursos();
        }
        return null;
    }

    // UPDATE com filtro (código)
    public boolean atualizar(Empregado emp) {
        connectToDb();
        String sql = "UPDATE Empregado SET nome = ?, cpf = ?, data_nascimento = ?, cargo = ?, salario = ?, "
                + "codigo_setor = ?, codigo_responsavel = ? WHERE codigo_empregado = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, emp.getNome());
            pst.setString(2, emp.getCpf());
            pst.setDate(3, Date.valueOf(emp.getDataNascimento()));
            pst.setString(4, emp.getCargo());
            pst.setDouble(5, emp.getSalario());
            pst.setInt(6, emp.getCodigoSetor());
            setResponsavel(7, emp.getCodigoResponsavel());
            pst.setInt(8, emp.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizar o empregado", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // UPDATE sem filtro: reajusta o salário de TODOS os empregados.
    // Devolve quantas linhas foram alteradas.
    public int reajustarTodosSalarios(double percentual) {
        connectToDb();
        String sql = "UPDATE Empregado SET salario = salario * (1 + ? / 100)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setDouble(1, percentual);
            return pst.executeUpdate();
        } catch (SQLException e) {
            mostrarErro("reajustar os salários", e);
            return 0;
        } finally {
            fecharRecursos();
        }
    }

    // DELETE: sempre com filtro (código)
    public boolean remover(int codigo) {
        connectToDb();
        String sql = "DELETE FROM Empregado WHERE codigo_empregado = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, codigo);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("remover o empregado", e);
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Busca com um parâmetro de texto (usada pelas buscas por nome e por cargo)
    private List<Empregado> buscar(String sql, String valor) {
        List<Empregado> empregados = new ArrayList<>();
        connectToDb();
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, valor);
            rs = pst.executeQuery();
            while (rs.next()) {
                empregados.add(montar(rs));
            }
        } catch (SQLException e) {
            mostrarErro("buscar os empregados", e);
        } finally {
            fecharRecursos();
        }
        return empregados;
    }

    // O responsável é opcional: quando não há, grava NULL na coluna
    private void setResponsavel(int posicao, Integer codigoResponsavel) throws SQLException {
        if (codigoResponsavel == null) {
            pst.setNull(posicao, Types.INTEGER);
        } else {
            pst.setInt(posicao, codigoResponsavel);
        }
    }

    private Empregado montar(ResultSet rs) throws SQLException {
        return new Empregado(
                rs.getInt("codigo_empregado"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getDate("data_nascimento").toLocalDate(),
                rs.getString("cargo"),
                rs.getDouble("salario"),
                rs.getInt("codigo_setor"),
                rs.getObject("codigo_responsavel", Integer.class));
    }
}
