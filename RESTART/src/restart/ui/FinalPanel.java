package restart.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import restart.game.Ending;
import restart.game.Game;
import restart.model.Subject;
import restart.model.SubjectStatus;

// Pantalla de resultados al terminar el semestre
@SuppressWarnings("serial")
public class FinalPanel extends JPanel {

    private Game juego;

    public FinalPanel(MainFrame ventana) {
        setLayout(new BorderLayout());
        setBackground(Theme.FONDO);

        GameButton botonOtra = new GameButton("JUGAR DE NUEVO", "", Theme.ACENTO);
        botonOtra.setPreferredSize(new Dimension(230, 52));
        botonOtra.addActionListener(e -> ventana.nuevoJuego());

        GameButton botonMenu = new GameButton("MENÚ PRINCIPAL", "", Theme.PANEL_CLARO);
        botonMenu.setPreferredSize(new Dimension(230, 52));
        botonMenu.addActionListener(e -> ventana.mostrarMenu());

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
        botones.add(botonOtra);
        botones.add(botonMenu);
        add(botones, BorderLayout.SOUTH);
    }

    public void mostrar(Game juego) {
        this.juego = juego;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (juego == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Ending resultado = juego.obtenerFinal();
        boolean bueno = resultado == Ending.EXCELENTE || resultado == Ending.TODAS_APROBADAS;

        g2.setFont(Theme.fuente(Font.BOLD, 14));
        centrar(g2, "SEMESTRE TERMINADO", 70, Theme.TEXTO_SUAVE);

        g2.setFont(Theme.fuente(Font.BOLD, 46));
        centrar(g2, resultado.obtenerTitulo(), 130, bueno ? Theme.ACENTO : Theme.ROJO);

        g2.setFont(Theme.fuente(Font.PLAIN, 15));
        centrar(g2, resultado.obtenerDescripcion(), 170, Theme.TEXTO);

        // Tabla de materias
        int ancho = getWidth();
        int xTabla = ancho / 2 - 260;
        int y = 235;
        g2.setColor(Theme.PANEL);
        g2.fillRoundRect(xTabla - 20, y - 30, 560, 190, 20, 20);

        for (Subject materia : juego.obtenerMaterias()) {
            boolean aprobada = materia.obtenerEstado() == SubjectStatus.APROBADA;
            g2.setFont(Theme.fuente(Font.BOLD, 16));
            g2.setColor(Theme.TEXTO);
            g2.drawString(materia.obtenerNombre(), xTabla, y);
            g2.drawString(String.format("%.1f", materia.obtenerCalificacion()), xTabla + 320, y);
            g2.setColor(aprobada ? Theme.VERDE : Theme.ROJO);
            g2.drawString(aprobada ? "APROBADA" : "REPROBADA", xTabla + 390, y);
            y = y + 40;
        }
        g2.setFont(Theme.fuente(Font.BOLD, 16));
        g2.setColor(Theme.ACENTO);
        g2.drawString("Promedio", xTabla, y + 5);
        g2.drawString(String.format("%.1f", juego.obtenerPromedio()), xTabla + 320, y + 5);

        // El estudiante, con la cara que le tocó según cómo le fue
        Mood animo = Mood.NORMAL;
        if (resultado == Ending.SEMESTRE_PERDIDO) {
            animo = Mood.ESTRESADO;
        } else if (resultado == Ending.ALGUNAS_APROBADAS) {
            animo = Mood.CANSADO;
        }
        Sprite estudiante = Sprite.crearEstudiante(animo);
        int tamPixel = 8;
        Graphics2D copia = (Graphics2D) g2.create();
        copia.translate((ancho - estudiante.obtenerAncho() * tamPixel) / 2, 440);
        copia.scale(tamPixel, tamPixel);
        estudiante.dibujar(copia, 0, 0);
        copia.dispose();
        g2.dispose();
    }

    private void centrar(Graphics2D g2, String texto, int y, java.awt.Color color) {
        FontMetrics medidas = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(texto, (getWidth() - medidas.stringWidth(texto)) / 2, y);
    }
}
