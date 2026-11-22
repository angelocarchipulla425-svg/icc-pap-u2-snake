package icc.pap.u2.snake.juego;


import icc.pap.u2.snake.comida.Comida;
import icc.pap.u2.snake.comida.FabricaComida;
import icc.pap.u2.snake.dominio.Serpiente;
import icc.pap.u2.snake.dominio.Tablero;
import icc.pap.u2.snake.dominio.Direccion;
import icc.pap.u2.snake.dominio.Coordenada;

public class Partida {
    private EstadoPartida estado;
    private ReglasJuego reglas;
    private Tablero tablero;
    private Serpiente serpiente;
    private Comida comidaActual;
    private FabricaComida fabricaComida;
    private int puntaje;

    public Partida(Tablero tablero, EstadoPartida estadoInicial, ReglasJuego reglasIniciales, FabricaComida fabricaInicial) {
        this.tablero = tablero;
        this.estado = estadoInicial;
        this.reglas = reglasIniciales;
        this.fabricaComida = fabricaInicial;
        this.puntaje = 0;
        this.serpiente = new Serpiente(
            new Coordenada(tablero.getAncho() / 2, tablero.getAlto() / 2),
            Direccion.DERECHA
        );
        generarNuevaComida();
    }

    // Métodos delegados al patrón State
    public void iniciar() {
        estado.iniciar(this);
    }

    public void pausar() {
        estado.pausar(this);
    }

    public void reanudar() {
        estado.reanudar(this);
    }

    public void reiniciar() {
        estado.reiniciar(this);
    }

    public void actualizarLogica() {
        estado.moverSerpiente(this);
    }

    public void cambiarEstado(EstadoPartida nuevoEstado) {
        this.estado = nuevoEstado;
    }

    // Lógica de apoyo para los estados y comidas
    public void generarNuevaComida() {
        if (fabricaComida != null) {
            this.comidaActual = fabricaComida.fabricarYUbicar(tablero);
        }
    }

    public void sumarPuntaje(int puntosBase) {
        this.puntaje += reglas.obtenerPuntajeComida(puntosBase);
    }

    // Getters y Setters necesarios para State y Decorator
    public Tablero getTablero() { return tablero; }
    public Serpiente getSerpiente() { return serpiente; }
    public Comida getComidaActual() { return comidaActual; }
    public ReglasJuego getReglas() { return reglas; }
    public void setReglas(ReglasJuego reglas) { this.reglas = reglas; }
    public void setFabricaComida(FabricaComida fabricaComida) { this.fabricaComida = fabricaComida; }
    public int getPuntaje() { return puntaje; }
    public void resetearValores() {
        this.puntaje = 0;
        this.serpiente = new Serpiente(
            new Coordenada(tablero.getAncho() / 2, tablero.getAlto() / 2),
            Direccion.DERECHA
        );
        generarNuevaComida();
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public FabricaComida getFabricaComida() {
        return fabricaComida;
    }
}