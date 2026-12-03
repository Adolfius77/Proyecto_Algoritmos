/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package itson.laberinto.view;

import itson.laberinto.algoritmos.PasoAnimacion;
import itson.laberinto.model.Arista;
import itson.laberinto.model.Laberinto;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 *
 * @author Jesús Rodrigo Villegas Argüelles - 261186
 */
public class PanelLaberinto extends JPanel {

    public static final Color COLOR_PARED = new Color(0x00, 0x00, 0x00);
    public static final Color COLOR_LIBRE = new Color(0xFF, 0xFF, 0xFF);
    public static final Color COLOR_CUADRICULA = new Color(0x88, 0x88, 0x88);
    public static final Color COLOR_ENTRADA = new Color(0x1A, 0x8A, 0x2E);
    public static final Color COLOR_SALIDA = new Color(0xD6, 0x28, 0x28);
    public static final Color COLOR_CAMINO = new Color(0x1F, 0x5F, 0xBF);
    public static final Color COLOR_CAMINO_FONDO = new Color(0x6F, 0xA3, 0xF5);
    public static final Color COLOR_PENDIENTE = new Color(0xFF, 0xF3, 0xB0);
    public static final Color COLOR_PROCESADO = new Color(0xD9, 0xD9, 0xD9);
    public static final Color COLOR_PUEDE_IR = new Color(0xFF, 0xC9, 0x4D);
    public static final Color COLOR_ACTUAL = new Color(0xF2, 0x8C, 0x28);
    public static final Color COLOR_NO_PUEDE = new Color(0xE5, 0x39, 0x35);
    private static final int MARGEN = 20;

    private Laberinto laberinto;
    private List<Integer> camino;
    private PasoAnimacion paso;

    public PanelLaberinto() {
        this.camino = new ArrayList<>();
        setBackground(Color.WHITE);
    }

    public void mostrar(Laberinto laberinto, List<Integer> camino) {
        this.laberinto = laberinto;
        this.camino = camino;
        this.paso = null;
        repaint();
    }

    public void mostrarPaso(Laberinto laberinto, PasoAnimacion paso) {
        this.laberinto = laberinto;
        this.paso = paso;
        this.camino = paso.getCamino();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (laberinto == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();
        int tam = Math.min((getWidth() - 2 * MARGEN) / columnas, (getHeight() - 2 * MARGEN) / filas);
        int x0 = MARGEN;
        int y0 = MARGEN;

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                int x = x0 + c * tam;
                int y = y0 + f * tam;
                g2.setColor(colorCelda(laberinto.getNodo(f, c)));
                g2.fillRect(x, y, tam, tam);
                g2.setColor(COLOR_CUADRICULA);
                g2.drawRect(x, y, tam, tam);
            }
        }

        g2.setStroke(new BasicStroke(3));
        for (int entrada : laberinto.getEntradas()) {
            g2.setColor(COLOR_ENTRADA);
            g2.drawRect(x0 + laberinto.getColumna(entrada) * tam + 3,
                    y0 + laberinto.getFila(entrada) * tam + 3, tam - 6, tam - 6);
        }
        for (int salida : laberinto.getSalidas()) {
            g2.setColor(COLOR_SALIDA);
            g2.drawRect(x0 + laberinto.getColumna(salida) * tam + 3,
                    y0 + laberinto.getFila(salida) * tam + 3, tam - 6, tam - 6);
        }

        g2.setColor(COLOR_CAMINO);
        g2.setStroke(new BasicStroke(4));
        for (int i = 0; i < camino.size() - 1; i++) {
            int a = camino.get(i);
            int b = camino.get(i + 1);
            g2.drawLine(x0 + laberinto.getColumna(a) * tam + tam / 2, y0 + laberinto.getFila(a) * tam + tam / 2,
                    x0 + laberinto.getColumna(b) * tam + tam / 2, y0 + laberinto.getFila(b) * tam + tam / 2);
        }

        if (paso != null) {
            g2.setColor(COLOR_NO_PUEDE);
            g2.setStroke(new BasicStroke(3));
            int m = tam / 4;
            for (int nodo : paso.getNoPuedeIr()) {
                int x = x0 + laberinto.getColumna(nodo) * tam;
                int y = y0 + laberinto.getFila(nodo) * tam;
                g2.drawLine(x + m, y + m, x + tam - m, y + tam - m);
                g2.drawLine(x + tam - m, y + m, x + m, y + tam - m);
            }
            if (paso.getActual() != -1) {
                g2.setColor(COLOR_ACTUAL);
                g2.setStroke(new BasicStroke(4));
                g2.drawRect(x0 + laberinto.getColumna(paso.getActual()) * tam,
                        y0 + laberinto.getFila(paso.getActual()) * tam, tam, tam);
            }
        }
        g2.setStroke(new BasicStroke(1));

