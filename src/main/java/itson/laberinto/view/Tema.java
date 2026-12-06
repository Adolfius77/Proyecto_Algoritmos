package itson.laberinto.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;

/**
 * Colores, fuentes y estilos compartidos por toda la interfaz.
 */
public final class Tema {

    public static final Color FONDO = new Color(0xF1, 0xF5, 0xF9);
    public static final Color TARJETA = Color.WHITE;
    public static final Color BORDE = new Color(0xE2, 0xE8, 0xF0);
    public static final Color BORDE_FUERTE = new Color(0xCB, 0xD5, 0xE1);
    public static final Color TEXTO = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXTO_SUAVE = new Color(0x64, 0x74, 0x8B);
    public static final Color PRIMARIO = new Color(0x4F, 0x46, 0xE5);
    public static final Color PRIMARIO_HOVER = new Color(0x43, 0x38, 0xCA);
    public static final Color PRIMARIO_CLARO = new Color(0xEE, 0xF2, 0xFF);
    public static final Color ENCABEZADO_INICIO = new Color(0x1E, 0x1B, 0x4B);
    public static final Color ENCABEZADO_FIN = new Color(0x43, 0x38, 0xCA);
    public static final Color CONSOLA = new Color(0xF8, 0xFA, 0xFC);

    public static final Color COLOR_BFS = new Color(0x25, 0x63, 0xEB);
    public static final Color COLOR_TOPOLOGICO = new Color(0x0D, 0x94, 0x88);
    public static final Color COLOR_DIJKSTRA = new Color(0x7C, 0x3A, 0xED);

    private static final String FAMILIA = elegirFamilia(Arrays.asList("Segoe UI", "Inter", "Helvetica Neue", "Arial"), "SansSerif");
    private static final String FAMILIA_MONO = elegirFamilia(Arrays.asList("Cascadia Mono", "Consolas", "JetBrains Mono", "DejaVu Sans Mono"), "Monospaced");

    private Tema() {
    }

    public static Font fuente(int estilo, float tam) {
        return new Font(FAMILIA, estilo, Math.round(tam));
    }

    public static Font fuenteMono(float tam) {
        return new Font(FAMILIA_MONO, Font.PLAIN, Math.round(tam));
    }

