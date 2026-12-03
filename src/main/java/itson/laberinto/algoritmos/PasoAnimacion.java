/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package itson.laberinto.algoritmos;

import itson.laberinto.model.Laberinto;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Jesús Rodrigo Villegas Argüelles - 261186
 */
public class PasoAnimacion {

    public static final String BFS = "BFS";
    public static final String TOPOLOGICO = "Orden topológico";
    public static final String DIJKSTRA = "Dijkstra";

    public static final int SIN_VISITAR = 0;
    public static final int PENDIENTE = 1;
    public static final int PROCESADO = 2;

    private String algoritmo;
    private String descripcion;
    private int actual;
    private int[] estado;
    private int[] valor;
    private List<Integer> puedeIr;
    private List<Integer> noPuedeIr;
    private List<Integer> camino;
    private int inicio;
    private int fin;

    public PasoAnimacion(String algoritmo, String descripcion, int actual, int[] estado, int[] valor) {
        this.algoritmo = algoritmo;
        this.descripcion = descripcion;
        this.actual = actual;
        this.estado = estado.clone();
        if (valor != null) {
            this.valor = valor.clone();
        }
        this.puedeIr = new ArrayList<>();
        this.noPuedeIr = new ArrayList<>();
        this.camino = new ArrayList<>();
    }

    public void marcarParedes(Laberinto laberinto, int nodo) {
        int fila = laberinto.getFila(nodo);
        int columna = laberinto.getColumna(nodo);
        if (columna + 1 < laberinto.getColumnas() && !laberinto.esLibre(fila, columna + 1)) {
            noPuedeIr.add(laberinto.getNodo(fila, columna + 1));
        }
        if (fila + 1 < laberinto.getFilas() && !laberinto.esLibre(fila + 1, columna)) {
            noPuedeIr.add(laberinto.getNodo(fila + 1, columna));
        }
    }

    public void agregarPuedeIr(int nodo) {
        puedeIr.add(nodo);
    }

    public void agregarNoPuedeIr(int nodo) {
        noPuedeIr.add(nodo);
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getActual() {
        return actual;
    }

    public int getEstado(int nodo) {
        return estado[nodo];
    }

    public boolean tieneValores() {
        return valor != null;
    }

    public int getValor(int nodo) {
        return valor[nodo];
    }

    public List<Integer> getPuedeIr() {
        return puedeIr;
    }

    public List<Integer> getNoPuedeIr() {
        return noPuedeIr;
    }

    public List<Integer> getCamino() {
        return camino;
    }

    public void setCamino(List<Integer> camino) {
        this.camino = camino;
    }

    public int getInicio() {
        return inicio;
    }

    public void setInicio(int inicio) {
        this.inicio = inicio;
    }

    public int getFin() {
        return fin;
    }

    public void setFin(int fin) {
        this.fin = fin;
    }
}
