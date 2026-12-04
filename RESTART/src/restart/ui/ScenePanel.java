package restart.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import restart.activities.Activity;
import restart.game.Game;
import restart.model.Student;
import restart.model.Subject;

// Dibuja el cuarto del estudiante con Java 2D. Trabaja con un "mundo" de 160 x 105 cuadritos
// y lo escala al tamaño del panel. Todo lo que se ve depende del estado del juego:
// la ventana muestra la hora del día, el calendario el día actual y la pila de hojas las tareas pendientes
@SuppressWarnings("serial")
public class ScenePanel extends JPanel {

    private static final int ANCHO = 160;
    private static final int ALTO = 105;

    private Game juego;

    public ScenePanel() {
        setBackground(Theme.FONDO);
    }

    public void establecerJuego(Game juego) {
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
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Escala: cuántos pixeles de pantalla mide cada cuadrito del mundo
        double escala = Math.min(getWidth() / (double) ANCHO, getHeight() / (double) ALTO);
        g2.translate((getWidth() - ANCHO * escala) / 2, (getHeight() - ALTO * escala) / 2);
        g2.scale(escala, escala);
        g2.setClip(0, 0, ANCHO, ALTO);

        dibujarCuarto(g2);
        dibujarVentana(g2);
        dibujarCalendario(g2);
        dibujarCama(g2);
        dibujarEscritorio(g2);
        dibujarTareasPendientes(g2);
        dibujarEstudiante(g2);
        g2.dispose();
    }

    private void dibujarCuarto(Graphics2D g) {
        // Pared con franjas
        g.setColor(new Color(0x3A2F5E));
        g.fillRect(0, 0, ANCHO, 72);
        g.setColor(new Color(0x41366B));
        for (int x = 0; x < ANCHO; x += 16) {
            g.fillRect(x, 0, 8, 70);
        }
        // Zócalo y piso de madera
        g.setColor(new Color(0x2A2145));
        g.fillRect(0, 70, ANCHO, 2);
        g.setColor(new Color(0x6B4A35));
        g.fillRect(0, 72, ANCHO, ALTO - 72);
        g.setColor(new Color(0x5A3D2B));
        for (int x = 0; x < ANCHO; x += 20) {
            g.fillRect(x, 72, 1, ALTO - 72);
        }
        g.fillRect(0, 88, ANCHO, 1);
    }

    // El cielo cambia con las horas que quedan: mañana, tarde, noche
    private void dibujarVentana(Graphics2D g) {
        double progreso = 1.0 - juego.obtenerHorasRestantes() / (double) Game.HORAS_POR_DIA;

        g.setColor(new Color(0x20193A));
        g.fillRect(14, 10, 44, 38);
        g.setColor(colorCielo(progreso));
        g.fillRect(17, 13, 38, 32);

        if (progreso < 0.75) {
            // Sol: sube y baja a lo largo del día
            int xSol = 20 + (int) (progreso * 26);
            int ySol = 38 - (int) (Math.sin(progreso * Math.PI) * 20);
            g.setColor(new Color(0xFFE066));
            g.fillRect(xSol, ySol, 6, 6);
        } else {
            // Luna y estrellas
            g.setColor(new Color(0xF5F5DC));
            g.fillRect(44, 20, 5, 5);
            g.fillRect(24, 18, 1, 1);
            g.fillRect(30, 36, 1, 1);
            g.fillRect(50, 34, 1, 1);
            g.fillRect(22, 28, 1, 1);
        }

        // Marco en cruz y repisa
        g.setColor(new Color(0x20193A));
        g.fillRect(35, 13, 2, 32);
        g.fillRect(17, 28, 38, 2);
        g.fillRect(12, 48, 48, 3);
    }

    // Cuatro momentos del día; el color se mezcla entre el que sigue y el anterior
    private Color colorCielo(double progreso) {
        Color manana = new Color(0x8FD3FF);
        Color tarde = new Color(0xFFB06B);
        Color atardecer = new Color(0xC25A7C);
        Color noche = new Color(0x1E2A5A);
        if (progreso < 1.0 / 3) {
            return mezclar(manana, tarde, progreso * 3);
        }
        if (progreso < 2.0 / 3) {
            return mezclar(tarde, atardecer, (progreso - 1.0 / 3) * 3);
        }
        return mezclar(atardecer, noche, (progreso - 2.0 / 3) * 3);
    }

