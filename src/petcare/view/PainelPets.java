package petcare.view;

import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import petcare.data.ClienteDAO;
import petcare.data.PetDAO;
import petcare.model.Cliente;
import petcare.model.Pet;

/**
 * Tela 3: Gestão de Pets (RF02) integrada ao MySQL com vínculo de Tutor (RN01) e porte automático (RN02).
 */
public class PainelPets extends JPanel {

    private JComboBox<Cliente> cbTutor;
    private JComboBox<String> cbEspecie;
    private JTextField txtNome, txtRaca, txtPeso, txtPorte, txtBusca;
    private JTable tabela;
    private DefaultTableModel modelo;
    private int idSelecionado = -1;

    private final PetDAO petDAO = new PetDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private List<Pet> listaAtual = new ArrayList<>();

    public PainelPets() {
        setLayout(null);
        setBackground(TemaUI.FUNDO);

        JLabel lblTitulo = new JLabel("Gestão de Pets (RF02)");
        lblTitulo.setFont(TemaUI.FONTE_TITULO);
        lblTitulo.setForeground(TemaUI.TEXTO_PRINCIPAL);
        lblTitulo.setBounds(24, 16, 450, 28);
        add(lblTitulo);

        JLabel lblSub = new JLabel("Cadastre pets vinculados a um tutor (RN01) com cálculo automático de porte (RN02)");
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
        cardForm.setBounds(24, 76, 776, 204);
        add(cardForm);

        JLabel l1 = TemaUI.criarLabel("Tutor (Cliente — RN01) *");
        l1.setBounds(18, 12, 300, 18);
        cardForm.add(l1);
        cbTutor = new JComboBox<>();
        cbTutor.setFont(TemaUI.FONTE_TEXTO);
        cbTutor.setBackground(TemaUI.SUPERFICIE);
        cbTutor.setBounds(18, 32, 340, 34);
        cardForm.add(cbTutor);

        JLabel l2 = TemaUI.criarLabel("Nome do Pet *");
        l2.setBounds(374, 12, 200, 18);
        cardForm.add(l2);
        txtNome = new JTextField();
        TemaUI.estilizarCampo(txtNome, "Nome do animal de estimação");
        txtNome.setBounds(374, 32, 210, 34);
        cardForm.add(txtNome);

        JLabel l3 = TemaUI.criarLabel("Espécie *");
        l3.setBounds(600, 12, 150, 18);
        cardForm.add(l3);
        cbEspecie = new JComboBox<>(new String[]{"Cachorro", "Gato", "Outro"});
        cbEspecie.setFont(TemaUI.FONTE_TEXTO);
        cbEspecie.setBackground(TemaUI.SUPERFICIE);
        cbEspecie.setBounds(600, 32, 158, 34);
        cardForm.add(cbEspecie);

        JLabel l4 = TemaUI.criarLabel("Raça");
        l4.setBounds(18, 76, 200, 18);
        cardForm.add(l4);
        txtRaca = new JTextField();
        TemaUI.estilizarCampo(txtRaca, "Raça do pet (ex.: Pinscher, SRD)");
        txtRaca.setBounds(18, 96, 260, 34);
        cardForm.add(txtRaca);

        JLabel l5 = TemaUI.criarLabel("Peso (kg) *");
        l5.setBounds(294, 76, 150, 18);
        cardForm.add(l5);
        txtPeso = new JTextField();
        TemaUI.estilizarCampo(txtPeso, "Peso em kg maior que zero (ex.: 8.5)");
        txtPeso.setBounds(294, 96, 170, 34);
        cardForm.add(txtPeso);

        JLabel l6 = TemaUI.criarLabel("Porte Automático (RN02)");
        l6.setBounds(480, 76, 250, 18);
        cardForm.add(l6);
        txtPorte = new JTextField("Informe o peso (kg)");
        TemaUI.estilizarCampo(txtPorte, "Calculado automaticamente pelo peso");
        txtPorte.setEditable(false);
        txtPorte.setBackground(TemaUI.CAMPO_BLOQUEADO);
        txtPorte.setBounds(480, 96, 278, 34);
        cardForm.add(txtPorte);

        txtPeso.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { atualizarPorteTempoReal(); }
            @Override
            public void removeUpdate(DocumentEvent e) { atualizarPorteTempoReal(); }
            @Override
            public void changedUpdate(DocumentEvent e) { atualizarPorteTempoReal(); }
        });

        JButton btnSalvar = TemaUI.criarBotao("Salvar (Alt+S)", TemaUI.SUCESSO, KeyEvent.VK_S, "Cadastrar novo pet");
        btnSalvar.setBounds(18, 150, 134, 36);
        btnSalvar.addActionListener(e -> salvarPet());
        cardForm.add(btnSalvar);

        JButton btnEditar = TemaUI.criarBotao("Editar", TemaUI.ALERTA, 0, "Atualizar pet selecionado");
        btnEditar.setBounds(164, 150, 106, 36);
        btnEditar.addActionListener(e -> editarPet());
        cardForm.add(btnEditar);

        JButton btnLimpar = TemaUI.criarBotao("Limpar (Esc)", TemaUI.NEUTRO, 0, "Limpar campos");
        btnLimpar.setBounds(282, 150, 120, 36);
        btnLimpar.addActionListener(e -> limparCampos());
        cardForm.add(btnLimpar);

        JButton btnExcluir = TemaUI.criarBotao("Excluir (Alt+E)", TemaUI.ERRO, KeyEvent.VK_E, "Remover pet selecionado");
        btnExcluir.setBounds(624, 150, 134, 36);
        btnExcluir.addActionListener(e -> excluirPet());
        cardForm.add(btnExcluir);

        JPanel cardLista = new JPanel(null);
        cardLista.setBackground(TemaUI.SUPERFICIE);
        cardLista.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        cardLista.setBounds(24, 294, 776, 304);
        add(cardLista);

        txtBusca = new JTextField();
        TemaUI.estilizarCampo(txtBusca, "Pesquisar por nome do pet, raça ou tutor");
        txtBusca.setBounds(18, 16, 580, 36);
        cardLista.add(txtBusca);

        JButton btnPesquisar = TemaUI.criarBotao("Pesquisar (Alt+P)", TemaUI.PRIMARIA, KeyEvent.VK_P, "Filtrar pets");
        btnPesquisar.setBounds(610, 16, 148, 36);
        btnPesquisar.addActionListener(e -> atualizarTabela(txtBusca.getText().trim()));
        cardLista.add(btnPesquisar);

        modelo = new DefaultTableModel(new Object[]{"ID", "Pet", "Espécie", "Raça", "Peso (kg)", "Porte", "Tutor"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        TemaUI.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(105);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(95);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(200);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                int row = tabela.getSelectedRow();
                idSelecionado = (int) modelo.getValueAt(row, 0);
                for (Pet p : listaAtual) {
                    if (p.getId() == idSelecionado) {
                        cbTutor.setSelectedItem(p.getCliente());
                        txtNome.setText(p.getNome());
                        cbEspecie.setSelectedItem(p.getEspecie());
                        txtRaca.setText(p.getRaca());
                        txtPeso.setText(String.valueOf(p.getPeso()));
                        break;
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        scroll.setBounds(18, 66, 740, 202);
        cardLista.add(scroll);

        JLabel lblRodape = new JLabel("RN02: Até 10 kg = Pequeno | 10,1 a 25 kg = Médio | Acima de 25 kg = Grande");
        lblRodape.setFont(TemaUI.FONTE_PEQUENA);
        lblRodape.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblRodape.setBounds(18, 276, 740, 18);
        cardLista.add(lblRodape);

        TemaUI.registrarAtalhoEsc(this, this::limparCampos);
        recarregarDados();
    }

    private void atualizarPorteTempoReal() {
        try {
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            if (peso <= 0) {
                txtPorte.setText("Peso deve ser maior que zero");
            } else if (peso <= 10.0) {
                txtPorte.setText("Pequeno (até 10 kg)");
            } else if (peso <= 25.0) {
                txtPorte.setText("Médio (10,1 a 25 kg)");
            } else {
                txtPorte.setText("Grande (acima de 25 kg)");
            }
        } catch (NumberFormatException ex) {
            txtPorte.setText("Informe o peso (kg)");
        }
    }

    private double lerPesoValido() {
        try {
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            return peso > 0 ? peso : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void salvarPet() {
        Cliente tutor = (Cliente) cbTutor.getSelectedItem();
        String nome = txtNome.getText().trim();
        double peso = lerPesoValido();

        if (tutor == null) {
            JOptionPane.showMessageDialog(this, "RN01: Selecione um Tutor cadastrado!", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nome.isEmpty() || peso <= 0) {
            JOptionPane.showMessageDialog(this, "RN05: Informe o nome do pet e um peso válido maior que zero!", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Pet novo = new Pet(0, nome, cbEspecie.getSelectedItem().toString(), txtRaca.getText().trim(), peso, tutor);
            petDAO.inserir(novo);
            limparCampos();
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Pet '" + novo.getNome() + "' cadastrado (Porte " + novo.getPorte() + ")!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar pet: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarPet() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pet na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cliente tutor = (Cliente) cbTutor.getSelectedItem();
        String nome = txtNome.getText().trim();
        double peso = lerPesoValido();
        if (tutor == null || nome.isEmpty() || peso <= 0) {
            JOptionPane.showMessageDialog(this, "RN05: Preencha tutor, nome e peso válido!", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Pet editado = new Pet(idSelecionado, nome, cbEspecie.getSelectedItem().toString(), txtRaca.getText().trim(), peso, tutor);
            petDAO.atualizar(editado);
            limparCampos();
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Cadastro do pet atualizado no MySQL!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar pet: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirPet() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pet na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (petDAO.possuiAgendamentos(idSelecionado)) {
                JOptionPane.showMessageDialog(this, "Não é possível excluir um pet que possui agendamentos registrados.",
                        "Integridade Referencial", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int resp = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir este pet?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                petDAO.excluir(idSelecionado);
                limparCampos();
                atualizarTabela("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir pet: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        idSelecionado = -1;
        txtNome.setText("");
        txtRaca.setText("");
        txtPeso.setText("");
        txtPorte.setText("Informe o peso (kg)");
        tabela.clearSelection();
    }

    public void recarregarDados() {
        cbTutor.removeAllItems();
        try {
            for (Cliente c : clienteDAO.listar("")) {
                cbTutor.addItem(c);
            }
            atualizarTabela(txtBusca != null ? txtBusca.getText().trim() : "");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar tutores: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela(String filtro) {
        modelo.setRowCount(0);
        try {
            listaAtual = petDAO.listar(filtro);
            for (Pet p : listaAtual) {
                modelo.addRow(new Object[]{
                    p.getId(),
                    p.getNome(),
                    p.getEspecie(),
                    p.getRaca(),
                    String.format("%.1f kg", p.getPeso()),
                    p.getPorte(),
                    p.getCliente().getNome()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar pets: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }
}
