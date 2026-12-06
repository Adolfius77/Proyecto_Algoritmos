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
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 *
 * @author Jesús Rodrigo Villegas Argüelles - 261186
 */
public class PanelLaberinto extends JPanel {

    public static final Color COLOR_PARED = new Color(0x1E, 0x29, 0x3B);
    public static final Color COLOR_LIBRE = new Color(0xFF, 0xFF, 0xFF);
    public static final Color COLOR_CUADRICULA = new Color(0xCB, 0xD5, 0xE1);
    public static final Color COLOR_TABLERO = new Color(0xE2, 0xE8, 0xF0);
    public static final Color COLOR_ENTRADA = new Color(0x16, 0xA3, 0x4A);
    public static final Color COLOR_SALIDA = new Color(0xDC, 0x26, 0x26);
    public static final Color COLOR_CAMINO = new Color(0x25, 0x63, 0xEB);
    public static final Color COLOR_CAMINO_FONDO = new Color(0xBF, 0xDB, 0xFE);
    public static final Color COLOR_PENDIENTE = new Color(0xFE, 0xF3, 0xC7);
    public static final Color COLOR_PROCESADO = new Color(0xE2, 0xE8, 0xF0);
    public static final Color COLOR_PUEDE_IR = new Color(0xFC, 0xD3, 0x4D);
    public static final Color COLOR_ACTUAL = new Color(0xF9, 0x73, 0x16);
    public static final Color COLOR_NO_PUEDE = new Color(0xEF, 0x44, 0x44);
    private static final int MARGEN = 16;

    private Laberinto laberinto;
    private List<Integer> camino;
    private PasoAnimacion paso;

