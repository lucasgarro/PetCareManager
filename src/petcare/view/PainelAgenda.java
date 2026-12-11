package petcare.view;

import java.awt.Font;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import petcare.data.AgendamentoDAO;
import petcare.data.PetDAO;
import petcare.data.ServicoDAO;
import petcare.model.Agendamento;
import petcare.model.Pet;
import petcare.model.Servico;

/**
 * Tela 5: Gestão de Agendamentos (RF04) e Filtro de Agenda (RF05) integrados ao MySQL.
 */
public class PainelAgenda extends JPanel {

    private JComboBox<Pet> cbPet;
    private JComboBox<Servico> cbServico;
    private JTextField txtDataHora, txtBusca;
    private JComboBox<String> cbFiltroStatus;
    private JLabel lblValorCalculado;
    private JTable tabela;
    private DefaultTableModel modelo;

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final PetDAO petDAO = new PetDAO();
    private final ServicoDAO servicoDAO = new ServicoDAO();

    public PainelAgenda() {
        setLayout(null);
        setBackground(TemaUI.FUNDO);

        JLabel lblTitulo = new JLabel("Agenda e Agendamentos (RF04 & RF05)");
        lblTitulo.setFont(TemaUI.FONTE_TITULO);
        lblTitulo.setForeground(TemaUI.TEXTO_PRINCIPAL);
        lblTitulo.setBounds(24, 16, 480, 28);
        add(lblTitulo);

        JLabel lblSub = new JLabel("Agende atendimentos com cálculo automático de valor e controle o status da fila");
        lblSub.setFont(TemaUI.FONTE_SUBTITULO);
        lblSub.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblSub.setBounds(24, 44, 580, 20);
        add(lblSub);

        JLabel lblAtalhos = new JLabel("  Atalhos: Alt+S | Alt+P | Esc  ");
        lblAtalhos.setFont(TemaUI.FONTE_PEQUENA);
        lblAtalhos.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblAtalhos.setOpaque(true);
        lblAtalhos.setBackground(TemaUI.SUPERFICIE);
        lblAtalhos.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        lblAtalhos.setBounds(618, 20, 182, 30);
        add(lblAtalhos);

        JPanel cardForm = new JPanel(null);
        cardForm.setBackground(TemaUI.SUPERFICIE);
        cardForm.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        cardForm.setBounds(24, 74, 776, 174);
        add(cardForm);

        JLabel l1 = TemaUI.criarLabel("Pet (com Tutor e Porte) *");
        l1.setBounds(18, 12, 300, 18);
        cardForm.add(l1);
        cbPet = new JComboBox<>();
        cbPet.setFont(TemaUI.FONTE_TEXTO);
        cbPet.setBackground(TemaUI.SUPERFICIE);
        cbPet.setBounds(18, 32, 360, 34);
        cbPet.addActionListener(e -> atualizarValorCalculado());
        cardForm.add(cbPet);

        JLabel l2 = TemaUI.criarLabel("Serviço *");
        l2.setBounds(394, 12, 300, 18);
        cardForm.add(l2);
        cbServico = new JComboBox<>();
        cbServico.setFont(TemaUI.FONTE_TEXTO);
        cbServico.setBackground(TemaUI.SUPERFICIE);
        cbServico.setBounds(394, 32, 364, 34);
        cbServico.addActionListener(e -> atualizarValorCalculado());
        cardForm.add(cbServico);

        JLabel l3 = TemaUI.criarLabel("Data e Hora *");
        l3.setBounds(18, 76, 180, 18);
        cardForm.add(l3);
        txtDataHora = new JTextField("17/12/2026 10:00");
        TemaUI.estilizarCampo(txtDataHora, "Formato sugerido: DD/MM/AAAA HH:MM");
        txtDataHora.setBounds(18, 96, 204, 34);
        cardForm.add(txtDataHora);

        JLabel l4 = TemaUI.criarLabel("Valor Final Calculado (RN03)");
        l4.setBounds(238, 76, 240, 18);
        cardForm.add(l4);

        lblValorCalculado = new JLabel("  R$ 0,00");
        lblValorCalculado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblValorCalculado.setForeground(TemaUI.PRIMARIA);
        lblValorCalculado.setOpaque(true);
        lblValorCalculado.setBackground(TemaUI.DESTAQUE_FUNDO);
        lblValorCalculado.setBorder(BorderFactory.createLineBorder(TemaUI.PRIMARIA, 1));
        lblValorCalculado.setBounds(238, 96, 254, 34);
        cardForm.add(lblValorCalculado);

        JButton btnConfirmar = TemaUI.criarBotao("Confirmar Agendamento (Alt+S)", TemaUI.SUCESSO, KeyEvent.VK_S,
                "Registrar novo agendamento");
        btnConfirmar.setBounds(508, 94, 250, 38);
        btnConfirmar.addActionListener(e -> confirmarAgendamento());
        cardForm.add(btnConfirmar);

        JLabel lblRn04 = new JLabel("RN04: Todo novo agendamento inicia com status 'Agendado', podendo ser alterado para 'Concluído' ou 'Cancelado'.");
        lblRn04.setFont(TemaUI.FONTE_PEQUENA);
        lblRn04.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblRn04.setBounds(18, 144, 740, 18);
        cardForm.add(lblRn04);

        JPanel cardLista = new JPanel(null);
        cardLista.setBackground(TemaUI.SUPERFICIE);
        cardLista.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        cardLista.setBounds(24, 260, 776, 338);
        add(cardLista);

        txtBusca = new JTextField();
        TemaUI.estilizarCampo(txtBusca, "Filtrar por nome do cliente ou do pet");
        txtBusca.setBounds(18, 14, 380, 36);
        cardLista.add(txtBusca);

        cbFiltroStatus = new JComboBox<>(new String[]{"Todos", "Agendado", "Concluído", "Cancelado"});
        cbFiltroStatus.setFont(TemaUI.FONTE_TEXTO);
        cbFiltroStatus.setBackground(TemaUI.SUPERFICIE);
        cbFiltroStatus.setBounds(410, 14, 188, 36);
        cbFiltroStatus.addActionListener(e -> filtrarTabela());
        cardLista.add(cbFiltroStatus);

        JButton btnPesquisar = TemaUI.criarBotao("Pesquisar (Alt+P)", TemaUI.PRIMARIA, KeyEvent.VK_P, "Aplicar filtros na agenda");
        btnPesquisar.setBounds(610, 14, 148, 36);
        btnPesquisar.addActionListener(e -> filtrarTabela());
        cardLista.add(btnPesquisar);

        modelo = new DefaultTableModel(new Object[]{"ID", "Data/Hora", "Tutor", "Pet (Porte)", "Serviço", "Valor", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        TemaUI.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(115);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(145);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(85);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(105);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        scroll.setBounds(18, 62, 740, 214);
        cardLista.add(scroll);

        JLabel lblAcao = new JLabel("Selecione um agendamento acima para atualizar o status:");
        lblAcao.setFont(TemaUI.FONTE_SUBTITULO);
        lblAcao.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblAcao.setBounds(18, 294, 360, 22);
        cardLista.add(lblAcao);

        JButton btnConcluir = TemaUI.criarBotao("✓ Concluir Atendimento", TemaUI.SUCESSO, 0, "Marcar atendimento como Concluído");
        btnConcluir.setBounds(364, 286, 188, 38);
        btnConcluir.addActionListener(e -> alterarStatus(true));
        cardLista.add(btnConcluir);

        JButton btnCancelar = TemaUI.criarBotao("✕ Cancelar Agendamento", TemaUI.ERRO, 0, "Cancelar agendamento selecionado");
        btnCancelar.setBounds(566, 286, 192, 38);
        btnCancelar.addActionListener(e -> alterarStatus(false));
        cardLista.add(btnCancelar);

        TemaUI.registrarAtalhoEsc(this, () -> {
            txtBusca.setText("");
            cbFiltroStatus.setSelectedIndex(0);
            filtrarTabela();
        });

        recarregarDados();
    }

    private void atualizarValorCalculado() {
        Pet pet = (Pet) cbPet.getSelectedItem();
        Servico servico = (Servico) cbServico.getSelectedItem();
        if (pet == null || servico == null) {
            lblValorCalculado.setText("  R$ 0,00");
            return;
        }
        String porte = pet.getPorte();
        double valorFinal = servico.calcularValorPorPorte(porte);
        String acrescimo = "+0%";
        if (porte.equalsIgnoreCase("Medio")) {
            acrescimo = "+20%";
        } else if (porte.equalsIgnoreCase("Grande")) {
            acrescimo = "+40%";
        }
        lblValorCalculado.setText(String.format("  R$ %.2f  (Porte %s: %s)", valorFinal, porte, acrescimo));
    }

    private void confirmarAgendamento() {
        Pet pet = (Pet) cbPet.getSelectedItem();
        Servico servico = (Servico) cbServico.getSelectedItem();
        String dataHora = txtDataHora.getText().trim();

        if (pet == null || servico == null || dataHora.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione o pet, o serviço e informe a data/hora.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Agendamento novo = new Agendamento(0, dataHora, pet, servico);
            agendamentoDAO.inserir(novo);
            filtrarTabela();
            JOptionPane.showMessageDialog(this,
                    String.format("Agendamento #%d salvo no MySQL!\nPet: %s (Porte %s)\nValor Final: R$ %.2f",
                            novo.getId(), pet.getNome(), pet.getPorte(), novo.getValorFinal()),
                    "Agendamento Realizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar agendamento: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alterarStatus(boolean concluir) {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um agendamento na tabela primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idAg = (int) modelo.getValueAt(row, 0);
        String novoStatus = concluir ? "Concluído" : "Cancelado";

        if (!concluir) {
            int resp = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente cancelar o agendamento #" + idAg + "?",
                    "Confirmar Cancelamento", JOptionPane.YES_NO_OPTION);
            if (resp != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            agendamentoDAO.atualizarStatus(idAg, novoStatus);
            filtrarTabela();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar status: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void recarregarDados() {
        cbPet.removeAllItems();
        cbServico.removeAllItems();
        try {
            for (Pet p : petDAO.listar("")) {
                cbPet.addItem(p);
            }
            for (Servico s : servicoDAO.listar()) {
                cbServico.addItem(s);
            }
            atualizarValorCalculado();
            filtrarTabela();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados da agenda: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarTabela() {
        modelo.setRowCount(0);
        String termo = txtBusca != null ? txtBusca.getText().trim() : "";
        String statusFiltro = cbFiltroStatus != null ? cbFiltroStatus.getSelectedItem().toString() : "Todos";

        try {
            List<Agendamento> lista = agendamentoDAO.listar(termo, statusFiltro);
            for (Agendamento ag : lista) {
                String statusNormalizado = normalizarStatus(ag.getStatus());
                String badge;
                if (statusNormalizado.equals("Concluído")) {
                    badge = "✓ Concluído";
                } else if (statusNormalizado.equals("Cancelado")) {
                    badge = "✕ Cancelado";
                } else {
                    badge = "● Agendado";
                }

                modelo.addRow(new Object[]{
                    ag.getId(),
                    ag.getDataHora(),
                    ag.getPet().getCliente().getNome(),
                    ag.getPet().getNome() + " (" + ag.getPet().getPorte() + ")",
                    ag.getServico().getNome(),
                    String.format("R$ %.2f", ag.getValorFinal()),
                    badge
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao filtrar agenda: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String normalizarStatus(String st) {
        if (st.equalsIgnoreCase("Concluido") || st.equalsIgnoreCase("Concluído")) {
            return "Concluído";
        }
        return st;
    }
}