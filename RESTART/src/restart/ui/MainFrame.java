package restart.ui;

import java.awt.CardLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import restart.game.Game;
import restart.persistence.SaveManager;

// Ventana principal. Guarda las 3 pantallas y muestra una a la vez con CardLayout
@SuppressWarnings("serial")
public class MainFrame extends JFrame {

    private CardLayout cartas = new CardLayout();
    private JPanel contenedor = new JPanel(cartas);

    private MenuPanel menu;
    private GamePanel panelJuego;
    private FinalPanel panelFinal;
    private SaveManager guardado = new SaveManager();

    public MainFrame() {
        super("RE:START — El último semestre");

        menu = new MenuPanel(this);
        panelJuego = new GamePanel(this);
        panelFinal = new FinalPanel(this);

        contenedor.add(menu, "menu");
        contenedor.add(panelJuego, "juego");
        contenedor.add(panelFinal, "final");
        add(contenedor);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 780);
        setMinimumSize(new java.awt.Dimension(1000, 740));
        setLocationRelativeTo(null);
        mostrarMenu();
    }

    public void mostrarMenu() {
        menu.actualizar();
        cartas.show(contenedor, "menu");
    }

    public void nuevoJuego() {
        panelJuego.iniciar(new Game());
        cartas.show(contenedor, "juego");
    }

    // Semestre con materias al azar. La semilla es la que se guarda en la partida
    public void nuevoJuegoAleatorio() {
        long semilla = new java.util.Random().nextInt(1_000_000);
        panelJuego.iniciar(new Game(semilla));
        cartas.show(contenedor, "juego");
    }

    public void continuarPartida() {
        try {
            Game juego = guardado.cargar();
            panelJuego.iniciar(juego);
            cartas.show(contenedor, "juego");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar la partida:\n" + e.getMessage(),
                    "Error al cargar", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void mostrarFinal(Game juego) {
        panelFinal.mostrar(juego);
        cartas.show(contenedor, "final");
    }

    public void salir() {
        System.exit(0);
    }
}
