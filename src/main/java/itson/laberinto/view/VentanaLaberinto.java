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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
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
    private static final int ANCHO_LATERAL = 280;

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
    private JLabel lblVelocidad;
    private Insignia lblAlgoritmo;
    private JLabel lblPaso;
    private JLabel lblContador;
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
        setSize(1320, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        initComponents();
    }

    private void initComponents() {
        txtFilas = new JTextField("8", 4);
        txtColumnas = new JTextField("12", 4);
        txtSemilla = new CampoConPista("Aleatoria");
        Tema.estilizarCampo(txtFilas);
        Tema.estilizarCampo(txtColumnas);
        Tema.estilizarCampo(txtSemilla);
        cmbEntradas = new JComboBox<>();
        Tema.estilizarCombo(cmbEntradas);

        btnGenerar = new BotonRedondeado("Generar laberinto", BotonRedondeado.SECUNDARIO);
        btnGenerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generar();
            }
        });

        btnBuscar = new BotonRedondeado("Buscar camino", BotonRedondeado.PRIMARIO);
        btnBuscar.setEnabled(false);
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscar();
            }
        });

        btnAnterior = new BotonRedondeado("", new Iconos(Iconos.ANTERIOR), BotonRedondeado.SECUNDARIO);
        btnAnterior.setToolTipText("Paso anterior");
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

        btnReproducir = new BotonRedondeado("Reproducir", new Iconos(Iconos.REPRODUCIR), BotonRedondeado.PRIMARIO);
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

        btnSiguiente = new BotonRedondeado("", new Iconos(Iconos.SIGUIENTE), BotonRedondeado.SECUNDARIO);
        btnSiguiente.setToolTipText("Paso siguiente");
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
        Tema.estilizarCombo(cmbAlgoritmo);
        cmbAlgoritmo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!controlador.getAnimacion().isEmpty()) {
                    cargarAnimacion();
                }
            }
        });

        sldVelocidad = new JSlider(1, 20, 10);
        Tema.estilizarSlider(sldVelocidad);
        lblVelocidad = new JLabel();
        lblVelocidad.setFont(Tema.fuente(Font.BOLD, 12));
        lblVelocidad.setForeground(Tema.PRIMARIO);
        sldVelocidad.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                timer.setDelay(retraso());
                actualizarVelocidad();
            }
        });

        timer = new Timer(retraso(), new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                avanzar();
            }
        });
        actualizarVelocidad();
        habilitarAnimacion(false);

        panelLaberinto = new PanelLaberinto();

        lblAlgoritmo = new Insignia();
        lblAlgoritmo.setVisible(false);
        lblPaso = new JLabel("Sin búsqueda todavía");
        lblPaso.setFont(Tema.fuente(Font.BOLD, 14));
        lblPaso.setForeground(Tema.TEXTO);
        lblContador = new JLabel(" ");
        lblContador.setFont(Tema.fuente(Font.PLAIN, 12));
        lblContador.setForeground(Tema.TEXTO_SUAVE);

        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setLineWrap(true);
        areaResultado.setWrapStyleWord(true);
        areaResultado.setFont(Tema.fuenteMono(12.5f));
        areaResultado.setForeground(Tema.TEXTO);
        areaResultado.setBackground(Tema.CONSOLA);
        areaResultado.setSelectionColor(Tema.PRIMARIO_CLARO);
        areaResultado.setMargin(new Insets(10, 12, 10, 12));

        getContentPane().setBackground(Tema.FONDO);
        setLayout(new BorderLayout());
        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearLateral(), BorderLayout.WEST);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearResultados(), BorderLayout.EAST);
    }

    private JComponent crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suavizar(g);
                g2.setPaint(new GradientPaint(0, 0, Tema.ENCABEZADO_INICIO, getWidth(), 0, Tema.ENCABEZADO_FIN));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        encabezado.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Resolución de laberintos con grafos");
        titulo.setFont(Tema.fuente(Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Proyecto U3  ·  Análisis de Algoritmos");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 13));
        subtitulo.setForeground(new Color(0xC7, 0xD2, 0xFE));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(subtitulo);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        chips.setOpaque(false);
        chips.add(new Chip(PasoAnimacion.BFS));
        chips.add(new Chip(PasoAnimacion.TOPOLOGICO));
        chips.add(new Chip(PasoAnimacion.DIJKSTRA));

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(chips, BorderLayout.EAST);
        return encabezado;
    }

    private JComponent crearLateral() {
        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(Tema.FONDO);
        lateral.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 8));

        JPanel formLaberinto = formulario();
        GridBagConstraints gc = restricciones();
        gc.gridwidth = 1;
        gc.weightx = 0.5;
        formLaberinto.add(Tema.etiqueta("Filas"), gc);
        gc.gridx = 1;
        gc.insets = new Insets(0, 10, 4, 0);
        formLaberinto.add(Tema.etiqueta("Columnas"), gc);
        gc.gridx = 0;
        gc.gridy++;
        gc.insets = new Insets(0, 0, 12, 0);
        formLaberinto.add(txtFilas, gc);
        gc.gridx = 1;
        gc.insets = new Insets(0, 10, 12, 0);
        formLaberinto.add(txtColumnas, gc);
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.gridy++;
        gc.insets = new Insets(0, 0, 4, 0);
        formLaberinto.add(Tema.etiqueta("Semilla"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 6, 0);
        formLaberinto.add(txtSemilla, gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 12, 0);
        JLabel ayuda = new JLabel("Filas y columnas entre " + MINIMO + " y " + MAXIMO);
        ayuda.setFont(Tema.fuente(Font.PLAIN, 11));
        ayuda.setForeground(Tema.TEXTO_SUAVE);
        formLaberinto.add(ayuda, gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        formLaberinto.add(btnGenerar, gc);
        lateral.add(seccion("1", "Laberinto", formLaberinto));
        lateral.add(Box.createVerticalStrut(12));

        JPanel formBusqueda = formulario();
        gc = restricciones();
        formBusqueda.add(Tema.etiqueta("Entrada"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 12, 0);
        formBusqueda.add(cmbEntradas, gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        formBusqueda.add(btnBuscar, gc);
        lateral.add(seccion("2", "Búsqueda", formBusqueda));
        lateral.add(Box.createVerticalStrut(12));

        JPanel formAnimacion = formulario();
        gc = restricciones();
        formAnimacion.add(Tema.etiqueta("Algoritmo"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 12, 0);
        formAnimacion.add(cmbAlgoritmo, gc);
        gc.gridy++;
        JPanel controles = new JPanel(new BorderLayout(8, 0));
        controles.setOpaque(false);
        controles.add(btnAnterior, BorderLayout.WEST);
        controles.add(btnReproducir, BorderLayout.CENTER);
        controles.add(btnSiguiente, BorderLayout.EAST);
        formAnimacion.add(controles, gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        JPanel filaVelocidad = new JPanel(new BorderLayout());
        filaVelocidad.setOpaque(false);
        filaVelocidad.add(Tema.etiqueta("Velocidad"), BorderLayout.WEST);
        filaVelocidad.add(lblVelocidad, BorderLayout.EAST);
        formAnimacion.add(filaVelocidad, gc);
        gc.gridy++;
        formAnimacion.add(sldVelocidad, gc);
        lateral.add(seccion("3", "Animación", formAnimacion));
        lateral.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(lateral, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Tema.estilizarScroll(scroll);
        scroll.getViewport().setBackground(Tema.FONDO);
        scroll.setPreferredSize(new Dimension(ANCHO_LATERAL, 0));
        return scroll;
    }

    private JComponent crearCentro() {
        JPanel barraPaso = new JPanel(new BorderLayout(12, 0));
        barraPaso.setOpaque(false);
        barraPaso.setBorder(BorderFactory.createEmptyBorder(0, 2, 12, 2));
        JPanel izquierda = new JPanel(new BorderLayout(10, 0));
        izquierda.setOpaque(false);
        izquierda.add(lblAlgoritmo, BorderLayout.WEST);
        izquierda.add(lblPaso, BorderLayout.CENTER);
        barraPaso.add(izquierda, BorderLayout.CENTER);
        barraPaso.add(lblContador, BorderLayout.EAST);

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.add(barraPaso, BorderLayout.NORTH);
        tarjeta.add(panelLaberinto, BorderLayout.CENTER);
        tarjeta.add(crearLeyenda(), BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Tema.FONDO);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 8));
        centro.add(tarjeta, BorderLayout.CENTER);
        return centro;
    }

    private JComponent crearResultados() {
        JLabel titulo = new JLabel("Resultados");
        titulo.setFont(Tema.fuente(Font.BOLD, 15));
        titulo.setForeground(Tema.TEXTO);
        JLabel subtitulo = new JLabel("Bitácora de cada paso y resumen final");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 12));
        subtitulo.setForeground(Tema.TEXTO_SUAVE);
        JPanel cabecera = new JPanel(new GridLayout(2, 1, 0, 2));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 2, 12, 0));
        cabecera.add(titulo);
        cabecera.add(subtitulo);

        JScrollPane scroll = new JScrollPane(areaResultado);
        Tema.estilizarScroll(scroll);
        scroll.setBorder(new Tema.BordeRedondeado(Tema.BORDE, 10, new Insets(1, 1, 1, 1)));

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Tema.FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));
        contenedor.setPreferredSize(new Dimension(400, 0));
        contenedor.add(tarjeta, BorderLayout.CENTER);
        return contenedor;
    }

    private JComponent crearLeyenda() {
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4)) {
            @Override
            public Dimension getPreferredSize() {
                Dimension normal = super.getPreferredSize();
                if (getParent() == null || getParent().getWidth() <= 0 || getComponentCount() == 0) {
                    return normal;
                }
                Insets in = getParent().getInsets();
                Insets propio = getInsets();
                int disponible = getParent().getWidth() - in.left - in.right - propio.left - propio.right;
                Dimension item = getComponent(0).getPreferredSize();
                int porFila = Math.max(1, (disponible - 8) / (item.width + 8));
                int filas = (getComponentCount() + porFila - 1) / porFila;
                return new Dimension(normal.width, propio.top + propio.bottom + filas * (item.height + 4) + 4);
            }
        };
        leyenda.setOpaque(false);
        leyenda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(12, 4, 0, 4)));
        leyenda.add(crearMuestra("Pared", PanelLaberinto.COLOR_PARED, PanelLaberinto.COLOR_PARED, false));
        leyenda.add(crearMuestra("Celda libre", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_CUADRICULA, false));
        leyenda.add(crearMuestra("Entrada", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_ENTRADA, false));
        leyenda.add(crearMuestra("Salida", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_SALIDA, false));
        leyenda.add(crearMuestra("Camino más corto", PanelLaberinto.COLOR_CAMINO_FONDO, PanelLaberinto.COLOR_CAMINO, false));
        leyenda.add(crearMuestra("Celda actual", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_ACTUAL, false));
        leyenda.add(crearMuestra("Puede ir", PanelLaberinto.COLOR_PUEDE_IR, PanelLaberinto.COLOR_PUEDE_IR, false));
        leyenda.add(crearMuestra("No puede ir", PanelLaberinto.COLOR_LIBRE, PanelLaberinto.COLOR_CUADRICULA, true));
        leyenda.add(crearMuestra("Pendiente", PanelLaberinto.COLOR_PENDIENTE, PanelLaberinto.COLOR_CUADRICULA, false));
        leyenda.add(crearMuestra("Ya procesada", PanelLaberinto.COLOR_PROCESADO, PanelLaberinto.COLOR_CUADRICULA, false));
        int ancho = 0;
        for (Component muestra : leyenda.getComponents()) {
            ancho = Math.max(ancho, muestra.getPreferredSize().width);
        }
        for (Component muestra : leyenda.getComponents()) {
            muestra.setPreferredSize(new Dimension(ancho, muestra.getPreferredSize().height));
        }
        return leyenda;
    }

    private JPanel crearMuestra(String texto, final Color relleno, final Color borde, final boolean tache) {
        JPanel muestra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        muestra.setOpaque(false);
        JComponent cuadro = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.suavizar(g);
                int t = 16;
                g2.setColor(relleno);
                g2.fillRoundRect(1, 1, t - 2, t - 2, 6, 6);
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(borde.equals(PanelLaberinto.COLOR_CUADRICULA) ? 1f : 2f));
                g2.drawRoundRect(1, 1, t - 2, t - 2, 6, 6);
                if (tache) {
                    g2.setColor(PanelLaberinto.COLOR_NO_PUEDE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(5, 5, t - 5, t - 5);
                    g2.drawLine(t - 5, 5, 5, t - 5);
                }
                g2.dispose();
            }
        };
        cuadro.setPreferredSize(new Dimension(16, 16));
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.fuente(Font.PLAIN, 12));
        etiqueta.setForeground(Tema.TEXTO_SUAVE);
        muestra.add(cuadro);
        muestra.add(etiqueta);
        return muestra;
    }

    private JPanel formulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        return panel;
    }

    private GridBagConstraints restricciones() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 4, 0);
        return gc;
    }

    private JComponent seccion(String numero, String titulo, JComponent contenido) {
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        cabecera.add(new Numero(numero));
        cabecera.add(Box.createHorizontalStrut(10));
        JLabel label = new JLabel(titulo);
        label.setFont(Tema.fuente(Font.BOLD, 15));
        label.setForeground(Tema.TEXTO);
        cabecera.add(label);

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(contenido, BorderLayout.CENTER);
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, tarjeta.getPreferredSize().height));
        return tarjeta;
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
        mostrarEstado(null, "Laberinto generado, elige una entrada y busca el camino");
        lblContador.setText("Semilla " + semilla);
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
            mostrarEstado(elegido, "No hay pasos de " + elegido + " porque BFS no encontró camino");
            lblContador.setText(" ");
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
        btnReproducir.setIcon(new Iconos(Iconos.PAUSA));
    }

    private void detener() {
        timer.stop();
        btnReproducir.setText("Reproducir");
        btnReproducir.setIcon(new Iconos(Iconos.REPRODUCIR));
    }

    private void avanzar() {
        if (indice < animacion.size() - 1) {
            indice++;
            mostrarPaso();
        }
        if (indice == animacion.size() - 1) {
            detener();
            panelLaberinto.mostrar(controlador.getLaberinto(), controlador.getCamino());
        }
    }

    private void mostrarPaso() {
        PasoAnimacion paso = animacion.get(indice);
        panelLaberinto.mostrarPaso(controlador.getLaberinto(), paso);
        mostrarEstado(paso.getAlgoritmo(), paso.getDescripcion());
        lblContador.setText("Paso " + (indice + 1) + " de " + animacion.size());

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
                    new DefaultHighlighter.DefaultHighlightPainter(PanelLaberinto.COLOR_PENDIENTE));
        } catch (BadLocationException ex) {
            System.out.println("No se pudo marcar el paso: " + ex.getMessage());
        }
        if (ultimo) {
            areaResultado.setCaretPosition(areaResultado.getDocument().getLength());
        } else {
            areaResultado.setCaretPosition(inicio);
        }
    }

    private void mostrarEstado(String algoritmo, String descripcion) {
        if (algoritmo == null) {
            lblAlgoritmo.setVisible(false);
        } else {
            lblAlgoritmo.setText(algoritmo);
            lblAlgoritmo.setColor(Tema.colorAlgoritmo(algoritmo));
            lblAlgoritmo.setVisible(true);
        }
        lblPaso.setText(descripcion);
        lblPaso.setToolTipText(descripcion);
    }

    private void habilitarAnimacion(boolean activo) {
        btnAnterior.setEnabled(activo);
        btnReproducir.setEnabled(activo);
        btnSiguiente.setEnabled(activo);
    }

    private int retraso() {
        return 1050 - sldVelocidad.getValue() * 50;
    }

    private void actualizarVelocidad() {
        lblVelocidad.setText(String.format("%.1f pasos/s", 1000.0 / retraso()));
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

    /**
     * Etiqueta con fondo de color redondeado para indicar el algoritmo activo.
     */
    private static class Insignia extends JLabel {

        private Color color = Tema.PRIMARIO;

        Insignia() {
            setFont(Tema.fuente(Font.BOLD, 12));
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        }

        void setColor(Color color) {
            this.color = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Píldora translúcida del encabezado.
     */
    private static class Chip extends JLabel {

        Chip(String texto) {
            super(texto);
            setFont(Tema.fuente(Font.BOLD, 12));
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.setColor(new Color(255, 255, 255, 60));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Círculo con el número de cada sección del panel lateral.
     */
    private static class Numero extends JLabel {

        Numero(String texto) {
            super(texto, JLabel.CENTER);
            setFont(Tema.fuente(Font.BOLD, 12));
            setForeground(Tema.PRIMARIO);
            setPreferredSize(new Dimension(24, 24));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suavizar(g);
            g2.setColor(Tema.PRIMARIO_CLARO);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Campo de texto que muestra una pista gris cuando está vacío.
     */
    private static class CampoConPista extends JTextField {

        private final String pista;

        CampoConPista(String pista) {
            super(8);
            this.pista = pista;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = Tema.suavizar(g);
                g2.setColor(Tema.BORDE_FUERTE);
                g2.setFont(getFont());
                Insets in = getInsets();
                g2.drawString(pista, in.left, in.top + g2.getFontMetrics().getAscent());
                g2.dispose();
            }
        }
    }
}
