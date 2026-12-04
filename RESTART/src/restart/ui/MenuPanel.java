package restart.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

import restart.persistence.SaveManager;

@SuppressWarnings("serial")
public class MenuPanel extends JPanel {

    private SaveManager guardado = new SaveManager();
    private GameButton botonContinuar;

    public MenuPanel(MainFrame ventana) {
        setLayout(new BorderLayout());

        GameButton botonNuevo = new GameButton("NUEVO JUEGO", "", Theme.ACENTO);
        botonNuevo.addActionListener(e -> ventana.nuevoJuego());

        GameButton botonAleatorio = new GameButton("SEMESTRE ALEATORIO", "", Theme.VERDE);
        botonAleatorio.addActionListener(e -> ventana.nuevoJuegoAleatorio());

        botonContinuar = new GameButton("CONTINUAR PARTIDA", "", Theme.AZUL);
        botonContinuar.addActionListener(e -> ventana.continuarPartida());

        GameButton botonSalir = new GameButton("SALIR", "", Theme.PANEL_CLARO);
        botonSalir.addActionListener(e -> ventana.salir());

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setLayout(new BoxLayout(botones, BoxLayout.Y_AXIS));
        botones.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));
        agregarBoton(botones, botonNuevo);
        agregarBoton(botones, botonAleatorio);
        agregarBoton(botones, botonContinuar);
        agregarBoton(botones, botonSalir);
        add(botones, BorderLayout.SOUTH);

        actualizar();
    }

    private void agregarBoton(JPanel panel, GameButton boton) {
        Dimension tamano = new Dimension(280, 52);
        boton.setPreferredSize(tamano);
        boton.setMaximumSize(tamano);
        boton.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(boton);
        panel.add(Box.createRigidArea(new Dimension(0, 14)));
    }

    // "Continuar" solo se activa si existe una partida guardada
    public void actualizar() {
        botonContinuar.setEnabled(guardado.existePartida());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();

        // Fondo degradado
        g2.setPaint(new GradientPaint(0, 0, Theme.FONDO, 0, alto, new Color(0x3B2470)));
        g2.fillRect(0, 0, ancho, alto);

        // Estrellitas en posiciones fijas (la semilla es siempre la misma)
        Random azar = new Random(7);
        for (int i = 0; i < 60; i++) {
            int x = azar.nextInt(ancho);
            int y = azar.nextInt(alto * 2 / 3);
            int tam = 2 + azar.nextInt(3);
            g2.setColor(i % 5 == 0 ? Theme.ACENTO : Theme.TEXTO_SUAVE);
            g2.fillRect(x, y, tam, tam);
        }

        // Título con sombra
        g2.setFont(Theme.fuente(Font.BOLD, 72));
        FontMetrics medidas = g2.getFontMetrics();
        int xTitulo = (ancho - medidas.stringWidth("RE:START")) / 2;
        g2.setColor(Theme.MORADO);
        g2.drawString("RE:START", xTitulo + 5, 125);
        g2.setColor(Theme.ACENTO);
        g2.drawString("RE:START", xTitulo, 120);

        g2.setFont(Theme.fuente(Font.BOLD, 22));
        medidas = g2.getFontMetrics();
        String subtitulo = "EL ÚLTIMO SEMESTRE";
        g2.setColor(Theme.TEXTO);
        g2.drawString(subtitulo, (ancho - medidas.stringWidth(subtitulo)) / 2, 160);

        // El estudiante, cansado, dibujado en grande
        Sprite estudiante = Sprite.crearEstudiante(Mood.CANSADO);
        int tamPixel = 9;
        int xSprite = (ancho - estudiante.obtenerAncho() * tamPixel) / 2;
        Graphics2D copia = (Graphics2D) g2.create();
        copia.translate(xSprite, 190);
        copia.scale(tamPixel, tamPixel);
        estudiante.dibujar(copia, 0, 0);
        copia.dispose();

        g2.setFont(Theme.fuente(Font.PLAIN, 12));
        g2.setColor(Theme.TEXTO_SUAVE);
        String pie = "Prototipo · Avance 2";
        medidas = g2.getFontMetrics();
        g2.drawString(pie, (ancho - medidas.stringWidth(pie)) / 2, alto - 16);
        g2.dispose();
    }
}
