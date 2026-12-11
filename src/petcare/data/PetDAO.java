package petcare.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import petcare.model.Cliente;
import petcare.model.Pet;

/**
 * Operações CRUD da tabela pets no MySQL (com JOIN em clientes).
 */
public class PetDAO {

    public void inserir(Pet p) throws SQLException {
        String sql = "INSERT INTO pets (nome, especie, raca, peso, cliente_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getEspecie());
            ps.setString(3, p.getRaca());
            ps.setDouble(4, p.getPeso());
            ps.setInt(5, p.getCliente().getId());
            ps.executeUpdate();
        }
    }

    public void atualizar(Pet p) throws SQLException {
        String sql = "UPDATE pets SET nome = ?, especie = ?, raca = ?, peso = ?, cliente_id = ? WHERE id = ?";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getEspecie());
            ps.setString(3, p.getRaca());
            ps.setDouble(4, p.getPeso());
            ps.setInt(5, p.getCliente().getId());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM pets WHERE id = ?";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean possuiAgendamentos(int petId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM agendamentos WHERE pet_id = ?";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, petId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Pet> listar(String filtro) throws SQLException {
        List<Pet> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.nome, p.especie, p.raca, p.peso, "
                + "c.id AS cli_id, c.nome AS cli_nome, c.cpf AS cli_cpf, "
                + "c.telefone AS cli_tel, c.email AS cli_email "
                + "FROM pets p "
                + "INNER JOIN clientes c ON p.cliente_id = c.id "
                + "WHERE LOWER(p.nome) LIKE ? OR LOWER(p.raca) LIKE ? OR LOWER(c.nome) LIKE ? "
                + "ORDER BY p.id";
        String termo = "%" + (filtro == null ? "" : filtro.trim().toLowerCase()) + "%";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, termo);
            ps.setString(2, termo);
            ps.setString(3, termo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente tutor = new Cliente(
                            rs.getInt("cli_id"),
                            rs.getString("cli_nome"),
                            rs.getString("cli_cpf"),
                            rs.getString("cli_tel"),
                            rs.getString("cli_email")
                    );
                    lista.add(new Pet(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("especie"),
                            rs.getString("raca"),
                            rs.getDouble("peso"),
                            tutor
                    ));
                }
            }
        }
        return lista;
    }
}