    public PanelLaberinto() {
        this.camino = new ArrayList<>();
        setOpaque(false);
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
        Graphics2D g2 = Tema.suavizar(g);
        if (laberinto == null) {
            dibujarVacio(g2);
            g2.dispose();
            return;
        }

        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();
        int tam = Math.min((getWidth() - 2 * MARGEN) / columnas, (getHeight() - 2 * MARGEN) / filas);
        if (tam <= 0) {
            g2.dispose();
            return;
        }
        int x0 = (getWidth() - tam * columnas) / 2;
        int y0 = (getHeight() - tam * filas) / 2;
        int hueco = tam >= 24 ? 2 : 1;
        int radio = Math.max(4, tam / 5);

        g2.setColor(COLOR_TABLERO);
        g2.fillRoundRect(x0 - 6, y0 - 6, tam * columnas + 12, tam * filas + 12, radio + 8, radio + 8);

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                int nodo = laberinto.getNodo(f, c);
                g2.setColor(colorCelda(nodo));
                g2.fillRoundRect(x0 + c * tam + hueco, y0 + f * tam + hueco,
                        tam - 2 * hueco, tam - 2 * hueco, radio, radio);
            }
        }

        float grosor = Math.max(2f, tam / 18f);
        g2.setStroke(new BasicStroke(grosor));
        int m = hueco + 2;
        for (int entrada : laberinto.getEntradas()) {
            dibujarMarco(g2, entrada, x0, y0, tam, m, radio, COLOR_ENTRADA);
        }
        for (int salida : laberinto.getSalidas()) {
            dibujarMarco(g2, salida, x0, y0, tam, m, radio, COLOR_SALIDA);
        }

        if (camino.size() > 1) {
            Path2D linea = new Path2D.Double();
            for (int i = 0; i < camino.size(); i++) {
                int nodo = camino.get(i);
                double cx = x0 + laberinto.getColumna(nodo) * tam + tam / 2.0;
                double cy = y0 + laberinto.getFila(nodo) * tam + tam / 2.0;
                if (i == 0) {
                    linea.moveTo(cx, cy);
                } else {
                    linea.lineTo(cx, cy);
                }
            }
            float ancho = Math.max(3f, tam / 9f);
            g2.setStroke(new BasicStroke(ancho + 4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Tema.conAlfa(Color.WHITE, 170));
            g2.draw(linea);
            g2.setStroke(new BasicStroke(ancho, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(COLOR_CAMINO);
            g2.draw(linea);
            int punto = Math.round(ancho * 2.2f);
            int inicio = camino.get(0);
            int fin = camino.get(camino.size() - 1);
            g2.fillOval(x0 + laberinto.getColumna(inicio) * tam + tam / 2 - punto / 2,
                    y0 + laberinto.getFila(inicio) * tam + tam / 2 - punto / 2, punto, punto);
            g2.fillOval(x0 + laberinto.getColumna(fin) * tam + tam / 2 - punto / 2,
                    y0 + laberinto.getFila(fin) * tam + tam / 2 - punto / 2, punto, punto);
        }

        if (paso != null) {
            g2.setColor(COLOR_NO_PUEDE);
            g2.setStroke(new BasicStroke(Math.max(2.5f, tam / 16f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = tam / 3;
            for (int nodo : paso.getNoPuedeIr()) {
                int cx = x0 + laberinto.getColumna(nodo) * tam;
                int cy = y0 + laberinto.getFila(nodo) * tam;
                g2.drawLine(cx + x, cy + x, cx + tam - x, cy + tam - x);
                g2.drawLine(cx + tam - x, cy + x, cx + x, cy + tam - x);
            }
            if (paso.getActual() != -1) {
                int cx = x0 + laberinto.getColumna(paso.getActual()) * tam;
                int cy = y0 + laberinto.getFila(paso.getActual()) * tam;
                g2.setColor(Tema.conAlfa(COLOR_ACTUAL, 60));
                g2.setStroke(new BasicStroke(grosor + 5));
                g2.drawRoundRect(cx, cy, tam, tam, radio + 4, radio + 4);
                g2.setColor(COLOR_ACTUAL);
                g2.setStroke(new BasicStroke(grosor + 1));
                g2.drawRoundRect(cx + 1, cy + 1, tam - 2, tam - 2, radio + 2, radio + 2);
            }
        }
        g2.setStroke(new BasicStroke(1));

        if (tam >= 30) {
            dibujarTextos(g2, x0, y0, tam);
        }
        g2.dispose();
    }

    private void dibujarMarco(Graphics2D g2, int nodo, int x0, int y0, int tam, int m, int radio, Color color) {
        int x = x0 + laberinto.getColumna(nodo) * tam;
        int y = y0 + laberinto.getFila(nodo) * tam;
        g2.setColor(color);
        g2.drawRoundRect(x + m, y + m, tam - 2 * m, tam - 2 * m, radio, radio);
    }

    private void dibujarVacio(Graphics2D g2) {
        int w = Math.min(420, getWidth() - 40);
        int h = 180;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;
        g2.setColor(Tema.BORDE_FUERTE);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 6f}, 0f));
        g2.drawRoundRect(x, y, w, h, 20, 20);

        int celda = 14;
        int gx = getWidth() / 2 - celda * 2;
        int gy = y + 30;
        boolean[] patron = {true, false, true, true, false, false, true, false, true, true, false, true, false, true, false, false};
        for (int i = 0; i < 16; i++) {
            g2.setColor(patron[i] ? COLOR_PARED : COLOR_TABLERO);
            g2.fillRoundRect(gx + (i % 4) * celda, gy + (i / 4) * celda, celda - 2, celda - 2, 4, 4);
        }

        g2.setColor(Tema.TEXTO);
        g2.setFont(Tema.fuente(Font.BOLD, 16));
        centrar(g2, "Genera un laberinto para comenzar", y + 115);
        g2.setColor(Tema.TEXTO_SUAVE);
        g2.setFont(Tema.fuente(Font.PLAIN, 13));
        centrar(g2, "Elige filas, columnas y una semilla en el panel de la izquierda", y + 140);
    }

    private void centrar(Graphics2D g2, String texto, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, y);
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
        int tamLetra = tam >= 56 ? 12 : 11;
        Font normal = Tema.fuente(Font.PLAIN, tamLetra);
        Font negrita = Tema.fuente(Font.BOLD, tamLetra + 1);
        Font pesoFuente = Tema.fuente(Font.BOLD, tamLetra - 1);
        for (int nodo = 0; nodo < laberinto.getGrafo().getNumeroNodos(); nodo++) {
            if (!laberinto.esLibre(nodo)) {
                continue;
            }
            int x = x0 + laberinto.getColumna(nodo) * tam;
            int y = y0 + laberinto.getFila(nodo) * tam;
            g2.setFont(normal);
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.drawString(laberinto.nombre(nodo), x + 7, y + 6 + g2.getFontMetrics().getAscent());

            String valor = textoValor(nodo);
            if (!valor.isEmpty()) {
                g2.setFont(negrita);
                g2.setColor(Tema.TEXTO);
                g2.drawString(valor, x + 7, y + tam - 8);
            }
        }

        g2.setFont(pesoFuente);
        FontMetrics fm = g2.getFontMetrics();
        for (int nodo = 0; nodo < laberinto.getGrafo().getNumeroNodos(); nodo++) {
            if (!laberinto.esLibre(nodo)) {
                continue;
            }
            int x = x0 + laberinto.getColumna(nodo) * tam;
            int y = y0 + laberinto.getFila(nodo) * tam;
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
                int ancho = fm.stringWidth(peso) + 10;
                int alto = fm.getHeight() + 2;
                boolean revisada = paso != null && paso.getActual() == nodo;
                boolean enCamino = esAristaDelCamino(nodo, destino);
                Color fondo = Color.WHITE;
                Color borde = COLOR_CUADRICULA;
                Color texto = Tema.TEXTO_SUAVE;
                if (enCamino) {
                    fondo = COLOR_CAMINO;
                    borde = COLOR_CAMINO;
                    texto = Color.WHITE;
                } else if (revisada && paso.getPuedeIr().contains(destino)) {
                    fondo = COLOR_PUEDE_IR;
                    borde = COLOR_ACTUAL;
                    texto = Tema.TEXTO;
                } else if (revisada && paso.getNoPuedeIr().contains(destino)) {
                    borde = COLOR_NO_PUEDE;
                    texto = COLOR_NO_PUEDE;
                } else if (revisada) {
                    borde = COLOR_ACTUAL;
                }
                g2.setColor(fondo);
                g2.fillRoundRect(px - ancho / 2, py - alto / 2, ancho, alto, alto, alto);
                g2.setColor(borde);
                g2.drawRoundRect(px - ancho / 2, py - alto / 2, ancho, alto, alto, alto);
                g2.setColor(texto);
                g2.drawString(peso, px - fm.stringWidth(peso) / 2, py + (fm.getAscent() - fm.getDescent()) / 2 + 1);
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
