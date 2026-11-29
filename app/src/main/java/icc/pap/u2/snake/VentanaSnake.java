package icc.pap.u2.snake;

import icc.pap.u2.snake.comida.*;
import icc.pap.u2.snake.decorator.ReglasBase;
import icc.pap.u2.snake.dominio.*;
import icc.pap.u2.snake.juego.*;
import icc.pap.u2.snake.state.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

public class VentanaSnake extends JFrame {

    private static final Color BG_VENTANA = new Color(33, 43, 51);
    private static final Color BG_BARRA = new Color(24, 32, 39);
    private static final Color BG_TARJETA = new Color(45, 58, 68);
    private static final Color BG_TABLERO = new Color(11, 20, 27);
    private static final Color VERDE = new Color(74, 232, 148);
    private static final Color AMARILLO = new Color(235, 194, 72);
    private static final Color ROJO = new Color(224, 108, 117);
    private static final Color AZUL = new Color(66, 165, 245);
    private static final Color NARANJA = new Color(255, 152, 0);
    private static final Color TEXTO_SUAVE = new Color(155, 175, 190);

    private static final int CELDAS = 20, TAM = 22, TICK_MS = 100;
    private enum TipoPowerUp { VELOCIDAD, X2 }

    private final Partida partida;
    private final Timer timer;
    private final Random rnd = new Random();
    private final JLabel lblPuntos = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblRecord = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblPowerUp = new JLabel("--", SwingConstants.CENTER);
    private final JLabel lblBanner = new JLabel("¡Presiona JUGAR para comenzar!", SwingConstants.CENTER);
    private final PanelTablero tablero = new PanelTablero();
    private final JButton btnJugar = crearBoton("▶ JUGAR", VERDE, new Color(18, 35, 26));
    private final JButton btnPausar = crearBoton("❚❚ PAUSAR", AMARILLO, new Color(40, 32, 10));
    private final JButton btnReiniciar = crearBoton("↻ REINICIAR", ROJO, new Color(45, 16, 20));

    private Direccion dir = Direccion.DERECHA;
    private int record, puntajeExtra, ultimoBase, ticksMov, ticksSpawn, ticksVida, ticksEfecto;
    private Coordenada posPowerUp;
    private TipoPowerUp tipoTablero, activo;
    private Point puntoArrastre;

