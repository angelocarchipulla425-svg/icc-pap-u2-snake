package icc.pap.u2.snake.juego;

public interface EstadoPartida {
    void iniciar(Partida p);
    void pausar(Partida p);
    void reanudar(Partida p);
    void reiniciar(Partida p);
    void moverSerpiente(Partida p);
}