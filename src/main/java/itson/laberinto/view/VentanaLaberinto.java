/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package itson.laberinto.view;

import itson.laberinto.algoritmos.PasoAnimacion;
import itson.laberinto.controller.LaberintoControlador;
import itson.laberinto.model.Laberinto;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;

/**
 *
 * @author Jesús Rodrigo Villegas Argüelles - 261186
 */
public class VentanaLaberinto extends JFrame {

    private static final int MINIMO = 2;
    private static final int MAXIMO = 40;

    private LaberintoControlador controlador;
    private PanelLaberinto panelLaberinto;
    private JTextField txtFilas;
    private JTextField txtColumnas;
    private JTextField txtSemilla;
    private JComboBox<String> cmbEntradas;
    private JComboBox<String> cmbAlgoritmo;
    private JButton btnGenerar;
    private JButton btnBuscar;
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private JSlider sldVelocidad;
    private JLabel lblPaso;
    private JTextArea areaResultado;
    private Timer timer;
    private List<PasoAnimacion> animacion;
    private int indice;

    public VentanaLaberinto(LaberintoControlador controlador) {
        this.controlador = controlador;
        this.animacion = new ArrayList<>();
        this.indice = 0;
        setTitle("Proyecto U3 - Resolución de laberinto con grafos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        txtFilas = new JTextField("8", 4);
        txtColumnas = new JTextField("12", 4);
        txtSemilla = new JTextField(8);
        cmbEntradas = new JComboBox<>();
        cmbEntradas.setPreferredSize(new Dimension(90, cmbEntradas.getPreferredSize().height));

        btnGenerar = new JButton("Generar");
        btnGenerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generar();
            }
        });

        btnBuscar = new JButton("Buscar camino");
        btnBuscar.setEnabled(false);
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscar();
            }
        });

        btnAnterior = new JButton("Anterior");
        btnAnterior.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                detener();
                if (indice > 0) {
                    indice--;
                    mostrarPaso();
                }
            }
        });

        btnReproducir = new JButton("Reproducir");
        btnReproducir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (timer.isRunning()) {
                    detener();
                } else {
                    reproducir();
                }
            }
        });

        btnSiguiente = new JButton("Siguiente");
        btnSiguiente.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                detener();
                avanzar();
            }
        });

        cmbAlgoritmo = new JComboBox<>();
        cmbAlgoritmo.addItem(PasoAnimacion.BFS);
        cmbAlgoritmo.addItem(PasoAnimacion.TOPOLOGICO);
        cmbAlgoritmo.addItem(PasoAnimacion.DIJKSTRA);
        cmbAlgoritmo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!controlador.getAnimacion().isEmpty()) {
                    cargarAnimacion();
                }
            }
        });

        sldVelocidad = new JSlider(1, 20, 10);
        sldVelocidad.setPreferredSize(new Dimension(160, sldVelocidad.getPreferredSize().height));
        sldVelocidad.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                timer.setDelay(retraso());
            }
        });

        timer = new Timer(retraso(), new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                avanzar();
            }
        });
        habilitarAnimacion(false);

        JPanel filaLaberinto = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filaLaberinto.add(new JLabel("Filas:"));
        filaLaberinto.add(txtFilas);
        filaLaberinto.add(new JLabel("Columnas:"));
        filaLaberinto.add(txtColumnas);
        filaLaberinto.add(new JLabel("Semilla:"));
        filaLaberinto.add(txtSemilla);
        filaLaberinto.add(btnGenerar);
        filaLaberinto.add(new JLabel("   Entrada:"));
        filaLaberinto.add(cmbEntradas);
        filaLaberinto.add(btnBuscar);

        JPanel filaAnimacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filaAnimacion.add(new JLabel("Mostrar:"));
        filaAnimacion.add(cmbAlgoritmo);
        filaAnimacion.add(btnAnterior);
        filaAnimacion.add(btnReproducir);
        filaAnimacion.add(btnSiguiente);
        filaAnimacion.add(new JLabel("   Velocidad:"));
        filaAnimacion.add(sldVelocidad);

        JPanel controles = new JPanel(new GridLayout(2, 1));
        controles.add(filaLaberinto);
        controles.add(filaAnimacion);

        panelLaberinto = new PanelLaberinto();

        lblPaso = new JLabel(" ");
        lblPaso.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPaso.setBorder(BorderFactory.createEmptyBorder(6, 20, 0, 10));

        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaResultado.setMargin(new Insets(6, 8, 6, 8));
        JScrollPane scroll = new JScrollPane(areaResultado);
        scroll.setPreferredSize(new Dimension(420, 0));
        scroll.setBorder(BorderFactory.createTitledBorder("Resultados"));

        JPanel leyenda = new JPanel(new GridLayout(2, 5, 4, 2));
        leyenda.setBorder(BorderFactory.createEmptyBorder(4, 14, 6, 6));
        leyenda.add(crearMuestra("Pared", PanelLaberinto.COLOR_PARED, PanelLaberinto.COLOR_PARED));
        leyenda.add(crearMuestra("Celda libre", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_CUADRICULA));
        leyenda.add(crearMuestra("Entrada", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_ENTRADA));
        leyenda.add(crearMuestra("Salida", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_SALIDA));
        leyenda.add(crearMuestra("Camino más corto", PanelLaberinto.COLOR_CAMINO_FONDO, PanelLaberinto.COLOR_CAMINO));
        leyenda.add(crearMuestra("Celda actual", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_ACTUAL));
        leyenda.add(crearMuestra("Puede ir", PanelLaberinto.COLOR_PUEDE_IR, PanelLaberinto.COLOR_CUADRICULA));
        leyenda.add(crearMuestraNoPuede());
        leyenda.add(crearMuestra("Pendiente", PanelLaberinto.COLOR_PENDIENTE, PanelLaberinto.COLOR_CUADRICULA));
        leyenda.add(crearMuestra("Ya procesada", PanelLaberinto.COLOR_PROCESADO, PanelLaberinto.COLOR_CUADRICULA));

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(lblPaso, BorderLayout.NORTH);
        centro.add(panelLaberinto, BorderLayout.CENTER);
        centro.add(leyenda, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(controles, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(scroll, BorderLayout.EAST);
    }

    private JPanel crearMuestra(String texto, Color relleno, Color borde) {
        JPanel muestra = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JPanel cuadro = new JPanel();
        cuadro.setPreferredSize(new Dimension(16, 16));
        cuadro.setBackground(relleno);
        cuadro.setBorder(BorderFactory.createLineBorder(borde, 2));
        muestra.add(cuadro);
        muestra.add(new JLabel(texto));
        return muestra;
    }

    private JPanel crearMuestraNoPuede() {
        JPanel muestra = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JPanel cuadro = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(PanelLaberinto.COLOR_NO_PUEDE);
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(3, 3, getWidth() - 4, getHeight() - 4);
                g2.drawLine(getWidth() - 4, 3, 3, getHeight() - 4);
            }
        };
        cuadro.setPreferredSize(new Dimension(16, 16));
        cuadro.setBackground(PanelLaberinto.COLOR_LIBRE);
        cuadro.setBorder(BorderFactory.createLineBorder(PanelLaberinto.COLOR_CUADRICULA, 1));
        muestra.add(cuadro);
        muestra.add(new JLabel("No puede ir"));
        return muestra;
    }

    private void generar() {
        int filas;
        int columnas;
        long semilla;
        try {
            filas = Integer.parseInt(txtFilas.getText().trim());
            columnas = Integer.parseInt(txtColumnas.getText().trim());
            String textoSemilla = txtSemilla.getText().trim();
            if (textoSemilla.isEmpty()) {
                semilla = new Random().nextInt(1000000);
            } else {
                semilla = Long.parseLong(textoSemilla);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Las filas, columnas y semilla deben ser números enteros.",
                    "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (filas < MINIMO || filas > MAXIMO || columnas < MINIMO || columnas > MAXIMO) {
            JOptionPane.showMessageDialog(this, "Las filas y columnas deben estar entre "
                    + MINIMO + " y " + MAXIMO + ".", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        detener();
        controlador.generar(filas, columnas, semilla);
        animacion = new ArrayList<>();
        habilitarAnimacion(false);
        lblPaso.setText(" ");
        actualizar();
    }

    private void buscar() {
        int indiceEntrada = cmbEntradas.getSelectedIndex();
        if (indiceEntrada < 0) {
            return;
        }
        detener();
        int entrada = controlador.getLaberinto().getEntradas().get(indiceEntrada);
        controlador.buscarCamino(entrada);
        cargarAnimacion();
    }

    private void cargarAnimacion() {
        detener();
        String elegido = (String) cmbAlgoritmo.getSelectedItem();
        animacion = new ArrayList<>();
        for (PasoAnimacion paso : controlador.getAnimacion()) {
            if (paso.getAlgoritmo().equals(elegido)) {
                animacion.add(paso);
            }
        }
        indice = 0;
        habilitarAnimacion(!animacion.isEmpty());
        if (animacion.isEmpty()) {
            lblPaso.setText("No hay pasos de " + elegido + " porque BFS no encontró camino");
            panelLaberinto.mostrar(controlador.getLaberinto(), controlador.getCamino());
            areaResultado.getHighlighter().removeAllHighlights();
            areaResultado.setText(controlador.getResultado());
            areaResultado.setCaretPosition(0);
            return;
        }
        mostrarPaso();
        reproducir();
    }

    private void reproducir() {
        if (animacion.isEmpty()) {
            return;
        }
        if (indice == animacion.size() - 1) {
            indice = 0;
            mostrarPaso();
        }
        timer.start();
        btnReproducir.setText("Pausa");
    }

    private void detener() {
        timer.stop();
        btnReproducir.setText("Reproducir");
    }

    private void avanzar() {
        if (indice < animacion.size() - 1) {
            indice++;
            mostrarPaso();
        }
        if (indice == animacion.size() - 1) {
            detener();
        }
    }

    private void mostrarPaso() {
        PasoAnimacion paso = animacion.get(indice);
        panelLaberinto.mostrarPaso(controlador.getLaberinto(), paso);
        lblPaso.setText(paso.getAlgoritmo() + ": " + paso.getDescripcion());

        String resultado = controlador.getResultado();
        String encabezado = "--- Pasos " + paso.getAlgoritmo() + " ---\n";
        int base = animacion.get(0).getInicio();
        boolean ultimo = indice == animacion.size() - 1;
        String texto = encabezado + resultado.substring(base, paso.getFin());
        if (ultimo) {
            texto += "\n" + resultado.substring(resultado.indexOf("\n--- Resultado ---"));
        }
        areaResultado.setText(texto);
        int inicio = encabezado.length() + paso.getInicio() - base;
        int fin = encabezado.length() + paso.getFin() - base;
        areaResultado.getHighlighter().removeAllHighlights();
        try {
            areaResultado.getHighlighter().addHighlight(inicio, fin,
                    new DefaultHighlighter.DefaultHighlightPainter(PanelLaberinto.COLOR_PUEDE_IR));
        } catch (BadLocationException ex) {
            System.out.println("No se pudo marcar el paso: " + ex.getMessage());
        }
        if (ultimo) {
            areaResultado.setCaretPosition(areaResultado.getDocument().getLength());
        } else {
            areaResultado.setCaretPosition(inicio);
        }
    }

    private void habilitarAnimacion(boolean activo) {
        btnAnterior.setEnabled(activo);
        btnReproducir.setEnabled(activo);
        btnSiguiente.setEnabled(activo);
    }

    private int retraso() {
        return 1050 - sldVelocidad.getValue() * 50;
    }

    private void actualizar() {
        Laberinto laberinto = controlador.getLaberinto();
        txtFilas.setText(String.valueOf(laberinto.getFilas()));
        txtColumnas.setText(String.valueOf(laberinto.getColumnas()));
        cmbEntradas.removeAllItems();
        for (int entrada : laberinto.getEntradas()) {
            cmbEntradas.addItem(laberinto.nombre(entrada));
        }
        btnBuscar.setEnabled(!laberinto.getEntradas().isEmpty());
        panelLaberinto.mostrar(laberinto, controlador.getCamino());
        areaResultado.setText(controlador.getResultado());
        areaResultado.setCaretPosition(0);
    }
}