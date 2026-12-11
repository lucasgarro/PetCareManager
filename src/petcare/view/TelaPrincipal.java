package petcare.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import petcare.data.SessaoUsuario;

/**
 * Janela principal do PetCare Manager com menu lateral fixo e navegação entre módulos integrados ao MySQL.
 */
public class TelaPrincipal extends JFrame {

    private CardLayout cardLayout;
    private JPanel areaConteudo;
    private JButton btnAgenda, btnClientes, btnPets, btnServicos;

    private PainelAgenda painelAgenda;
    private PainelClientes painelClientes;
    private PainelPets painelPets;
    private PainelServicos painelServicos;

    public TelaPrincipal() {
        setTitle("PetCare Manager — Sistema de Gestão de Pet Shop");
        setSize(1024, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(null);
        sidebar.setPreferredSize(new Dimension(200, 640));
        sidebar.setBackground(TemaUI.PRIMARIA);
        add(sidebar, BorderLayout.WEST);

        JLabel badgeLogo = new JLabel("PC", SwingConstants.CENTER);
        badgeLogo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        badgeLogo.setForeground(Color.WHITE);
        badgeLogo.setBackground(TemaUI.PRIMARIA_ESCURA);
        badgeLogo.setOpaque(true);
        badgeLogo.setBorder(BorderFactory.createLineBorder(new Color(0x14, 0xB8, 0xA6)));
        badgeLogo.setBounds(16, 18, 36, 36);
        sidebar.add(badgeLogo);

        JLabel lblBrand = new JLabel("PetCare");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setBounds(62, 16, 120, 22);
        sidebar.add(lblBrand);

        JLabel lblVersao = new JLabel("Manager v1.0");
        lblVersao.setFont(TemaUI.FONTE_PEQUENA);
        lblVersao.setForeground(new Color(0xCC, 0xFB, 0xF1));
        lblVersao.setBounds(62, 36, 120, 16);
        sidebar.add(lblVersao);

        JPanel divisor = new JPanel();
        divisor.setBackground(new Color(0x14, 0xB8, 0xA6));
        divisor.setBounds(16, 68, 168, 1);
        sidebar.add(divisor);

        btnAgenda = criarBotaoMenu("Agenda", 88);
        btnClientes = criarBotaoMenu("Clientes", 136);
        btnPets = criarBotaoMenu("Pets", 184);
        btnServicos = criarBotaoMenu("Serviços", 232);

        sidebar.add(btnAgenda);
        sidebar.add(btnClientes);
        sidebar.add(btnPets);
        sidebar.add(btnServicos);

        JPanel boxUser = new JPanel(null);
        boxUser.setBackground(TemaUI.PRIMARIA_ESCURA);
        boxUser.setBounds(14, 492, 172, 50);
        sidebar.add(boxUser);

        JLabel lblUser = new JLabel("Usuário: " + SessaoUsuario.getNomeUsuario());
        lblUser.setFont(TemaUI.FONTE_LABEL);
        lblUser.setForeground(Color.WHITE);
        lblUser.setBounds(10, 6, 152, 18);
        boxUser.add(lblUser);

        JLabel lblPerfil = new JLabel("Perfil: " + SessaoUsuario.getPerfil());
        lblPerfil.setFont(TemaUI.FONTE_PEQUENA);
        lblPerfil.setForeground(new Color(0xCC, 0xFB, 0xF1));
        lblPerfil.setBounds(10, 26, 152, 16);
        boxUser.add(lblPerfil);

        JButton btnSair = new JButton("Sair do Sistema");
        btnSair.setFont(TemaUI.FONTE_BOTAO);
        btnSair.setForeground(Color.WHITE);
        btnSair.setBackground(TemaUI.PRIMARIA);
        btnSair.setOpaque(true);
        btnSair.setBorder(BorderFactory.createLineBorder(new Color(0x14, 0xB8, 0xA6)));
        btnSair.setFocusPainted(false);
        btnSair.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSair.setBounds(14, 554, 172, 36);
        btnSair.addActionListener(e -> {
            SessaoUsuario.encerrar();
            new TelaLogin().setVisible(true);
            dispose();
        });
        sidebar.add(btnSair);

        cardLayout = new CardLayout();
        areaConteudo = new JPanel(cardLayout);
        add(areaConteudo, BorderLayout.CENTER);

        painelAgenda = new PainelAgenda();
        painelClientes = new PainelClientes();
        painelPets = new PainelPets();
        painelServicos = new PainelServicos();

        areaConteudo.add(painelAgenda, "Agenda");
        areaConteudo.add(painelClientes, "Clientes");
        areaConteudo.add(painelPets, "Pets");
        areaConteudo.add(painelServicos, "Servicos");

        btnAgenda.addActionListener(e -> abrirTela("Agenda"));
        btnClientes.addActionListener(e -> abrirTela("Clientes"));
        btnPets.addActionListener(e -> abrirTela("Pets"));
        btnServicos.addActionListener(e -> abrirTela("Servicos"));

        abrirTela("Agenda");
    }

    private JButton criarBotaoMenu(String texto, int y) {
        JButton btn = new JButton("   " + texto);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(TemaUI.PRIMARIA);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBounds(14, y, 172, 40);
        return btn;
    }

    private void abrirTela(String nome) {
        btnAgenda.setBackground(nome.equals("Agenda") ? TemaUI.PRIMARIA_ESCURA : TemaUI.PRIMARIA);
        btnClientes.setBackground(nome.equals("Clientes") ? TemaUI.PRIMARIA_ESCURA : TemaUI.PRIMARIA);
        btnPets.setBackground(nome.equals("Pets") ? TemaUI.PRIMARIA_ESCURA : TemaUI.PRIMARIA);
        btnServicos.setBackground(nome.equals("Servicos") ? TemaUI.PRIMARIA_ESCURA : TemaUI.PRIMARIA);

        if (nome.equals("Agenda")) {
            painelAgenda.recarregarDados();
        } else if (nome.equals("Clientes")) {
            painelClientes.atualizarTabela("");
        } else if (nome.equals("Pets")) {
            painelPets.recarregarDados();
        } else if (nome.equals("Servicos")) {
            painelServicos.atualizarTabela();
        }

        cardLayout.show(areaConteudo, nome);
    }
}