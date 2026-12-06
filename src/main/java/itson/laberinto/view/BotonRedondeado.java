package itson.laberinto.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;

/**
 * Botón plano con esquinas redondeadas y efecto al pasar el mouse.
 */
public class BotonRedondeado extends JButton {

    public static final int PRIMARIO = 0;
    public static final int SECUNDARIO = 1;

    private final int estilo;
    private boolean encima;

    public BotonRedondeado(String texto, int estilo) {
        this(texto, null, estilo);
    }

    public BotonRedondeado(String texto, Icon icono, int estilo) {
        super(texto, icono);
        this.estilo = estilo;
        setFont(Tema.fuente(Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(6);
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(estilo == PRIMARIO ? Color.WHITE : Tema.TEXTO);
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

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = Math.max(d.height, 36);
        return d;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        int w = getWidth();
        int h = getHeight();
        boolean presionado = getModel().isPressed();
        if (estilo == PRIMARIO) {
            Color fondo = Tema.PRIMARIO;
            if (!isEnabled()) {
                fondo = Tema.BORDE_FUERTE;
            } else if (presionado) {
                fondo = Tema.ENCABEZADO_INICIO;
            } else if (encima) {
                fondo = Tema.PRIMARIO_HOVER;
            }
            if (isEnabled()) {
                g2.setColor(Tema.conAlfa(Tema.PRIMARIO, 45));
                g2.fillRoundRect(0, 2, w, h - 1, 12, 12);
            }
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, w, h - 2, 12, 12);
        } else {
            Color fondo = Color.WHITE;
            if (isEnabled() && presionado) {
                fondo = Tema.BORDE;
            } else if (isEnabled() && encima) {
                fondo = Tema.PRIMARIO_CLARO;
            }
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, w - 1, h - 2, 12, 12);
            g2.setColor(isEnabled() && encima ? Tema.PRIMARIO : Tema.BORDE_FUERTE);
            g2.drawRoundRect(0, 0, w - 1, h - 3, 12, 12);
        }
        g2.dispose();
        setForeground(colorTexto());
        super.paintComponent(g);
    }

    private Color colorTexto() {
        if (estilo == PRIMARIO) {
            return Color.WHITE;
        }
        if (!isEnabled()) {
            return Tema.BORDE_FUERTE;
        }
        return encima ? Tema.PRIMARIO_HOVER : Tema.TEXTO;
    }
}
