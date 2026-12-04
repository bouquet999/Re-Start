package restart.ui;

import java.awt.Color;
import java.awt.Graphics2D;

// Dibuja pixel art: cada letra de la matriz es un cuadrito de color
public class Sprite {

    private String[] filas;

    public Sprite(String[] filas) {
        this.filas = filas;
    }

    public int obtenerAncho() {
        return filas[0].length();
    }

    public int obtenerAlto() {
        return filas.length;
    }

    public void dibujar(Graphics2D g, int x, int y) {
        for (int fila = 0; fila < filas.length; fila++) {
            for (int col = 0; col < filas[fila].length(); col++) {
                Color color = colorDe(filas[fila].charAt(col));
                if (color != null) {
                    g.setColor(color);
                    g.fillRect(x + col, y + fila, 1, 1);
                }
            }
        }
    }

    // Cada letra representa un color. El punto es transparente
    private Color colorDe(char letra) {
        switch (letra) {
            case 'H': return new Color(0x3B2A20);   // pelo
            case 'S': return new Color(0xF1C27D);   // piel
            case 'E': return new Color(0x1B1530);   // ojos
            case 'e': return new Color(0xC9966B);   // párpado (ojo cerrado)
            case 'L': return new Color(0x9C7AA8);   // ojeras
            case 'M': return new Color(0xB5483E);   // boca
            case 'B': return new Color(0x2BB5A8);   // playera
            case 'P': return new Color(0x34407A);   // pantalón
            case 'O': return new Color(0x1B1530);   // zapatos
            case 'D': return new Color(0x5CC8FF);   // gota de sudor
            default: return null;
        }
    }

    // Crea al estudiante. Solo cambian 3 filas (ojos, ojeras y boca) según su ánimo
    public static Sprite crearEstudiante(Mood animo) {
        String ojos = "..SSESSESS..";
        String ojeras = "..SSSSSSSS..";
        String boca = "..SSSMMSSS..";

        if (animo == Mood.CANSADO) {
            ojos = "..SSeSSeSS..";
            ojeras = "..SSLSSLSS..";
        } else if (animo == Mood.ESTRESADO) {
            ojos = "..SSESSESSD.";
            boca = "..SSMMMMSS..";
        }

        String[] filas = {
            "....HHHH....",
            "...HHHHHH...",
            "..HHHHHHHH..",
            "..HSSSSSSH..",
            ojos,
            ojeras,
            boca,
            "...SSSSSS...",
            "....BBBB....",
            "..BBBBBBBB..",
            ".SBBBBBBBBS.",
            ".SBBBBBBBBS.",
            "..BBBBBBBB..",
            "..PPPPPPPP..",
            "..PPP..PPP..",
            "..PPP..PPP..",
            "..OOO..OOO.."
        };
        return new Sprite(filas);
    }
}
