package icc.pap.u2.snake.decorator;

import icc.pap.u2.snake.juego.ReglasJuego;

public class ReglasVelocidad extends DecoradorReglas {
    private int duracionRestante;
    private int intervaloDefinido; // Ej. el intervalo en ms que entrega la comida

    public ReglasVelocidad(ReglasJuego reglasDecoradas, int duracionRestante, int intervaloDefinido) {
        super(reglasDecoradas);
        this.duracionRestante = duracionRestante;
        this.intervaloDefinido = intervaloDefinido;
    }

    @Override
    public int obtenerPuntajeComida(int puntosBase) {
        return reglasDecoradas.obtenerPuntajeComida(puntosBase);
    }

    @Override
    public int obtenerIntervaloMovimiento() {
        if (duracionRestante > 0) {
            duracionRestante--;
            return intervaloDefinido;
        }
        return reglasDecoradas.obtenerIntervaloMovimiento();
    }

    public int getDuracionRestante() {
        return duracionRestante;
    }
}