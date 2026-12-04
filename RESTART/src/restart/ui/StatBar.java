package restart.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;

// Barra para mostrar una estadística (energía, estrés, horas)
@SuppressWarnings("serial")
public class StatBar extends JComponent {

    private String titulo;
    private int maximo;
    private int umbral;           // marca la línea donde empieza a afectar el rendimiento (0 = sin marca)
    private boolean altoEsMalo;   // en el estrés, tener mucho es malo
    private Color colorFijo;      // si no es null, la barra siempre usa este color
    private int valor;

    public StatBar(String titulo, int maximo, int umbral, boolean altoEsMalo) {
        this.titulo = titulo;
        this.maximo = maximo;
        this.umbral = umbral;
        this.altoEsMalo = altoEsMalo;
        setPreferredSize(new Dimension(300, 30));
    }

    public void establecerValor(int valor) {
        this.valor = valor;
        repaint();
    }

    public void establecerColorFijo(Color color) {
        this.colorFijo = color;
    }

    // Verde = bien, amarillo = cuidado, rojo = mal
    private Color colorActual() {
        if (colorFijo != null) {
            return colorFijo;
        }
        if (altoEsMalo) {
            if (valor >= umbral) {
                return Theme.ROJO;
            }
            if (valor >= umbral - 20) {
                return Theme.ACENTO;
            }
            return Theme.VERDE;
        }
        if (valor < umbral) {
            return Theme.ROJO;
        }
        if (valor < umbral + 20) {
            return Theme.ACENTO;
        }
        return Theme.VERDE;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();

        // Título a la izquierda
        g2.setFont(Theme.fuente(Font.BOLD, 13));
        g2.setColor(Theme.TEXTO_SUAVE);
        g2.drawString(titulo, 0, alto / 2 + 5);

        // Fondo de la barra y relleno
        int x0 = 84;
        int largo = ancho - x0 - 64;   // el resto se reserva para el número
        g2.setColor(Theme.FONDO);
        g2.fillRoundRect(x0, 3, largo, alto - 6, 10, 10);

        int relleno = (int) (largo * (double) valor / maximo);
        if (relleno > 0) {
            g2.setColor(colorActual());
            g2.fillRoundRect(x0, 3, relleno, alto - 6, 10, 10);
        }

        // Marca del umbral
        if (umbral > 0) {
            int xUmbral = x0 + largo * umbral / maximo;
            g2.setColor(Theme.TEXTO);
            g2.fillRect(xUmbral, 1, 2, alto - 2);
        }

        // Valor, a la derecha de la barra
        String texto = valor + "/" + maximo;
        g2.setFont(Theme.fuente(Font.BOLD, 12));
        FontMetrics medidas = g2.getFontMetrics();
        g2.setColor(Theme.TEXTO);
        g2.drawString(texto, ancho - medidas.stringWidth(texto), alto / 2 + 4);
        g2.dispose();
    }
}
