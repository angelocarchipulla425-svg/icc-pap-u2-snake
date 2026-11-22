package icc.pap.u2.snake.state;

import icc.pap.u2.snake.juego.EstadoPartida;
import icc.pap.u2.snake.juego.Partida;

public class EstadoPausado implements EstadoPartida {

    @Override
    public void iniciar(Partida p) {
        
    }

    @Override
    public void pausar(Partida p) {
        
    }

    @Override
    public void reanudar(Partida p) {
        p.cambiarEstado(new EstadoJugando());
    }

    @Override
    public void reiniciar(Partida p) {
        p.resetearValores();
        p.cambiarEstado(new EstadoPausado());
    }

    @Override
    public void moverSerpiente(Partida p) {
    }
}