package restart.ui;

import java.awt.Color;
import java.awt.Font;

// Colores y fuentes del juego, en un solo lugar para que todas las pantallas se vean igual
public final class Theme {

    public static final Color FONDO = new Color(0x1B1530);
    public static final Color PANEL = new Color(0x2A2145);
    public static final Color PANEL_CLARO = new Color(0x3F3367);
    public static final Color TEXTO = new Color(0xF2EEFF);
    public static final Color TEXTO_SUAVE = new Color(0xA79BD0);
    public static final Color ACENTO = new Color(0xFFC857);
    public static final Color VERDE = new Color(0x4ADE80);
    public static final Color ROJO = new Color(0xFF5C7A);
    public static final Color AZUL = new Color(0x5CC8FF);
    public static final Color MORADO = new Color(0x8B6CFF);
    public static final Color NARANJA = new Color(0xFF9F43);
    public static final Color TURQUESA = new Color(0x2BB5A8);

    // Constructor privado: esta clase solo tiene constantes, no se crean objetos de ella
    private Theme() {
    }

    public static Font fuente(int estilo, int tamano) {
        return new Font(Font.MONOSPACED, estilo, tamano);
    }
}
