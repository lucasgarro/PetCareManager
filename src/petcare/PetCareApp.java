package petcare;

import javax.swing.SwingUtilities;
import petcare.view.TelaLogin;

/**
 * Classe principal da Etapa 3 do Projeto Integrador - PetCare Manager (Interface Gráfica Swing).
 */
public class PetCareApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaLogin().setVisible(true);
        });
    }
}
