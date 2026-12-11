package petcare.view;

import java.awt.Color;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import petcare.data.SessaoUsuario;
import petcare.data.UsuarioDAO;
import petcare.model.Usuario;

/**
 * Tela 1: Login autenticado diretamente na tabela usuarios do MySQL.
 */
public class TelaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public TelaLogin() {
        setTitle("PetCare Manager — Login");
        setSize(1024, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel fundo = new JPanel(null);
        fundo.setBackground(TemaUI.FUNDO);
        setContentPane(fundo);

        JPanel faixaTopo = new JPanel();
        faixaTopo.setBackground(TemaUI.PRIMARIA);
        faixaTopo.setBounds(0, 0, 1024, 6);
        fundo.add(faixaTopo);

        JPanel cartao = new JPanel(null);
        cartao.setBackground(TemaUI.SUPERFICIE);
        cartao.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA, 1));
        cartao.setBounds(302, 100, 420, 430);
        fundo.add(cartao);

        JLabel badgeLogo = new JLabel("PC", SwingConstants.CENTER);
        badgeLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        badgeLogo.setForeground(Color.WHITE);
        badgeLogo.setBackground(TemaUI.PRIMARIA);
        badgeLogo.setOpaque(true);
        badgeLogo.setBounds(182, 26, 56, 56);
        cartao.add(badgeLogo);

        JLabel lblTitulo = new JLabel("PetCare Manager", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(TemaUI.TEXTO_PRINCIPAL);
        lblTitulo.setBounds(20, 92, 380, 30);
        cartao.add(lblTitulo);

        JLabel lblSub = new JLabel("Sistema de Gestão de Pet Shop e Banho/Tosa", SwingConstants.CENTER);
        lblSub.setFont(TemaUI.FONTE_SUBTITULO);
        lblSub.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblSub.setBounds(20, 122, 380, 20);
        cartao.add(lblSub);

        JLabel lblUsuario = TemaUI.criarLabel("Usuário *");
        lblUsuario.setBounds(40, 160, 340, 20);
        cartao.add(lblUsuario);

        txtUsuario = new JTextField("admin");
        TemaUI.estilizarCampo(txtUsuario, "Use 'admin' (Administrador) ou 'atendente' (Atendente)");
        txtUsuario.setBounds(40, 182, 340, 36);
        cartao.add(txtUsuario);

        JLabel lblSenha = TemaUI.criarLabel("Senha *");
        lblSenha.setBounds(40, 228, 340, 20);
        cartao.add(lblSenha);

        txtSenha = new JPasswordField("123");
        TemaUI.estilizarCampo(txtSenha, "Senha cadastrada no banco MySQL");
        txtSenha.setBounds(40, 250, 340, 36);
        cartao.add(txtSenha);

        JButton btnEntrar = TemaUI.criarBotao("Entrar no Sistema (Enter)", TemaUI.PRIMARIA, 0,
                "Acessar o sistema (tecla Enter)");
        btnEntrar.setBounds(40, 304, 340, 42);
        btnEntrar.addActionListener(e -> autenticar());
        cartao.add(btnEntrar);

        JLabel lblDica1 = new JLabel("Admin: admin / 123  |  Atendente: atendente / 123", SwingConstants.CENTER);
        lblDica1.setFont(TemaUI.FONTE_PEQUENA);
        lblDica1.setForeground(TemaUI.PRIMARIA);
        lblDica1.setBounds(20, 362, 380, 18);
        cartao.add(lblDica1);

        JLabel lblPerfis = new JLabel("Perfis de acesso: Administrador e Atendente (MySQL)", SwingConstants.CENTER);
        lblPerfis.setFont(TemaUI.FONTE_PEQUENA);
        lblPerfis.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblPerfis.setBounds(20, 386, 380, 18);
        cartao.add(lblPerfis);

        JLabel lblRodape = new JLabel("Navegação por teclado ativa (Tab / Enter) • PetCare Manager Desktop", SwingConstants.CENTER);
        lblRodape.setFont(TemaUI.FONTE_PEQUENA);
        lblRodape.setForeground(TemaUI.TEXTO_SECUNDARIO);
        lblRodape.setBounds(200, 560, 624, 20);
        fundo.add(lblRodape);

        getRootPane().setDefaultButton(btnEntrar);
    }

    private void autenticar() {
        String user = txtUsuario.getText().trim();
        String senha = new String(txtSenha.getPassword()).trim();

        if (user.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha usuário e senha.", "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(user, senha);
            if (usuario == null) {
                JOptionPane.showMessageDialog(this,
                        "Usuário ou senha inválidos.\nUse: admin / 123 ou atendente / 123",
                        "Falha no Login", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SessaoUsuario.setUsuarioLogado(usuario);
            new TelaPrincipal().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao conectar ao banco MySQL:\n" + ex.getMessage()
                    + "\n\nVerifique se o serviço MySQL está ativo e se a senha em ConexaoBD.java está correta.",
                    "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }
}