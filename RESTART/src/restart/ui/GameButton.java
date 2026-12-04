package restart.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

// Un JButton con diseño propio: lo dibujamos nosotros para que se vea igual en cualquier sistema
@SuppressWarnings("serial")
public class GameButton extends JButton {

    private Color color;
    private String detalle;
    private boolean encima;

    public GameButton(String texto, String detalle, Color color) {
        super(texto);
        this.color = color;
        this.detalle = detalle;

        // Apagamos el dibujo normal del botón
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(170, 58));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                repaint();
            }
        });
    }

    // Si el botón es oscuro el texto va claro, y si es claro el texto va oscuro
    private Color colorDeTextoSobre(Color fondo) {
        double luminosidad = 0.299 * fondo.getRed() + 0.587 * fondo.getGreen() + 0.114 * fondo.getBlue();
        if (luminosidad < 120) {
            return Theme.TEXTO;
        }
        return Theme.FONDO;
    }

    public void establecerDetalle(String detalle) {
        this.detalle = detalle;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();
        boolean activo = isEnabled();
        boolean presionado = activo && getModel().isPressed();

        Color base = color;
        if (!activo) {
            base = new Color(0x4A4366);
        } else if (presionado) {
            base = color.darker();
        } else if (encima) {
            base = color.brighter();
        }

        // Sombra del botón y luego el botón (baja unos pixeles al presionarlo)
        g2.setColor(base.darker().darker());
        g2.fillRoundRect(0, 5, ancho, alto - 5, 16, 16);
        int desplazamiento = presionado ? 4 : 0;
        g2.setColor(base);
        g2.fillRoundRect(0, desplazamiento, ancho, alto - 5, 16, 16);

        // Texto principal y detalle (centrados)
        Color colorTexto = activo ? colorDeTextoSobre(color) : Theme.TEXTO_SUAVE;
        g2.setColor(colorTexto);
        Font fuentePrincipal = Theme.fuente(Font.BOLD, 15);
        g2.setFont(fuentePrincipal);
        FontMetrics medidas = g2.getFontMetrics();
        int yTexto = desplazamiento + (alto - 5) / 2 + medidas.getAscent() / 2 - 2;
        if (detalle != null && !detalle.isEmpty()) {
            yTexto = desplazamiento + 22;
        }
        g2.drawString(getText(), (ancho - medidas.stringWidth(getText())) / 2, yTexto);

        if (detalle != null && !detalle.isEmpty()) {
            g2.setFont(Theme.fuente(Font.PLAIN, 12));
            FontMetrics medidasDetalle = g2.getFontMetrics();
            g2.drawString(detalle, (ancho - medidasDetalle.stringWidth(detalle)) / 2, desplazamiento + 40);
        }
        g2.dispose();
    }
}
