package icc.pap.u2.snake.comida;

import icc.pap.u2.snake.juego.Partida;

public class ComidaNormal extends Comida {
    public ComidaNormal(int x, int y) {
        super(x, y);
    }

    @Override
    public void aplicarEfecto(Partida partida) {
        partida.getSerpiente().crecer();
        partida.sumarPuntaje(10); // Delegará a ReglasJuego
    }
}