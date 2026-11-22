package icc.pap.u2.snake.state;

import icc.pap.u2.snake.comida.Comida;
import icc.pap.u2.snake.dominio.Coordenada;
import icc.pap.u2.snake.dominio.Serpiente;
import icc.pap.u2.snake.dominio.Tablero;
import icc.pap.u2.snake.juego.EstadoPartida;
import icc.pap.u2.snake.juego.Partida;

public class EstadoJugando implements EstadoPartida {

    @Override
    public void iniciar(Partida p) {
    }

    @Override
    public void pausar(Partida p) {
        p.cambiarEstado(new EstadoPausado());
    }

    @Override
    public void reanudar(Partida p) {
    }

    @Override
    public void reiniciar(Partida p) {
        p.resetearValores();
        p.cambiarEstado(new EstadoPreparado());
    }

    @Override
    public void moverSerpiente(Partida p) {
        Serpiente serpiente = p.getSerpiente();
        Tablero tablero = p.getTablero();

        if (serpiente == null || tablero == null) {
            return;
        }

        int cantidadSegmentosAntes = serpiente.getSegmentos().size();

        serpiente.mover();
        Coordenada nuevaCabeza = serpiente.getCabeza();


        if (!tablero.esPosicionValida(nuevaCabeza.getX(), nuevaCabeza.getY())) {
            p.cambiarEstado(new EstadoTerminado());
            return;
        }

        for (int i = 1; i < serpiente.getSegmentos().size(); i++) {
            Coordenada segmentoCuerpo = serpiente.getSegmentos().get(i);
            if (nuevaCabeza.equals(segmentoCuerpo)) {
                p.cambiarEstado(new EstadoTerminado());
                return;
            }
        }

        Comida comida = p.getComidaActual();
        if (comida != null && nuevaCabeza.getX() == comida.obtenerX() && nuevaCabeza.getY() == comida.obtenerY()) {
            serpiente.crecer();
            p.sumarPuntaje(10);
            comida.aplicarEfecto(p);
            p.generarNuevaComida();
        } else if (cantidadSegmentosAntes == 0) {
            p.cambiarEstado(new EstadoTerminado());
        }
    }
}