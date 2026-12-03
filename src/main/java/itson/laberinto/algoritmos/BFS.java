/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package itson.laberinto.algoritmos;

import itson.laberinto.model.Arista;
import itson.laberinto.model.Laberinto;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 *
 * @author Jesús Rodrigo Villegas Argüelles - 261186
 */
public class BFS {

    private Laberinto laberinto;
    private boolean[] visitado;
    private int[] estado;
    private List<PasoAnimacion> pasos;
    private int salidaEncontrada;

    public BFS(Laberinto laberinto) {
        this.laberinto = laberinto;
        int n = laberinto.getGrafo().getNumeroNodos();
        this.visitado = new boolean[n];
        this.estado = new int[n];
        this.pasos = new ArrayList<>();
        this.salidaEncontrada = -1;
    }

    public boolean existeCamino() {
        Queue<Integer> cola = new LinkedList<>();
        for (int entrada : laberinto.getEntradas()) {
            visitado[entrada] = true;
            estado[entrada] = PasoAnimacion.PENDIENTE;
            cola.add(entrada);
        }
        registrar("Paso 0: se encolan las entradas | Cola: " + texto(cola), -1);

        int paso = 1;
        while (!cola.isEmpty()) {
            int u = cola.poll();
            estado[u] = PasoAnimacion.PROCESADO;
            if (laberinto.esSalida(u)) {
                salidaEncontrada = u;
                registrar("Paso " + paso + ": sale " + laberinto.nombre(u)
                        + ", es una salida y termina el recorrido | Cola: " + texto(cola), u);
                return true;
            }

            List<Integer> nuevos = new ArrayList<>();
            List<Integer> yaVisitados = new ArrayList<>();
            for (Arista arista : laberinto.getGrafo().getAristas(u)) {
                int v = arista.getDestino();
                if (!visitado[v]) {
                    visitado[v] = true;
                    estado[v] = PasoAnimacion.PENDIENTE;
                    cola.add(v);
                    nuevos.add(v);
                } else {
                    yaVisitados.add(v);
                }
            }

            String entran = "ninguno";
            if (!nuevos.isEmpty()) {
                entran = texto(nuevos);
            }
            PasoAnimacion p = registrar("Paso " + paso + ": sale " + laberinto.nombre(u) + ", entran " + entran
                    + " | Cola: " + texto(cola), u);
            for (int v : nuevos) {
                p.agregarPuedeIr(v);
            }
            for (int v : yaVisitados) {
                p.agregarNoPuedeIr(v);
            }
            p.marcarParedes(laberinto, u);
            paso++;
        }
        registrar("La cola se vació sin llegar a una salida", -1);
        return false;
    }

    private PasoAnimacion registrar(String texto, int actual) {
        PasoAnimacion p = new PasoAnimacion(PasoAnimacion.BFS, texto, actual, estado, null);
        pasos.add(p);
        return p;
    }

    private String texto(Iterable<Integer> nodos) {
        String resultado = "";
        for (int nodo : nodos) {
            resultado += laberinto.nombre(nodo) + " ";
        }
        if (resultado.isEmpty()) {
            return "vacía";
        }
        return resultado.trim();
    }

    public List<PasoAnimacion> getPasos() {
        return pasos;
    }

    public int getSalidaEncontrada() {
        return salidaEncontrada;
    }
}