    private static String elegirFamilia(List<String> opciones, String defecto) {
        List<String> disponibles = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String opcion : opciones) {
            if (disponibles.contains(opcion)) {
                return opcion;
            }
        }
        return defecto;
    }

    /**
     * Ajustes globales de Swing. Se llama una vez antes de crear la ventana.
     */
    public static void instalar() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        Font base = fuente(Font.PLAIN, 13);
        String[] claves = {"Label.font", "Button.font", "TextField.font", "ComboBox.font", "List.font",
            "ToolTip.font", "OptionPane.messageFont", "OptionPane.buttonFont", "TextArea.font"};
        for (String clave : claves) {
            UIManager.put(clave, base);
        }
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Panel.background", FONDO);
        UIManager.put("ToolTip.background", TEXTO);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(5, 8, 5, 8));
        UIManager.put("ComboBox.selectionBackground", PRIMARIO_CLARO);
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("TextField.selectionBackground", PRIMARIO_CLARO);
        UIManager.put("TextField.selectionForeground", TEXTO);
    }

    public static Color colorAlgoritmo(String algoritmo) {
        if (algoritmo == null) {
            return PRIMARIO;
        }
        if (algoritmo.startsWith("BFS")) {
            return COLOR_BFS;
        }
        if (algoritmo.startsWith("Dijkstra")) {
            return COLOR_DIJKSTRA;
        }
        return COLOR_TOPOLOGICO;
    }

    public static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa);
    }

    public static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static JLabel etiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(fuente(Font.BOLD, 12));
        label.setForeground(TEXTO_SUAVE);
        return label;
    }

    public static void estilizarCampo(JComponent campo) {
        campo.setFont(fuente(Font.PLAIN, 13));
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(new BordeRedondeado(BORDE_FUERTE, 8, new Insets(6, 10, 6, 10)));
    }

    public static void estilizarCombo(JComboBox<String> combo) {
        combo.setUI(new ComboPlano());
        combo.setFont(fuente(Font.PLAIN, 13));
        combo.setForeground(TEXTO);
        combo.setBackground(Color.WHITE);
        combo.setBorder(new BordeRedondeado(BORDE_FUERTE, 8, new Insets(3, 6, 3, 4)));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));
                if (isSelected && index >= 0) {
                    label.setBackground(PRIMARIO_CLARO);
                    label.setForeground(PRIMARIO_HOVER);
                } else {
                    label.setBackground(Color.WHITE);
                    label.setForeground(TEXTO);
                }
                return label;
            }
        });
    }

    public static void estilizarSlider(JSlider slider) {
        slider.setUI(new SliderPlano(slider));
        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void estilizarScroll(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUI(new ScrollPlano());
        scroll.getHorizontalScrollBar().setUI(new ScrollPlano());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
    }

    /**
     * Borde con esquinas redondeadas y espacio interno.
     */
    public static class BordeRedondeado extends AbstractBorder {

        private final Color color;
        private final int radio;
        private final Insets relleno;

        public BordeRedondeado(Color color, int radio, Insets relleno) {
            this.color = color;
            this.radio = radio;
            this.relleno = relleno;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = suavizar(g);
            g2.setColor(c.isEnabled() ? color : BORDE);
            g2.drawRoundRect(x, y, width - 1, height - 1, radio * 2, radio * 2);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(relleno.top, relleno.left, relleno.bottom, relleno.right);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(relleno.top, relleno.left, relleno.bottom, relleno.right);
            return insets;
        }
    }

    private static class ComboPlano extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton flecha = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = suavizar(g);
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    Path2D chevron = new Path2D.Double();
                    chevron.moveTo(cx - 4, cy - 2);
                    chevron.lineTo(cx, cy + 2);
                    chevron.lineTo(cx + 4, cy - 2);
                    g2.setColor(comboBox.isEnabled() ? TEXTO_SUAVE : BORDE_FUERTE);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(chevron);
                    g2.dispose();
                }
            };
            flecha.setBorder(BorderFactory.createEmptyBorder());
            flecha.setContentAreaFilled(false);
            flecha.setFocusable(false);
            flecha.setPreferredSize(new Dimension(22, 22));
            return flecha;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            super.paintCurrentValue(g, bounds, false);
        }
    }

    private static class SliderPlano extends BasicSliderUI {

        SliderPlano(JSlider slider) {
            super(slider);
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(16, 16);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = suavizar(g);
            int y = trackRect.y + trackRect.height / 2 - 2;
            g2.setColor(BORDE);
            g2.fillRoundRect(trackRect.x, y, trackRect.width, 4, 4, 4);
            g2.setColor(PRIMARIO);
            int lleno = thumbRect.x + thumbRect.width / 2 - trackRect.x;
            g2.fillRoundRect(trackRect.x, y, lleno, 4, 4, 4);
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = suavizar(g);
            int d = 16;
            int x = thumbRect.x + (thumbRect.width - d) / 2;
            int y = thumbRect.y + (thumbRect.height - d) / 2;
            g2.setColor(conAlfa(PRIMARIO, 40));
            g2.fillOval(x - 3, y - 3, d + 6, d + 6);
            g2.setColor(Color.WHITE);
            g2.fillOval(x, y, d, d);
            g2.setColor(PRIMARIO);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(x + 1, y + 1, d - 2, d - 2);
            g2.dispose();
        }

        @Override
        public void paintFocus(Graphics g) {
        }
    }

    private static class ScrollPlano extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDE_FUERTE;
            trackColor = CONSOLA;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return botonVacio();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return botonVacio();
        }

        private JButton botonVacio() {
            JButton boton = new JButton();
            boton.setPreferredSize(new Dimension(0, 0));
            boton.setMinimumSize(new Dimension(0, 0));
            boton.setMaximumSize(new Dimension(0, 0));
            return boton;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = suavizar(g);
            g2.setColor(isDragging ? TEXTO_SUAVE : thumbColor);
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            } else {
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            }
            g2.dispose();
        }
    }
}
