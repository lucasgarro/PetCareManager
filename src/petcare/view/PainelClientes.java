package petcare.view;

import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import petcare.data.ClienteDAO;
import petcare.model.Cliente;

/**
 * Tela 2: Gestão de Clientes (RF01) integrada ao MySQL via ClienteDAO.
 */
public class PainelClientes extends JPanel {

    private JTextField txtNome, txtCpf, txtTelefone, txtEmail, txtBusca;
    private JTable tabela;
    private DefaultTableModel modelo;
    private JLabel lblRodape;
    private int idSelecionado = -1;
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public PainelClientes() {
        setLayout(null);
        setBackground(TemaUI.FUNDO);

        JLabel lblTitulo = new JLabel("Gestão de Clientes (RF01)");
        lblTitulo.setFont(TemaUI.FONTE_TITULO);
        lblTitulo.setForeground(TemaUI.TEXTO_PRINCIPAL);
        lblTitulo.setBounds(24, 16, 450, 28);
        add(lblTitulo);

        JLabel lblSub = new JLabel("Cadastre, consulte, edite e gerencie os tutores dos pets");
        lblSub.setFont(TemaUI.FONTE_SUBTITULO);
        lblSub.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblSub.setBounds(24, 44, 500, 20);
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

        JLabel l1 = TemaUI.criarLabel("Nome Completo *");
        l1.setBounds(18, 12, 300, 18);
        cardForm.add(l1);
        txtNome = new JTextField();
        TemaUI.estilizarCampo(txtNome, "Nome completo do tutor (obrigatório)");
        txtNome.setBounds(18, 32, 460, 34);
        cardForm.add(txtNome);

        JLabel l2 = TemaUI.criarLabel("CPF *");
        l2.setBounds(494, 12, 200, 18);
        cardForm.add(l2);
        txtCpf = new JTextField();
        TemaUI.estilizarCampo(txtCpf, "CPF do tutor (obrigatório)");
        txtCpf.setBounds(494, 32, 264, 34);
        cardForm.add(txtCpf);

        JLabel l3 = TemaUI.criarLabel("Telefone / WhatsApp");
        l3.setBounds(18, 76, 250, 18);
        cardForm.add(l3);
        txtTelefone = new JTextField();
        TemaUI.estilizarCampo(txtTelefone, "Ex.: (34) 99999-0000");
        txtTelefone.setBounds(18, 96, 260, 34);
        cardForm.add(txtTelefone);

        JLabel l4 = TemaUI.criarLabel("E-mail");
        l4.setBounds(294, 76, 250, 18);
        cardForm.add(l4);
        txtEmail = new JTextField();
        TemaUI.estilizarCampo(txtEmail, "Ex.: cliente@email.com");
        txtEmail.setBounds(294, 96, 464, 34);
        cardForm.add(txtEmail);

        JButton btnSalvar = TemaUI.criarBotao("Salvar (Alt+S)", TemaUI.SUCESSO, KeyEvent.VK_S, "Cadastrar novo cliente");
        btnSalvar.setBounds(18, 150, 134, 36);
        btnSalvar.addActionListener(e -> salvarCliente());
        cardForm.add(btnSalvar);

        JButton btnEditar = TemaUI.criarBotao("Editar", TemaUI.ALERTA, 0, "Atualizar cliente selecionado");
        btnEditar.setBounds(164, 150, 106, 36);
        btnEditar.addActionListener(e -> editarCliente());
        cardForm.add(btnEditar);

        JButton btnLimpar = TemaUI.criarBotao("Limpar (Esc)", TemaUI.NEUTRO, 0, "Limpar campos do formulário");
        btnLimpar.setBounds(282, 150, 120, 36);
        btnLimpar.addActionListener(e -> limparCampos());
        cardForm.add(btnLimpar);

        JButton btnExcluir = TemaUI.criarBotao("Excluir (Alt+E)", TemaUI.ERRO, KeyEvent.VK_E, "Remover cliente selecionado");
        btnExcluir.setBounds(624, 150, 134, 36);
        btnExcluir.addActionListener(e -> excluirCliente());
        cardForm.add(btnExcluir);

        JPanel cardLista = new JPanel(null);
        cardLista.setBackground(TemaUI.SUPERFICIE);
        cardLista.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        cardLista.setBounds(24, 294, 776, 304);
        add(cardLista);

        txtBusca = new JTextField();
        TemaUI.estilizarCampo(txtBusca, "Digite o nome ou CPF para filtrar");
        txtBusca.setBounds(18, 16, 580, 36);
        cardLista.add(txtBusca);

        JButton btnPesquisar = TemaUI.criarBotao("Pesquisar (Alt+P)", TemaUI.PRIMARIA, KeyEvent.VK_P, "Filtrar clientes");
        btnPesquisar.setBounds(610, 16, 148, 36);
        btnPesquisar.addActionListener(e -> atualizarTabela(txtBusca.getText().trim()));
        cardLista.add(btnPesquisar);

        modelo = new DefaultTableModel(new Object[]{"ID", "Nome do Tutor", "CPF", "Telefone", "E-mail"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        TemaUI.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(135);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(135);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(215);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                int row = tabela.getSelectedRow();
                idSelecionado = (int) modelo.getValueAt(row, 0);
                txtNome.setText(valorSeguro(modelo.getValueAt(row, 1)));
                txtCpf.setText(valorSeguro(modelo.getValueAt(row, 2)));
                txtTelefone.setText(valorSeguro(modelo.getValueAt(row, 3)));
                txtEmail.setText(valorSeguro(modelo.getValueAt(row, 4)));
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        scroll.setBounds(18, 66, 740, 202);
        cardLista.add(scroll);

        lblRodape = new JLabel();
        lblRodape.setFont(TemaUI.FONTE_PEQUENA);
        lblRodape.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblRodape.setBounds(18, 276, 740, 18);
        cardLista.add(lblRodape);

        TemaUI.registrarAtalhoEsc(this, this::limparCampos);
        atualizarTabela("");
    }

    private String valorSeguro(Object obj) {
        return obj == null ? "" : obj.toString();
    }

    private void salvarCliente() {
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        if (nome.isEmpty() || cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "RN05: Nome e CPF são obrigatórios!", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Cliente novo = new Cliente(0, nome, cpf, txtTelefone.getText().trim(), txtEmail.getText().trim());
            clienteDAO.inserir(novo);
            limparCampos();
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso no MySQL!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Já existe um cliente cadastrado com este CPF!", "CPF Duplicado", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar cliente: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarCliente() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        if (nome.isEmpty() || cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "RN05: Nome e CPF são obrigatórios!", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Cliente editado = new Cliente(idSelecionado, nome, cpf, txtTelefone.getText().trim(), txtEmail.getText().trim());
            clienteDAO.atualizar(editado);
            limparCampos();
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Dados do cliente atualizados no MySQL!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Já existe outro cliente com este CPF!", "CPF Duplicado", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar cliente: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirCliente() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (clienteDAO.possuiPets(idSelecionado)) {
                JOptionPane.showMessageDialog(this,
                        "RN01: Não é possível excluir este cliente pois existem pets vinculados a ele.",
                        "Integridade Referencial", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int resp = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir este cliente?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                clienteDAO.excluir(idSelecionado);
                limparCampos();
                atualizarTabela("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir cliente: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        idSelecionado = -1;
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        tabela.clearSelection();
    }

    public void atualizarTabela(String filtro) {
        modelo.setRowCount(0);
        try {
            List<Cliente> clientes = clienteDAO.listar(filtro);
            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail()});
            }
            lblRodape.setText("RN05: Nome e CPF são obrigatórios • Total exibido: " + modelo.getRowCount() + " cliente(s)");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar clientes: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }
}