    public VentanaSnake() {
        setTitle("SNAKE");
        setUndecorated(true); // Permite barra superior oscura personalizada
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        Image iconoSerpiente = crearIconoSerpiente(32);
        setIconImage(iconoSerpiente);

        partida = new Partida(new Tablero(CELDAS, CELDAS), new EstadoPreparado(), new ReglasBase(), new FabricaComidaNormal());
        ultimoBase = partida.getPuntaje();

        JPanel marcadores = new JPanel(new GridLayout(1, 3, 10, 0));
        marcadores.setBackground(BG_VENTANA);
        marcadores.add(tarjeta("PUNTOS", lblPuntos, VERDE));
        marcadores.add(tarjeta("RÉCORD", lblRecord, VERDE));
        marcadores.add(tarjeta("POWER-UP", lblPowerUp, TEXTO_SUAVE));

        JPanel botones = new JPanel(new GridLayout(1, 3, 10, 0));
        botones.setBackground(BG_VENTANA);
        botones.add(btnJugar);
        botones.add(btnPausar);
        botones.add(btnReiniciar);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(BG_VENTANA);
        contenido.setBorder(new EmptyBorder(12, 20, 14, 20));

        JLabel titulo = new JLabel("SNAKE", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(VERDE);
        for (Component c : new Component[]{titulo, marcadores, tablero, lblBanner, botones}) {
            if (c instanceof JComponent jc) jc.setAlignmentX(CENTER_ALIGNMENT);
            contenido.add(c);
            contenido.add(Box.createVerticalStrut(10));
        }

        JPanel ventanaCompleta = new JPanel(new BorderLayout());
        ventanaCompleta.setBackground(BG_VENTANA);
        ventanaCompleta.setBorder(new LineBorder(new Color(62, 80, 95), 1));
        ventanaCompleta.add(crearBarraTitulo(iconoSerpiente), BorderLayout.NORTH);
        ventanaCompleta.add(contenido, BorderLayout.CENTER);

        btnJugar.addActionListener(e -> jugar());
        btnPausar.addActionListener(e -> pausar());
        btnReiniciar.addActionListener(e -> reiniciar());
        timer = new Timer(TICK_MS, e -> tick());

        configurarTeclas();
        setContentPane(ventanaCompleta);
        pack();
        setLocationRelativeTo(null);
        actualizarUI();
    }

    private JPanel crearBarraTitulo(Image icono) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(BG_BARRA);
        barra.setPreferredSize(new Dimension(0, 32));
        barra.setBorder(new EmptyBorder(0, 10, 0, 6));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        izq.setOpaque(false);
        JLabel lblIcono = new JLabel(new ImageIcon(icono.getScaledInstance(18, 18, Image.SCALE_SMOOTH)));
        JLabel lblTitulo = new JLabel("SNAKE");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitulo.setForeground(TEXTO_SUAVE);
        izq.add(lblIcono);
        izq.add(lblTitulo);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
        der.setOpaque(false);
        JButton btnMin = botonVentana("—", TEXTO_SUAVE, new Color(45, 58, 68));
        JButton btnCerrar = botonVentana("✕", TEXTO_SUAVE, ROJO);
        btnMin.addActionListener(e -> setState(Frame.ICONIFIED));
        btnCerrar.addActionListener(e -> dispose());
        der.add(btnMin);
        der.add(btnCerrar);

        MouseAdapter drag = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { puntoArrastre = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                if (puntoArrastre != null) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - puntoArrastre.x, loc.y + e.getY() - puntoArrastre.y);
                }
            }
        };
        barra.addMouseListener(drag);
        barra.addMouseMotionListener(drag);

        barra.add(izq, BorderLayout.WEST);
        barra.add(der, BorderLayout.EAST);
        return barra;
    }

    private JButton botonVentana(String texto, Color fgNormal, Color bgHover) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setForeground(fgNormal);
        b.setBackground(BG_BARRA);
        b.setBorder(new EmptyBorder(3, 8, 3, 8));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                b.setBackground(bgHover);
                b.setForeground(Color.WHITE);
            }
            @Override public void mouseExited(MouseEvent e) {
                b.setBackground(BG_BARRA);
                b.setForeground(fgNormal);
            }
        });
        return b;
    }

    private Image crearIconoSerpiente(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cuerpo curvo de la serpiente
        g2.setStroke(new BasicStroke(size * 0.22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(VERDE);
        g2.drawArc(size / 6, size / 2, (int) (size * 0.55), (int) (size * 0.35), 180, 180);
        g2.drawLine((int) (size * 0.16), (int) (size * 0.68), (int) (size * 0.28), (int) (size * 0.35));

        // Cabeza de la serpiente
        int hx = (int) (size * 0.22), hy = (int) (size * 0.16), hw = (int) (size * 0.52), hh = (int) (size * 0.34);
        g2.setColor(VERDE.brighter());
        g2.fillRoundRect(hx, hy, hw, hh, 10, 10);

        // Lengua roja pequeña
        g2.setColor(ROJO);
        g2.setStroke(new BasicStroke(Math.max(1.5f, size * 0.05f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(hx + hw, hy + hh / 2, hx + hw + size / 8, hy + hh / 2);

        // Ojos
        int eye = Math.max(4, size / 7);
        g2.setColor(Color.WHITE);
        g2.fillOval(hx + hw / 2, hy + 2, eye, eye);
        g2.fillOval(hx + hw / 2, hy + hh - eye - 2, eye, eye);

        g2.setColor(BG_TABLERO);
        int pup = Math.max(2, eye / 2);
        g2.fillOval(hx + hw / 2 + 2, hy + 3, pup, pup);
        g2.fillOval(hx + hw / 2 + 2, hy + hh - eye - 1, pup, pup);

        g2.dispose();
        return img;
    }

    private void jugar() {
        if (partida.getEstado() instanceof EstadoPausado) partida.reanudar();
        else { partida.iniciar(); resetPowerUps(); }
        timer.start();
        actualizarUI();
        tablero.requestFocusInWindow();
    }

    private void pausar() { partida.pausar(); timer.stop(); actualizarUI(); }

    private void reiniciar() { timer.stop(); partida.reiniciar(); resetPowerUps(); actualizarUI(); }

    private void resetPowerUps() {
        dir = Direccion.DERECHA;
        puntajeExtra = ultimoBase = ticksMov = ticksSpawn = ticksVida = ticksEfecto = 0;
        posPowerUp = null;
        tipoTablero = activo = null;
    }

    private void tick() {
        if (!(partida.getEstado() instanceof EstadoJugando)) { timer.stop(); actualizarUI(); return; }

        if (activo != null && --ticksEfecto <= 0) activo = null;
        if (posPowerUp != null && --ticksVida <= 0) { posPowerUp = null; tipoTablero = null; }

        int paso = (activo == TipoPowerUp.VELOCIDAD) ? 1 : 2;
        if (++ticksMov >= paso) {
            ticksMov = 0;
            partida.actualizarLogica();

            int base = partida.getPuntaje();
            if (base > ultimoBase && activo == TipoPowerUp.X2) puntajeExtra += (base - ultimoBase);
            ultimoBase = base;

            Serpiente s = partida.getSerpiente();
            if (s != null && posPowerUp != null && s.getCabeza().equals(posPowerUp)) {
                activo = tipoTablero;
                ticksEfecto = 70; // 7.0s (70 * 100ms)
                posPowerUp = null;
                tipoTablero = null;
            }
        }

        if (posPowerUp == null && ++ticksSpawn >= 70) {
            ticksSpawn = 0;
            posPowerUp = celdaLibre();
            if (posPowerUp != null) { tipoTablero = rnd.nextBoolean() ? TipoPowerUp.VELOCIDAD : TipoPowerUp.X2; ticksVida = 100; }
        }

        int total = partida.getPuntaje() + puntajeExtra;
        if (total > record) record = total;
        if (partida.getEstado() instanceof EstadoTerminado) timer.stop();
        actualizarUI();
    }

    private Coordenada celdaLibre() {
        Comida c = partida.getComidaActual();
        Serpiente s = partida.getSerpiente();
        for (int i = 0; i < 60; i++) {
            Coordenada p = new Coordenada(rnd.nextInt(CELDAS), rnd.nextInt(CELDAS));
            boolean enComida = c != null && c.obtenerX() == p.getX() && c.obtenerY() == p.getY();
            boolean enSnake = s != null && s.colisionaCon(p);
            if (!enComida && !enSnake) return p;
        }
        return null;
    }

    private void actualizarUI() {
        lblPuntos.setText(String.valueOf(partida.getPuntaje() + puntajeExtra));
        lblRecord.setText(String.valueOf(record));

        if (activo == null) { lblPowerUp.setText("--"); lblPowerUp.setForeground(TEXTO_SUAVE); }
        else {
            String t = String.format("%.1fs", ticksEfecto * (TICK_MS / 1000.0));
            lblPowerUp.setText((activo == TipoPowerUp.VELOCIDAD ? "VEL " : "x2 ") + t);
            lblPowerUp.setForeground(activo == TipoPowerUp.VELOCIDAD ? AZUL : NARANJA);
        }

        EstadoPartida e = partida.getEstado();
        boolean jugando = e instanceof EstadoJugando, pausado = e instanceof EstadoPausado;
        btnJugar.setText(pausado ? "▶ REANUDAR" : "▶ JUGAR");
        btnJugar.setEnabled(!jugando && !(e instanceof EstadoTerminado));
        btnPausar.setEnabled(jugando);
        lblBanner.setText(jugando ? "¡En juego!" : pausado ? "En pausa" : (e instanceof EstadoTerminado ? "¡Juego terminado!" : "¡Presiona JUGAR!"));
        lblBanner.setForeground(jugando ? VERDE : pausado ? AMARILLO : (e instanceof EstadoTerminado ? ROJO : VERDE));
        tablero.repaint();
    }

    private void configurarTeclas() {
        KeyAdapter ka = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                Direccion nueva = switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP, KeyEvent.VK_W -> Direccion.ARRIBA;
                    case KeyEvent.VK_DOWN, KeyEvent.VK_S -> Direccion.ABAJO;
                    case KeyEvent.VK_LEFT, KeyEvent.VK_A -> Direccion.IZQUIERDA;
                    case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> Direccion.DERECHA;
                    default -> null;
                };
                if (nueva != null && partida.getSerpiente() != null && partida.getSerpiente().cambiarDireccion(nueva)) dir = nueva;
                if (e.getKeyCode() == KeyEvent.VK_P) {
                    if (partida.getEstado() instanceof EstadoJugando) pausar();
                    else if (partida.getEstado() instanceof EstadoPausado) jugar();
                }
            }
        };
        addKeyListener(ka);
        tablero.addKeyListener(ka);
        tablero.setFocusable(true);
    }

    private JPanel tarjeta(String titulo, JLabel val, Color color) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_TARJETA);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(68, 86, 101), 1, true), new EmptyBorder(6, 8, 6, 8)));
        JLabel t = new JLabel(titulo, SwingConstants.CENTER);
        t.setFont(new Font("SansSerif", Font.BOLD, 10));
        t.setForeground(TEXTO_SUAVE);
        t.setAlignmentX(CENTER_ALIGNMENT);
        val.setFont(new Font("SansSerif", Font.BOLD, 17));
        val.setForeground(color);
        val.setAlignmentX(CENTER_ALIGNMENT);
        p.add(t); p.add(val);
        return p;
    }

    private JButton crearBoton(String txt, Color bg, Color fg) {
        JButton b = new JButton(txt);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private class PanelTablero extends JPanel {
        PanelTablero() {
            Dimension d = new Dimension(CELDAS * TAM, CELDAS * TAM);
            setPreferredSize(d); setMaximumSize(d);
            setBackground(BG_TABLERO);
            setBorder(new LineBorder(new Color(62, 80, 95), 1));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(24, 38, 48));
            for (int i = 0; i <= CELDAS * TAM; i += TAM) { g2.drawLine(i, 0, i, CELDAS * TAM); g2.drawLine(0, i, CELDAS * TAM, i); }

            Comida c = partida.getComidaActual();
            if (c != null) { g2.setColor(ROJO); g2.fillOval(c.obtenerX() * TAM + 4, c.obtenerY() * TAM + 4, TAM - 8, TAM - 8); }

            if (posPowerUp != null && tipoTablero != null) {
                Color col = (tipoTablero == TipoPowerUp.VELOCIDAD) ? AZUL : NARANJA;
                g2.setColor(col);
                g2.fillOval(posPowerUp.getX() * TAM + 3, posPowerUp.getY() * TAM + 3, TAM - 6, TAM - 6);
            }

            Serpiente s = partida.getSerpiente();
            if (s != null) {
                List<Coordenada> segs = s.getSegmentos();
                boolean fin = partida.getEstado() instanceof EstadoTerminado;
                for (int i = 0; i < segs.size(); i++) {
                    int x = segs.get(i).getX() * TAM, y = segs.get(i).getY() * TAM;
                    g2.setColor(i == 0 ? VERDE.brighter() : VERDE);
                    g2.fillRoundRect(x + 2, y + 2, TAM - 4, TAM - 4, 6, 6);
                    if (i == 0) dibujarOjos(g2, x, y, fin);
                }
            }
            g2.dispose();
        }

        private void dibujarOjos(Graphics2D g2, int x, int y, boolean fin) {
            int o = 5, p = 2;
            int x1 = (dir == Direccion.DERECHA) ? x + TAM - 9 : x + 4;
            int y1 = (dir == Direccion.ABAJO) ? y + TAM - 9 : y + 4;
            int x2 = (dir == Direccion.IZQUIERDA) ? x + 4 : x + TAM - 9;
            int y2 = (dir == Direccion.ARRIBA) ? y + 4 : y + TAM - 9;

            if (fin) {
                g2.setColor(BG_TABLERO);
                g2.setStroke(new BasicStroke(1.5f));
                for (int[] xy : new int[][]{{x1, y1}, {x2, y2}}) {
                    g2.drawLine(xy[0], xy[1], xy[0] + o, xy[1] + o);
                    g2.drawLine(xy[0] + o, xy[1], xy[0], xy[1] + o);
                }
                return;
            }
            g2.setColor(Color.WHITE);
            g2.fillOval(x1, y1, o, o);
            g2.fillOval(x2, y2, o, o);
            g2.setColor(BG_TABLERO);
            int dx = (dir == Direccion.DERECHA) ? 1 : (dir == Direccion.IZQUIERDA ? -1 : 0);
            int dy = (dir == Direccion.ABAJO) ? 1 : (dir == Direccion.ARRIBA ? -1 : 0);
            g2.fillOval(x1 + 1 + dx, y1 + 1 + dy, p, p);
            g2.fillOval(x2 + 1 + dx, y2 + 1 + dy, p, p);
        }
    }
}