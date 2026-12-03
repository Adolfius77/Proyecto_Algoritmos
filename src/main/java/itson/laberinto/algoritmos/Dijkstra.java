/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package itson.laberinto.algoritmos;

import itson.laberinto.model.Arista;
import itson.laberinto.model.Laberinto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 *
 * @author Jesús Rodrigo Villegas Argüelles - 261186
 */
public class Dijkstra {

    private static final int INFINITO = Integer.MAX_VALUE;

    private Laberinto laberinto;
    private int[] distancia;
    private int[] anterior;
    private boolean[] visitado;
    private int[] estado;
    private List<PasoAnimacion> pasos;
    private int salidaMasCercana;

    public Dijkstra(Laberinto laberinto) {
        this.laberinto = laberinto;
        int n = laberinto.getGrafo().getNumeroNodos();
        this.distancia = new int[n];
        this.anterior = new int[n];
        this.visitado = new boolean[n];
        this.estado = new int[n];
        this.pasos = new ArrayList<>();
        this.salidaMasCercana = -1;
    }

    public List<Integer> caminoMasCorto(int origen) {
        for (int i = 0; i < distancia.length; i++) {
            distancia[i] = INFINITO;
            anterior[i] = -1;
        }
        distancia[origen] = 0;
        estado[origen] = PasoAnimacion.PENDIENTE;

        PriorityQueue<NodoDistancia> cola = new PriorityQueue<>();
        cola.add(new NodoDistancia(origen, 0));
        registrar("Paso 0: d" + laberinto.nombre(origen) + " = 0, los demás en infinito | Cola: " + texto(cola), origen);

        int paso = 1;
        while (!cola.isEmpty()) {
            NodoDistancia actual = cola.poll();
            int u = actual.getNodo();
            if (visitado[u]) {
                continue;
            }
            visitado[u] = true;
            estado[u] = PasoAnimacion.PROCESADO;

            if (laberinto.esSalida(u)) {
                salidaMasCercana = u;
                registrar("Paso " + paso + ": sale " + laberinto.nombre(u) + " d=" + distancia[u]
                        + ", es salida y termina | Cola: " + texto(cola), u);
                break;
            }

            List<Integer> actualizados = new ArrayList<>();
            List<Integer> rechazados = new ArrayList<>();
            String relajaciones = "";
            for (Arista arista : laberinto.getGrafo().getAristas(u)) {
                int v = arista.getDestino();
                if (visitado[v]) {
                    rechazados.add(v);
                    continue;
                }
                int nueva = distancia[u] + arista.getPeso();
                String antes = "infinito";
                if (distancia[v] != INFINITO) {
                    antes = String.valueOf(distancia[v]);
                }
                relajaciones += laberinto.nombre(v) + ": " + distancia[u] + "+" + arista.getPeso() + "=" + nueva;
                if (nueva < distancia[v]) {
                    distancia[v] = nueva;
                    anterior[v] = u;
                    estado[v] = PasoAnimacion.PENDIENTE;
                    cola.add(new NodoDistancia(v, nueva));
                    actualizados.add(v);
                    relajaciones += " < " + antes + ", se actualiza; ";
                } else {
                    rechazados.add(v);
                    relajaciones += " >= " + antes + ", no cambia; ";
                }
            }
            if (relajaciones.isEmpty()) {
                relajaciones = "sin vecinos pendientes";
            } else {
                relajaciones = relajaciones.substring(0, relajaciones.length() - 2);
            }
            PasoAnimacion p = registrar("Paso " + paso + ": sale " + laberinto.nombre(u) + " d=" + distancia[u]
                    + " | " + relajaciones.trim() + " | Cola: " + texto(cola), u);
            for (int v : actualizados) {
                p.agregarPuedeIr(v);
            }
            for (int v : rechazados) {
                p.agregarNoPuedeIr(v);
            }
            p.marcarParedes(laberinto, u);
            paso++;
        }

        List<Integer> camino = new ArrayList<>();
        if (salidaMasCercana == -1) {
            return camino;
        }
        int nodo = salidaMasCercana;
        while (nodo != -1) {
            camino.add(0, nodo);
            nodo = anterior[nodo];
        }

        for (int i = 1; i < camino.size(); i++) {
            List<Integer> parcial = new ArrayList<>(camino.subList(0, i + 1));
            String texto = "Camino: " + unir(parcial);
            if (i == camino.size() - 1) {
                texto += ", costo " + distancia[salidaMasCercana];
            }
            PasoAnimacion p = registrar(texto, camino.get(i));
            p.setCamino(parcial);
        }
        return camino;
    }

    private PasoAnimacion registrar(String texto, int actual) {
        PasoAnimacion p = new PasoAnimacion(PasoAnimacion.DIJKSTRA, texto, actual, estado, distancia);
        pasos.add(p);
        return p;
    }

    private String unir(List<Integer> nodos) {
        String texto = "";
        for (int i = 0; i < nodos.size(); i++) {
            if (i > 0) {
                texto += " -> ";
            }
            texto += laberinto.nombre(nodos.get(i));
        }
        return texto;
    }

    private String texto(PriorityQueue<NodoDistancia> cola) {
        List<NodoDistancia> ordenados = new ArrayList<>(cola);
        Collections.sort(ordenados);
        String resultado = "";
        for (NodoDistancia nd : ordenados) {
            if (!visitado[nd.getNodo()]) {
                resultado += laberinto.nombre(nd.getNodo()) + ":" + nd.getDistancia() + " ";
            }
        }
        if (resultado.isEmpty()) {
            return "vacía";
        }
        return resultado.trim();
    }

    public List<PasoAnimacion> getPasos() {
        return pasos;
    }

    public int getDistancia(int nodo) {
        return distancia[nodo];
    }

    public int getSalidaMasCercana() {
        return salidaMasCercana;
    }
}