    // Color intermedio entre a y b (t va de 0 a 1)
    private Color mezclar(Color a, Color b, double t) {
        int rojo = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int verde = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int azul = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(rojo, verde, azul);
    }

    private void dibujarCalendario(Graphics2D g) {
        g.setColor(new Color(0xE8E3F5));
        g.fillRect(96, 10, 28, 30);
        g.setColor(Theme.ROJO);
        g.fillRect(96, 10, 28, 8);

        g.setFont(Theme.fuente(Font.BOLD, 6));
        g.setColor(Color.WHITE);
        g.drawString("SEM " + juego.obtenerSemana(), 100, 16);

        g.setFont(Theme.fuente(Font.BOLD, 15));
        g.setColor(Theme.FONDO);
        String dia = String.valueOf(juego.obtenerDiaActual());
        FontMetrics medidas = g.getFontMetrics();
        g.drawString(dia, 110 - medidas.stringWidth(dia) / 2, 35);
    }

    private void dibujarCama(Graphics2D g) {
        g.setColor(new Color(0x7A5238));
        g.fillRect(6, 50, 4, 32);       // cabecera
        g.fillRect(6, 72, 46, 8);       // base
        g.setColor(new Color(0xB9B2D6));
        g.fillRect(10, 62, 42, 10);     // colchón
        g.setColor(Color.WHITE);
        g.fillRect(11, 58, 13, 6);      // almohada
        g.setColor(new Color(0x6C4DD0));
        g.fillRect(24, 62, 28, 10);     // cobija
        g.setColor(new Color(0x8B6CFF));
        g.fillRect(24, 62, 28, 2);
    }

    private void dibujarEscritorio(Graphics2D g) {
        // Escritorio
        g.setColor(new Color(0x8A5E3C));
        g.fillRect(100, 60, 54, 3);
        g.setColor(new Color(0x6B4A35));
        g.fillRect(102, 63, 3, 22);
        g.fillRect(148, 63, 3, 22);

        // Laptop con "código" en pantalla
        g.setColor(new Color(0x14102A));
        g.fillRect(118, 44, 18, 14);
        g.setColor(Theme.AZUL);
        g.fillRect(120, 46, 14, 10);
        g.setColor(new Color(0x2B4F8A));
        g.fillRect(121, 48, 8, 1);
        g.fillRect(121, 50, 11, 1);
        g.fillRect(121, 52, 6, 1);
        g.setColor(new Color(0x8A8AA8));
        g.fillRect(116, 58, 22, 2);

        // Lámpara
        g.setColor(new Color(0x8A8AA8));
        g.fillRect(104, 56, 8, 4);
        g.fillRect(107, 46, 2, 10);
        g.setColor(Theme.ACENTO);
        g.fillRect(102, 42, 12, 5);
    }

    // Una hoja por cada tarea sin entregar: así se ve cuánto has acumulado
    private void dibujarTareasPendientes(Graphics2D g) {
        int pendientes = 0;
        for (Subject m : juego.obtenerMaterias()) {
            pendientes = pendientes + m.obtenerTareasPendientes();
        }
        for (int i = 0; i < pendientes; i++) {
            int x = 138 + (i % 2);
            int y = 58 - 2 * (i + 1) + 2;
            g.setColor(i % 3 == 0 ? new Color(0xFFF4D6) : Color.WHITE);
            g.fillRect(x, y, 11, 2);
            g.setColor(new Color(0xD7CFEF));
            g.fillRect(x, y + 1, 11, 1);
        }
        if (pendientes > 0) {
            g.setColor(Theme.ROJO);
            g.fillRect(143, 58 - 2 * pendientes - 1, 2, 2);
        }
    }

    private void dibujarEstudiante(Graphics2D g) {
        // Sombra en el piso
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRect(72, 82, 24, 2);

        Sprite sprite = Sprite.crearEstudiante(calcularAnimo());
        Graphics2D copia = (Graphics2D) g.create();
        copia.translate(72, 48);
        copia.scale(2, 2);   // cada cuadrito del sprite mide 2 del mundo
        sprite.dibujar(copia, 0, 0);
        copia.dispose();
    }

    private Mood calcularAnimo() {
        Student alumno = juego.obtenerAlumno();
        if (alumno.obtenerEstres() >= Activity.ESTRES_ALTO) {
            return Mood.ESTRESADO;
        }
        if (alumno.obtenerEnergia() < Activity.ENERGIA_BAJA) {
            return Mood.CANSADO;
        }
        return Mood.NORMAL;
    }
}
