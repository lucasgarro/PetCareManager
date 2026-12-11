package petcare.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Padroniza a identidade visual (UI) e acessibilidade definidas na Etapa 2.
 */
public class TemaUI {

    public static final Color PRIMARIA = new Color(0x0F, 0x76, 0x6E);
    public static final Color PRIMARIA_ESCURA = new Color(0x11, 0x5E, 0x59);
    public static final Color FUNDO = new Color(0xF8, 0xFA, 0xFC);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color TEXTO_PRINCIPAL = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXTO_SECUNDARIO = new Color(0x47, 0x55, 0x69);
    public static final Color BORDA = new Color(0xCB, 0xD5, 0xE1);
    public static final Color CAMPO_BLOQUEADO = new Color(0xF1, 0xF5, 0xF9);

    public static final Color SUCESSO = new Color(0x15, 0x80, 0x3D);
    public static final Color ALERTA = new Color(0xB4, 0x53, 0x09);
    public static final Color ERRO = new Color(0xB9, 0x1C, 0x1C);
    public static final Color NEUTRO = new Color(0x64, 0x74, 0x8B);
    public static final Color DESTAQUE_FUNDO = new Color(0xF0, 0xFD, 0xFA);

    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONTE_TEXTO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_BOTAO = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 11);

    public static JButton criarBotao(String texto, Color corFundo, int mnemonic, String tooltip) {
        JButton btn = new JButton(texto);
        btn.setFont(FONTE_BOTAO);
        btn.setBackground(corFundo);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        if (mnemonic > 0) {
            btn.setMnemonic(mnemonic);
        }
        return btn;
    }

    public static JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONTE_LABEL);
        lbl.setForeground(TEXTO_PRINCIPAL);
        return lbl;
    }

    public static void estilizarCampo(JTextField campo, String tooltip) {
        campo.setFont(FONTE_TEXTO);
        campo.setForeground(TEXTO_PRINCIPAL);
        campo.setBackground(SUPERFICIE);
        campo.setToolTipText(tooltip);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(FONTE_TEXTO);
        tabela.setForeground(TEXTO_PRINCIPAL);
        tabela.setBackground(SUPERFICIE);
        tabela.setRowHeight(30);
        tabela.setGridColor(BORDA);
        tabela.setShowVerticalLines(false);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setSelectionBackground(new Color(0xCC, 0xFB, 0xF1));
        tabela.setSelectionForeground(TEXTO_PRINCIPAL);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabela.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARIA);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONTE_LABEL);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        };

        for (int i = 0; i < tabela.getColumnModel().getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
    }

    public static void registrarAtalhoEsc(JComponent componente, final Runnable acao) {
        componente.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "limparEsc");
        componente.getActionMap().put("limparEsc", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acao.run();
            }
        });
    }
}
