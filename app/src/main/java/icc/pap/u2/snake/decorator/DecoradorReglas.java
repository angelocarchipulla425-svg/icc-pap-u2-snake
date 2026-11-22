package icc.pap.u2.snake.decorator;

import icc.pap.u2.snake.juego.ReglasJuego;

public abstract class DecoradorReglas implements ReglasJuego {
    protected ReglasJuego reglasDecoradas;

    public DecoradorReglas(ReglasJuego reglasDecoradas) {
        this.reglasDecoradas = reglasDecoradas;
    }

    @Override
    public int obtenerPuntajeComida(int puntosBase) {
        return reglasDecoradas.obtenerPuntajeComida(puntosBase);
    }

    @Override
    public int obtenerIntervaloMovimiento() {
        return reglasDecoradas.obtenerIntervaloMovimiento();
    }
}