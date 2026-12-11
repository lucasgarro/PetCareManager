package petcare.view;

import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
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
import petcare.data.ServicoDAO;
import petcare.data.SessaoUsuario;
import petcare.model.Servico;

/**
 * Tela 4: Gestão de Serviços (RF03) integrada ao MySQL com restrição de edição para perfil Atendente.
 */
public class PainelServicos extends JPanel {

    private JTextField txtNome, txtValorBase, txtDescricao;
    private JTable tabela;
    private DefaultTableModel modelo;
    private int idSelecionado = -1;

    private final ServicoDAO servicoDAO = new ServicoDAO();
    private List<Servico> listaAtual = new ArrayList<>();

    public PainelServicos() {
        setLayout(null);
        setBackground(TemaUI.FUNDO);

        JLabel lblTitulo = new JLabel("Gestão de Serviços (RF03)");
        lblTitulo.setFont(TemaUI.FONTE_TITULO);
        lblTitulo.setForeground(TemaUI.TEXTO_PRINCIPAL);
        lblTitulo.setBounds(24, 16, 450, 28);
        add(lblTitulo);

        JLabel lblSub = new JLabel("Configure os serviços oferecidos e seus valores base (alteração restrita ao Administrador)");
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
        cardForm.setBounds(24, 76, 776, 224);
        add(cardForm);

        JLabel l1 = TemaUI.criarLabel("Nome do Serviço *");
        l1.setBounds(18, 12, 300, 18);
        cardForm.add(l1);
        txtNome = new JTextField();
        TemaUI.estilizarCampo(txtNome, "Ex.: Combo Banho + Tosa");
        txtNome.setBounds(18, 32, 490, 34);
        cardForm.add(txtNome);

        JLabel l2 = TemaUI.criarLabel("Valor Base (R$) *");
        l2.setBounds(524, 12, 200, 18);
        cardForm.add(l2);
        txtValorBase = new JTextField();
        TemaUI.estilizarCampo(txtValorBase, "Valor para porte pequeno (ex.: 80.00)");
        txtValorBase.setBounds(524, 32, 234, 34);
        cardForm.add(txtValorBase);

        JLabel l3 = TemaUI.criarLabel("Descrição do Serviço");
        l3.setBounds(18, 74, 300, 18);
        cardForm.add(l3);
        txtDescricao = new JTextField();
        TemaUI.estilizarCampo(txtDescricao, "Detalhes do procedimento realizado");
        txtDescricao.setBounds(18, 94, 740, 34);
        cardForm.add(txtDescricao);

        JLabel lblBanner = new JLabel("  ℹ RN03 — Acréscimo automático por porte no agendamento: Pequeno (0%)  |  Médio (+20%)  |  Grande (+40%)");
        lblBanner.setFont(TemaUI.FONTE_PEQUENA);
        lblBanner.setForeground(TemaUI.PRIMARIA_ESCURA);
        lblBanner.setOpaque(true);
        lblBanner.setBackground(TemaUI.DESTAQUE_FUNDO);
        lblBanner.setBorder(BorderFactory.createLineBorder(TemaUI.PRIMARIA));
        lblBanner.setBounds(18, 138, 740, 26);
        cardForm.add(lblBanner);

        boolean admin = SessaoUsuario.isAdmin();

        JButton btnSalvar = TemaUI.criarBotao("Salvar (Alt+S)", TemaUI.SUCESSO, KeyEvent.VK_S, "Cadastrar novo serviço");
        btnSalvar.setBounds(18, 174, 134, 36);
        btnSalvar.setEnabled(admin);
        btnSalvar.addActionListener(e -> salvarServico());
        cardForm.add(btnSalvar);

        JButton btnEditar = TemaUI.criarBotao("Editar", TemaUI.ALERTA, 0, "Atualizar serviço selecionado");
        btnEditar.setBounds(164, 174, 106, 36);
        btnEditar.setEnabled(admin);
        btnEditar.addActionListener(e -> editarServico());
        cardForm.add(btnEditar);

        JButton btnLimpar = TemaUI.criarBotao("Limpar (Esc)", TemaUI.NEUTRO, 0, "Limpar formulário");
        btnLimpar.setBounds(282, 174, 120, 36);
        btnLimpar.addActionListener(e -> limparCampos());
        cardForm.add(btnLimpar);

        JButton btnExcluir = TemaUI.criarBotao("Excluir (Alt+E)", TemaUI.ERRO, KeyEvent.VK_E, "Remover serviço selecionado");
        btnExcluir.setBounds(624, 174, 134, 36);
        btnExcluir.setEnabled(admin);
        btnExcluir.addActionListener(e -> excluirServico());
        cardForm.add(btnExcluir);

        if (!admin) {
            btnSalvar.setToolTipText("Acesso restrito ao perfil Administrador");
            btnEditar.setToolTipText("Acesso restrito ao perfil Administrador");
            btnExcluir.setToolTipText("Acesso restrito ao perfil Administrador");
        }

        JPanel cardLista = new JPanel(null);
        cardLista.setBackground(TemaUI.SUPERFICIE);
        cardLista.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        cardLista.setBounds(24, 314, 776, 284);
        add(cardLista);

        JLabel lblCat = new JLabel("Catálogo de Serviços Cadastrados");
        lblCat.setFont(TemaUI.FONTE_LABEL);
        lblCat.setForeground(TemaUI.TEXTO_PRINCIPAL);
        lblCat.setBounds(18, 14, 350, 20);
        cardLista.add(lblCat);

        modelo = new DefaultTableModel(new Object[]{"ID", "Serviço", "Descrição", "Valor Base"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        TemaUI.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(190);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(395);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(110);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                int row = tabela.getSelectedRow();
                idSelecionado = (int) modelo.getValueAt(row, 0);
                for (Servico s : listaAtual) {
                    if (s.getId() == idSelecionado) {
                        txtNome.setText(s.getNome());
                        txtValorBase.setText(String.format("%.2f", s.getValorBase()));
                        txtDescricao.setText(s.getDescricao());
                        break;
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA));
        scroll.setBounds(18, 42, 740, 208);
        cardLista.add(scroll);

        JLabel lblRodape = new JLabel("Perfil Atendente visualiza esta tabela em modo somente leitura (botões de edição desabilitados).");
        lblRodape.setFont(TemaUI.FONTE_PEQUENA);
        lblRodape.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblRodape.setBounds(18, 258, 740, 18);
        cardLista.add(lblRodape);

        TemaUI.registrarAtalhoEsc(this, this::limparCampos);
        atualizarTabela();
    }

    private double lerValorValido() {
        try {
            double v = Double.parseDouble(txtValorBase.getText().trim().replace(",", "."));
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void salvarServico() {
        String nome = txtNome.getText().trim();
        double valor = lerValorValido();
        if (nome.isEmpty() || valor <= 0) {
            JOptionPane.showMessageDialog(this, "Informe o nome do serviço e um valor base maior que zero.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            servicoDAO.inserir(new Servico(0, nome, txtDescricao.getText().trim(), valor));
            limparCampos();
            atualizarTabela();
            JOptionPane.showMessageDialog(this, "Serviço cadastrado com sucesso no MySQL!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar serviço: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarServico() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nome = txtNome.getText().trim();
        double valor = lerValorValido();
        if (nome.isEmpty() || valor <= 0) {
            JOptionPane.showMessageDialog(this, "Informe nome e valor base válidos.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            servicoDAO.atualizar(new Servico(idSelecionado, nome, txtDescricao.getText().trim(), valor));
            limparCampos();
            atualizarTabela();
            JOptionPane.showMessageDialog(this, "Serviço atualizado com sucesso no MySQL!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar serviço: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirServico() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (servicoDAO.possuiAgendamentos(idSelecionado)) {
                JOptionPane.showMessageDialog(this, "Não é possível excluir um serviço vinculado a agendamentos.",
                        "Integridade Referencial", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int resp = JOptionPane.showConfirmDialog(this, "Deseja excluir este serviço?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (resp == JOptionPane.YES_OPTION) {
                servicoDAO.excluir(idSelecionado);
                limparCampos();
                atualizarTabela();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir serviço: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        idSelecionado = -1;
        txtNome.setText("");
        txtValorBase.setText("");
        txtDescricao.setText("");
        tabela.clearSelection();
    }

    public void atualizarTabela() {
        modelo.setRowCount(0);
        try {
            listaAtual = servicoDAO.listar();
            for (Servico s : listaAtual) {
                modelo.addRow(new Object[]{
                    s.getId(),
                    s.getNome(),
                    s.getDescricao(),
                    String.format("R$ %.2f", s.getValorBase())
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar serviços: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }
}