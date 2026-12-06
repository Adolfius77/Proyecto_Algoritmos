package itson.laberinto.view;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Panel blanco con esquinas redondeadas y una sombra suave.
 */
public class Tarjeta extends JPanel {

    private static final int RADIO = 16;
    private static final int SOMBRA = 3;

    public Tarjeta() {
        this(new BorderLayout());
    }

    public Tarjeta(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16 + SOMBRA, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        int w = getWidth();
        int h = getHeight() - SOMBRA;
        for (int i = SOMBRA; i > 0; i--) {
            g2.setColor(Tema.conAlfa(Tema.TEXTO, 6 + (SOMBRA - i) * 3));
            g2.fillRoundRect(0, i, w, h, RADIO, RADIO);
        }
        g2.setColor(Tema.TARJETA);
        g2.fillRoundRect(0, 0, w, h, RADIO, RADIO);
        g2.setColor(Tema.BORDE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, RADIO, RADIO);
        g2.dispose();
    }
}
