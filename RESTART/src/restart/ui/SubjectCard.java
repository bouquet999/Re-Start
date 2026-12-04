package restart.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import restart.model.Subject;
import restart.model.SubjectStatus;

// Tarjeta de una materia: nota, estado, tareas pendientes y dificultad. Se puede seleccionar con clic
@SuppressWarnings("serial")
public class SubjectCard extends JPanel {

    private Subject materia;
    private boolean seleccionada;

    public SubjectCard(Subject materia, Runnable alHacerClic) {
        this.materia = materia;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 80));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                alHacerClic.run();
            }
        });
    }

    public Subject obtenerMateria() {
        return materia;
    }

    public void establecerSeleccionada(boolean seleccionada) {
        this.seleccionada = seleccionada;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();

        // Fondo de la tarjeta (con borde amarillo si es la materia elegida)
        g2.setColor(seleccionada ? Theme.PANEL_CLARO : Theme.PANEL);
        g2.fillRoundRect(0, 0, ancho - 1, alto - 1, 16, 16);
        if (seleccionada) {
            g2.setColor(Theme.ACENTO);
            g2.drawRoundRect(1, 1, ancho - 3, alto - 3, 16, 16);
        }

        // Nombre de la materia
        g2.setFont(Theme.fuente(Font.BOLD, 14));
        g2.setColor(Theme.TEXTO);
        g2.drawString(materia.obtenerNombre(), 14, 24);

        // Etiqueta de estado (arriba a la derecha)
        boolean aprobada = materia.obtenerEstado() == SubjectStatus.APROBADA;
        String estado = aprobada ? "APROBADA" : "EN RIESGO";
        g2.setFont(Theme.fuente(Font.BOLD, 11));
        FontMetrics medidas = g2.getFontMetrics();
        int anchoEtiqueta = medidas.stringWidth(estado) + 14;
        g2.setColor(aprobada ? Theme.VERDE : Theme.ROJO);
        g2.fillRoundRect(ancho - anchoEtiqueta - 12, 9, anchoEtiqueta, 20, 10, 10);
        g2.setColor(Theme.FONDO);
        g2.drawString(estado, ancho - anchoEtiqueta - 5, 23);

        // Barra de calificación (de 0 a 10) con una marca en el 6, que es la nota para aprobar
        int xBarra = 14;
        int largo = ancho - 28;
        g2.setColor(Theme.FONDO);
        g2.fillRoundRect(xBarra, 36, largo, 12, 8, 8);
        int relleno = (int) (largo * materia.obtenerCalificacion() / Subject.NOTA_MAXIMA);
        if (relleno > 0) {
            g2.setColor(aprobada ? Theme.VERDE : Theme.ACENTO);
            g2.fillRoundRect(xBarra, 36, relleno, 12, 8, 8);
        }
        int xMarca = xBarra + (int) (largo * Subject.NOTA_APROBATORIA / Subject.NOTA_MAXIMA);
        g2.setColor(Theme.TEXTO);
        g2.fillRect(xMarca, 33, 2, 18);

        // Datos de abajo: nota, tareas pendientes y dificultad
        g2.setFont(Theme.fuente(Font.BOLD, 13));
        g2.setColor(Theme.TEXTO);
        g2.drawString(String.format("Nota %.1f", materia.obtenerCalificacion()), 14, 70);

        int pendientes = materia.obtenerTareasPendientes();
        g2.setColor(pendientes > 0 ? Theme.ACENTO : Theme.VERDE);
        g2.drawString("Tareas: " + pendientes, 110, 70);

        g2.setFont(Theme.fuente(Font.PLAIN, 11));
        g2.setColor(Theme.TEXTO_SUAVE);
        g2.drawString("Dif.", ancho - 76, 70);
        for (int i = 1; i <= 3; i++) {
            g2.setColor(i <= materia.obtenerDificultad() ? Theme.MORADO : Theme.FONDO);
            g2.fillRect(ancho - 52 + (i - 1) * 14, 60, 10, 10);
        }
        g2.dispose();
    }
}
