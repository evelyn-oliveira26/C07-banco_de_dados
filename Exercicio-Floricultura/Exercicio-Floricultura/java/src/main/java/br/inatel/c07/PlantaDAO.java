package br.inatel.c07;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlantaDAO extends ConnectionDAO {

    // Questão 1
    public boolean inserirPlanta(Planta planta) {
        connectToDb();
        String sql = "INSERT INTO planta (nome, especie, preco, estoque) VALUES (?, ?, ?, ?)";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, planta.getNome());
            pst.setString(2, planta.getEspecie());
            pst.setDouble(3, planta.getPreco());
            pst.setInt(4, planta.getEstoque());
            pst.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao inserir: " + e.getMessage());
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Questão 2
    public List<Planta> listarPlantas() {
        List<Planta> plantas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM planta ORDER BY id";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                plantas.add(new Planta(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("especie"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        } finally {
            fecharRecursos();
        }
        return plantas;
    }

    // Questão 3
    public List<Planta> buscarPorEspecie(String especie) {
        List<Planta> plantas = new ArrayList<>();
        connectToDb();
        String sql = "SELECT * FROM planta WHERE especie = ? ORDER BY id";
        try {
            pst = connection.prepareStatement(sql);
            pst.setString(1, especie);
            rs = pst.executeQuery();
            while (rs.next()) {
                plantas.add(new Planta(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("especie"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        } finally {
            fecharRecursos();
        }
        return plantas;
    }

    // Questão 4
    public boolean atualizarPreco(int id, double novoPreco) {
        connectToDb();
        String sql = "UPDATE planta SET preco = ? WHERE id = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setDouble(1, novoPreco);
            pst.setInt(2, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar: " + e.getMessage());
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Questão 5
    public boolean removerPlanta(int id) {
        connectToDb();
        String sql = "DELETE FROM planta WHERE id = ?";
        try {
            pst = connection.prepareStatement(sql);
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao remover: " + e.getMessage());
            return false;
        } finally {
            fecharRecursos();
        }
    }

    // Questão 6
    public double valorTotalEstoque() {
        connectToDb();
        String sql = "SELECT COALESCE(SUM(preco * estoque), 0) AS total FROM planta";
        try {
            st = connection.createStatement();
            rs = st.executeQuery(sql);
            if (rs.next()) {
                return rs.getDouble("total");
            }
            return 0.0;
        } catch (SQLException e) {
            System.out.println("Erro ao calcular total: " + e.getMessage());
            return 0.0;
        } finally {
            fecharRecursos();
        }
    }

    private void fecharRecursos() {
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
    }
}