        if (tam >= 30) {
            dibujarTextos(g2, x0, y0, tam);
        }
    }

    private Color colorCelda(int nodo) {
        if (!laberinto.esLibre(nodo)) {
            return COLOR_PARED;
        }
        if (camino.contains(nodo)) {
            return COLOR_CAMINO_FONDO;
        }
        if (paso == null) {
            return COLOR_LIBRE;
        }
        if (paso.getPuedeIr().contains(nodo)) {
            return COLOR_PUEDE_IR;
        }
        if (paso.getEstado(nodo) == PasoAnimacion.PENDIENTE) {
            return COLOR_PENDIENTE;
        }
        if (paso.getEstado(nodo) == PasoAnimacion.PROCESADO) {
            return COLOR_PROCESADO;
        }
        return COLOR_LIBRE;
    }

    private void dibujarTextos(Graphics2D g2, int x0, int y0, int tam) {
        Font normal = new Font("SansSerif", Font.PLAIN, 12);
        Font negrita = new Font("SansSerif", Font.BOLD, 12);
        g2.setFont(normal);
        FontMetrics fm = g2.getFontMetrics();
        for (int nodo = 0; nodo < laberinto.getGrafo().getNumeroNodos(); nodo++) {
            if (!laberinto.esLibre(nodo)) {
                continue;
            }
            int x = x0 + laberinto.getColumna(nodo) * tam;
            int y = y0 + laberinto.getFila(nodo) * tam;
            g2.setFont(normal);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(laberinto.nombre(nodo), x + 8, y + 20);

            String valor = textoValor(nodo);
            if (!valor.isEmpty()) {
                g2.setFont(negrita);
                g2.setColor(Color.BLACK);
                g2.drawString(valor, x + 8, y + tam - 8);
            }

            g2.setFont(normal);
            for (Arista arista : laberinto.getGrafo().getAristas(nodo)) {
                int destino = arista.getDestino();
                String peso = String.valueOf(arista.getPeso());
                int px = x + tam / 2;
                int py = y + tam / 2;
                if (laberinto.getFila(destino) == laberinto.getFila(nodo)) {
                    px = x + tam;
                } else {
                    py = y + tam;
                }
                int ancho = fm.stringWidth(peso) + 8;
                int alto = fm.getHeight();
                boolean revisada = paso != null && paso.getActual() == nodo;
                if (revisada && paso.getPuedeIr().contains(destino)) {
                    g2.setColor(COLOR_PUEDE_IR);
                } else {
                    g2.setColor(Color.WHITE);
                }
                g2.fillRoundRect(px - ancho / 2, py - alto / 2, ancho, alto, 6, 6);
                if (revisada) {
                    g2.setColor(COLOR_ACTUAL);
                } else {
                    g2.setColor(COLOR_CUADRICULA);
                }
                g2.drawRoundRect(px - ancho / 2, py - alto / 2, ancho, alto, 6, 6);
                if (esAristaDelCamino(nodo, destino)) {
                    g2.setColor(COLOR_CAMINO);
                } else if (revisada && paso.getNoPuedeIr().contains(destino)) {
                    g2.setColor(COLOR_NO_PUEDE);
                } else {
                    g2.setColor(Color.DARK_GRAY);
                }
                g2.drawString(peso, px - fm.stringWidth(peso) / 2, py + fm.getAscent() / 2 - 1);
            }
        }
    }

    private String textoValor(int nodo) {
        if (paso == null || !paso.tieneValores()) {
            return "";
        }
        int valor = paso.getValor(nodo);
        if (paso.getAlgoritmo().equals(PasoAnimacion.DIJKSTRA)) {
            if (valor == Integer.MAX_VALUE) {
                return "d=∞";
            }
            return "d=" + valor;
        }
        if (valor > 0) {
            return "#" + valor;
        }
        return "";
    }

    private boolean esAristaDelCamino(int origen, int destino) {
        for (int i = 0; i < camino.size() - 1; i++) {
            if (camino.get(i) == origen && camino.get(i + 1) == destino) {
                return true;
            }
        }
        return false;
    }
}