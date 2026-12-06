package itson.laberinto.view;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Iconos dibujados con Java2D para no depender de imágenes ni de fuentes con símbolos.
 */
public class Iconos implements Icon {

    public static final int ANTERIOR = 0;
    public static final int REPRODUCIR = 1;
    public static final int PAUSA = 2;
    public static final int SIGUIENTE = 3;

    private static final int TAM = 12;
    private final int tipo;

    public Iconos(int tipo) {
        this.tipo = tipo;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = Tema.suavizar(g);
        g2.setColor(c.getForeground());
        g2.translate(x, y);
        switch (tipo) {
            case ANTERIOR:
                g2.fillRoundRect(0, 1, 2, TAM - 2, 2, 2);
                g2.fill(triangulo(TAM, 1, 3, TAM / 2, TAM, TAM - 1));
                break;
            case SIGUIENTE:
                g2.fill(triangulo(0, 1, TAM - 3, TAM / 2, 0, TAM - 1));
                g2.fillRoundRect(TAM - 2, 1, 2, TAM - 2, 2, 2);
                break;
            case PAUSA:
                g2.fillRoundRect(2, 1, 3, TAM - 2, 2, 2);
                g2.fillRoundRect(TAM - 5, 1, 3, TAM - 2, 2, 2);
                break;
            default:
                g2.fill(triangulo(2, 0, TAM, TAM / 2, 2, TAM));
                break;
        }
        g2.dispose();
    }

    private Path2D triangulo(int x1, int y1, int x2, int y2, int x3, int y3) {
        Path2D p = new Path2D.Double();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        p.closePath();
        return p;
    }

    @Override
    public int getIconWidth() {
        return TAM;
    }

    @Override
    public int getIconHeight() {
        return TAM;
    }
}
