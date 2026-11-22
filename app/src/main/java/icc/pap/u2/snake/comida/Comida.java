package icc.pap.u2.snake.comida;

import icc.pap.u2.snake.juego.Partida;

public abstract class Comida {
    protected int x;
    protected int y;

    public Comida(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract void aplicarEfecto(Partida partida);

    public int obtenerX() {
        return x;
    }

    public int obtenerY() {
        return y;
    }
}