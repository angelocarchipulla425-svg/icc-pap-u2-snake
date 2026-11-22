package icc.pap.u2.snake.state;

import icc.pap.u2.snake.juego.EstadoPartida;
import icc.pap.u2.snake.juego.Partida;

public class EstadoPreparado implements EstadoPartida {

    @Override
    public void iniciar(Partida p) {
        p.resetearValores();
        p.cambiarEstado(new EstadoJugando());    
    }

    @Override
    public void pausar(Partida p) {
    }

    @Override
    public void reanudar(Partida p) {
    }

    @Override
    public void reiniciar(Partida p) {
        p.resetearValores();
    }

    @Override
    public void moverSerpiente(Partida p) {
    }
}