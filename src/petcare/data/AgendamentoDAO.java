package petcare.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import petcare.model.Agendamento;
import petcare.model.Cliente;
import petcare.model.Pet;
import petcare.model.Servico;

/**
 * Operações de persistência e filtro da tabela agendamentos no MySQL.
 */
public class AgendamentoDAO {

    public int inserir(Agendamento ag) throws SQLException {
        String sql = "INSERT INTO agendamentos (data_hora, status, valor_final, pet_id, servico_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ag.getDataHora());
            ps.setString(2, ag.getStatus());
            ps.setDouble(3, ag.getValorFinal());
            ps.setInt(4, ag.getPet().getId());
            ps.setInt(5, ag.getServico().getId());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGerado = keys.getInt(1);
                    ag.setId(idGerado);
                    return idGerado;
                }
            }
        }
        return -1;
    }

    public void atualizarStatus(int idAgendamento, String novoStatus) throws SQLException {
        String sql = "UPDATE agendamentos SET status = ? WHERE id = ?";
        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, novoStatus);
            ps.setInt(2, idAgendamento);
            ps.executeUpdate();
        }
    }

    public List<Agendamento> listar(String filtroTexto, String filtroStatus) throws SQLException {
        List<Agendamento> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT a.id, a.data_hora, a.status, a.valor_final, "
                + "p.id AS pet_id, p.nome AS pet_nome, p.especie AS pet_especie, p.raca AS pet_raca, p.peso AS pet_peso, "
                + "c.id AS cli_id, c.nome AS cli_nome, c.cpf AS cli_cpf, c.telefone AS cli_tel, c.email AS cli_email, "
                + "s.id AS srv_id, s.nome AS srv_nome, s.descricao AS srv_desc, s.valor_base AS srv_valor "
                + "FROM agendamentos a "
                + "INNER JOIN pets p ON a.pet_id = p.id "
                + "INNER JOIN clientes c ON p.cliente_id = c.id "
                + "INNER JOIN servicos s ON a.servico_id = s.id "
                + "WHERE (LOWER(p.nome) LIKE ? OR LOWER(c.nome) LIKE ?) "
        );

        boolean filtrarPorStatus = filtroStatus != null && !filtroStatus.equalsIgnoreCase("Todos");
        if (filtrarPorStatus) {
            sql.append("AND LOWER(a.status) = LOWER(?) ");
        }
        sql.append("ORDER BY a.id");

        String termo = "%" + (filtroTexto == null ? "" : filtroTexto.trim().toLowerCase()) + "%";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, termo);
            ps.setString(2, termo);
            if (filtrarPorStatus) {
                ps.setString(3, filtroStatus);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente tutor = new Cliente(
                            rs.getInt("cli_id"),
                            rs.getString("cli_nome"),
                            rs.getString("cli_cpf"),
                            rs.getString("cli_tel"),
                            rs.getString("cli_email")
                    );
                    Pet pet = new Pet(
                            rs.getInt("pet_id"),
                            rs.getString("pet_nome"),
                            rs.getString("pet_especie"),
                            rs.getString("pet_raca"),
                            rs.getDouble("pet_peso"),
                            tutor
                    );
                    Servico servico = new Servico(
                            rs.getInt("srv_id"),
                            rs.getString("srv_nome"),
                            rs.getString("srv_desc"),
                            rs.getDouble("srv_valor")
                    );
                    lista.add(new Agendamento(
                            rs.getInt("id"),
                            rs.getString("data_hora"),
                            rs.getString("status"),
                            rs.getDouble("valor_final"),
                            pet,
                            servico
                    ));
                }
            }
        }
        return lista;
    }
}
