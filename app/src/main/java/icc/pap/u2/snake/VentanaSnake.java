package icc.pap.u2.snake;

import icc.pap.u2.snake.comida.Comida;
import icc.pap.u2.snake.comida.FabricaComida;
import icc.pap.u2.snake.comida.FabricaComidaNormal;
import icc.pap.u2.snake.decorator.ReglasBase;
import icc.pap.u2.snake.dominio.Coordenada;
import icc.pap.u2.snake.dominio.Direccion;
import icc.pap.u2.snake.dominio.Serpiente;
import icc.pap.u2.snake.dominio.Tablero;
import icc.pap.u2.snake.juego.EstadoPartida;
import icc.pap.u2.snake.juego.Partida;
import icc.pap.u2.snake.juego.ReglasJuego;
import icc.pap.u2.snake.state.EstadoJugando;
import icc.pap.u2.snake.state.EstadoPausado;
import icc.pap.u2.snake.state.EstadoPreparado;
import icc.pap.u2.snake.state.EstadoTerminado;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class VentanaSnake extends JFrame {

    private static final Color BG_VENTANA = new Color(33, 43, 51);
    private static final Color BG_TARJETA = new Color(45, 58, 68);
    private static final Color BG_TABLERO = new Color(11, 20, 27);
    private static final Color LINEA_GRID = new Color(24, 38, 48);
    private static final Color VERDE_NEON = new Color(74, 232, 148);
    private static final Color AMARILLO_BTN = new Color(235, 194, 72);
    private static final Color ROJO_BTN = new Color(224, 108, 117);
    private static final Color TEXTO_SUAVE = new Color(155, 175, 190);

    private static final int ANCHO_CELDAS = 20;
    private static final int ALTO_CELDAS = 20;
    private static final int TAM_CELDA = 22;
    private static final int INTERVALO_POR_DEFECTO = 150;

    private final Partida partida;
    private final Timer gameTimer;

    private final JLabel lblPuntos;
    private final JLabel lblRecord;
    private final JLabel lblEstadoBanner;
    private final PanelTablero panelTablero;
    private final JButton btnJugar;
    private final JButton btnPausar;
    private final JButton btnReiniciar;

    private int record;

    public VentanaSnake() {
        this.record = 0;

        setTitle("SNAKE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        ReglasJuego reglasIniciales = new ReglasBase();
        this.partida = crearPartidaInicial(reglasIniciales);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG_VENTANA);
        root.setBorder(new EmptyBorder(16, 20, 14, 20));

        JLabel lblTitulo = new JLabel("SNAKE", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitulo.setForeground(VERDE_NEON);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("¡Come y crece sin chocar!", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(TEXTO_SUAVE);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel panelMarcadores = new JPanel(new GridLayout(1, 2, 12, 0));
        panelMarcadores.setBackground(BG_VENTANA);
        panelMarcadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        lblPuntos = new JLabel("0", SwingConstants.CENTER);
        lblRecord = new JLabel(String.valueOf(record), SwingConstants.CENTER);

        panelMarcadores.add(crearTarjetaMarcador("PUNTOS", lblPuntos));
        panelMarcadores.add(crearTarjetaMarcador("RÉCORD", lblRecord));

        int anchoPx = obtenerAnchoTablero() * TAM_CELDA;
        int altoPx = obtenerAltoTablero() * TAM_CELDA;
        panelTablero = new PanelTablero(anchoPx, altoPx);
        panelTablero.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblEstadoBanner = new JLabel("¡Presiona JUGAR para comenzar!", SwingConstants.CENTER);
        lblEstadoBanner.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblEstadoBanner.setForeground(VERDE_NEON);
        lblEstadoBanner.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel panelBotones = new JPanel(new GridLayout(1, 3, 10, 0));
        panelBotones.setBackground(BG_VENTANA);
        panelBotones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        btnJugar = crearBoton("▶ JUGAR", VERDE_NEON, new Color(18, 35, 26));
        btnPausar = crearBoton("❚❚ PAUSAR", AMARILLO_BTN, new Color(40, 32, 10));
        btnReiniciar = crearBoton("↻ REINICIAR", ROJO_BTN, new Color(45, 16, 20));

        btnJugar.addActionListener(e -> accionJugar());
        btnPausar.addActionListener(e -> accionPausar());
        btnReiniciar.addActionListener(e -> accionReiniciar());

        panelBotones.add(btnJugar);
        panelBotones.add(btnPausar);
        panelBotones.add(btnReiniciar);

        JLabel lblControles = new JLabel("Controles: ↑ ↓ ← →  |  WASD  |  P: Pausa", SwingConstants.CENTER);
        lblControles.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblControles.setForeground(TEXTO_SUAVE);
        lblControles.setAlignmentX(Component.CENTER_ALIGNMENT);

        root.add(lblTitulo);
        root.add(Box.createVerticalStrut(2));
        root.add(lblSubtitulo);
        root.add(Box.createVerticalStrut(12));
        root.add(panelMarcadores);
        root.add(Box.createVerticalStrut(12));
        root.add(panelTablero);
        root.add(Box.createVerticalStrut(10));
        root.add(lblEstadoBanner);
        root.add(Box.createVerticalStrut(10));
        root.add(panelBotones);
        root.add(Box.createVerticalStrut(8));
        root.add(lblControles);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);

        int intervaloInicial = obtenerIntervaloActual();
        gameTimer = new Timer(intervaloInicial, e -> tickJuego());

        configurarTeclado();
        sincronizarUI();
    }

    private Partida crearPartidaInicial(ReglasJuego reglas) {
        Tablero tablero = new Tablero(ANCHO_CELDAS, ALTO_CELDAS);
        EstadoPartida estadoInicial = new EstadoPreparado();
        FabricaComida fabricaInicial = new FabricaComidaNormal();
        return new Partida(tablero, estadoInicial, reglas, fabricaInicial);
    }

    private void accionJugar() {
        EstadoPartida estadoActual = partida.getEstado();
        if (estadoActual instanceof EstadoPausado) {
            partida.reanudar();
        } else {
            partida.iniciar();
        }
        actualizarIntervaloTimer();
        gameTimer.start();
        sincronizarUI();
        panelTablero.requestFocusInWindow();
    }

    private void accionPausar() {
        partida.pausar();
        gameTimer.stop();
        sincronizarUI();
        panelTablero.requestFocusInWindow();
    }

    private void accionReiniciar() {
        gameTimer.stop();
        partida.reiniciar();
        actualizarIntervaloTimer();
        sincronizarUI();
        panelTablero.requestFocusInWindow();
    }

    private void tickJuego() {
        EstadoPartida estadoActual = partida.getEstado();
        if (!(estadoActual instanceof EstadoJugando)) {
            gameTimer.stop();
            sincronizarUI();
            return;
        }

        partida.actualizarLogica();

        int puntosActuales = obtenerPuntajeActual();
        if (puntosActuales > record) {
            record = puntosActuales;
        }

        actualizarIntervaloTimer();
        sincronizarUI();

        if (partida.getEstado() instanceof EstadoTerminado) {
            gameTimer.stop();
        }
    }

    private void actualizarIntervaloTimer() {
        int nuevoIntervalo = Math.max(30, obtenerIntervaloActual());
        if (gameTimer.getDelay() != nuevoIntervalo) {
            gameTimer.setDelay(nuevoIntervalo);
        }
    }

    private void sincronizarUI() {
        lblPuntos.setText(String.valueOf(obtenerPuntajeActual()));
        lblRecord.setText(String.valueOf(record));

        EstadoPartida estadoActual = partida.getEstado();
        if (estadoActual instanceof EstadoJugando) {
            lblEstadoBanner.setText("¡En juego! Evita chocar");
            lblEstadoBanner.setForeground(VERDE_NEON);
            btnJugar.setText("▶ JUGAR");
            btnJugar.setEnabled(false);
            btnPausar.setEnabled(true);
        } else if (estadoActual instanceof EstadoPausado) {
            lblEstadoBanner.setText("Juego en pausa");
            lblEstadoBanner.setForeground(AMARILLO_BTN);
            btnJugar.setText("▶ REANUDAR");
            btnJugar.setEnabled(true);
            btnPausar.setEnabled(false);
        } else if (estadoActual instanceof EstadoTerminado) {
            lblEstadoBanner.setText("¡Juego terminado! Presiona REINICIAR");
            lblEstadoBanner.setForeground(ROJO_BTN);
            btnJugar.setText("▶ JUGAR");
            btnJugar.setEnabled(false);
            btnPausar.setEnabled(false);
        } else if (estadoActual instanceof EstadoPreparado) {
            lblEstadoBanner.setText("¡Presiona JUGAR para comenzar!");
            lblEstadoBanner.setForeground(VERDE_NEON);
            btnJugar.setText("▶ JUGAR");
            btnJugar.setEnabled(true);
            btnPausar.setEnabled(false);
        }

        panelTablero.repaint();
    }

    private void configurarTeclado() {
        KeyAdapter listener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                Serpiente serpiente = partida.getSerpiente();
                int codigo = e.getKeyCode();

                if (serpiente != null) {
                    if (codigo == KeyEvent.VK_UP || codigo == KeyEvent.VK_W) {
                        serpiente.cambiarDireccion(Direccion.ARRIBA);
                    } else if (codigo == KeyEvent.VK_DOWN || codigo == KeyEvent.VK_S) {
                        serpiente.cambiarDireccion(Direccion.ABAJO);
                    } else if (codigo == KeyEvent.VK_LEFT || codigo == KeyEvent.VK_A) {
                        serpiente.cambiarDireccion(Direccion.IZQUIERDA);
                    } else if (codigo == KeyEvent.VK_RIGHT || codigo == KeyEvent.VK_D) {
                        serpiente.cambiarDireccion(Direccion.DERECHA);
                    }
                }

                if (codigo == KeyEvent.VK_P) {
                    EstadoPartida estadoActual = partida.getEstado();
                    if (estadoActual instanceof EstadoJugando) {
                        accionPausar();
                    } else if (estadoActual instanceof EstadoPausado) {
                        accionJugar();
                    }
                }
            }
        };
        addKeyListener(listener);
        panelTablero.addKeyListener(listener);
        panelTablero.setFocusable(true);
    }

    private int obtenerPuntajeActual() {
        return partida.getPuntaje();
    }

    private int obtenerIntervaloActual() {
        ReglasJuego reglas = partida.getReglas();
        if (reglas != null) {
            return reglas.obtenerIntervaloMovimiento();
        }
        return INTERVALO_POR_DEFECTO;
    }

    private int obtenerAnchoTablero() {
        Tablero tablero = partida.getTablero();
        if (tablero != null) {
            return tablero.getAncho();
        }
        return ANCHO_CELDAS;
    }

    private int obtenerAltoTablero() {
        Tablero tablero = partida.getTablero();
        if (tablero != null) {
            return tablero.getAlto();
        }
        return ALTO_CELDAS;
    }

    private JPanel crearTarjetaMarcador(String titulo, JLabel lblValor) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(BG_TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(68, 86, 101), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitulo.setForeground(TEXTO_SUAVE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblValor.setForeground(VERDE_NEON);
        lblValor.setAlignmentX(Component.CENTER_ALIGNMENT);

        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createVerticalStrut(2));
        tarjeta.add(lblValor);
        return tarjeta;
    }

    private JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(fondo);
        btn.setForeground(textoColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private class PanelTablero extends JPanel {
        PanelTablero(int anchoPx, int altoPx) {
            setPreferredSize(new Dimension(anchoPx, altoPx));
            setMaximumSize(new Dimension(anchoPx, altoPx));
            setBackground(BG_TABLERO);
            setBorder(new LineBorder(new Color(62, 80, 95), 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(LINEA_GRID);
            for (int x = 0; x <= w; x += TAM_CELDA) {
                g2.drawLine(x, 0, x, h);
            }
            for (int y = 0; y <= h; y += TAM_CELDA) {
                g2.drawLine(0, y, w, y);
            }

            Comida comida = partida.getComidaActual();
            if (comida != null) {
                int cx = comida.obtenerX() * TAM_CELDA;
                int cy = comida.obtenerY() * TAM_CELDA;
                g2.setColor(ROJO_BTN);
                g2.fillOval(cx + 4, cy + 4, TAM_CELDA - 8, TAM_CELDA - 8);
            }

            Serpiente serpiente = partida.getSerpiente();
            if (serpiente != null) {
                List<Coordenada> segmentos = serpiente.getSegmentos();
                for (int i = 0; i < segmentos.size(); i++) {
                    Coordenada seg = segmentos.get(i);
                    int sx = seg.getX() * TAM_CELDA;
                    int sy = seg.getY() * TAM_CELDA;
                    if (i == 0) {
                        g2.setColor(VERDE_NEON.brighter());
                    } else {
                        g2.setColor(VERDE_NEON);
                    }
                    g2.fillRoundRect(sx + 2, sy + 2, TAM_CELDA - 4, TAM_CELDA - 4, 6, 6);
                }
            }

            g2.dispose();
        }
    }
}