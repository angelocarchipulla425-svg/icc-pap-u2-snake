package icc.pap.u2.snake.decorator;


import icc.pap.u2.snake.juego.ReglasJuego;

public class ReglasBase implements ReglasJuego {
    private int intervaloBase;

    public ReglasBase() {
        this.intervaloBase = 150;
    }

    public ReglasBase(int intervaloBase) {
        this.intervaloBase = intervaloBase;
    }

    @Override
    public int obtenerPuntajeComida(int puntosBase) {
        return puntosBase;
    }

    @Override
    public int obtenerIntervaloMovimiento() {
        return intervaloBase;
    }
}