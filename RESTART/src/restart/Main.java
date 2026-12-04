package restart;

import javax.swing.SwingUtilities;

import restart.ui.MainFrame;

public class Main {

    public static void main(String[] args) {
        // Swing debe crear la ventana en su propio hilo; invokeLater se encarga de eso
        SwingUtilities.invokeLater(() -> {
            MainFrame ventana = new MainFrame();
            ventana.setVisible(true);
        });
    }
}
