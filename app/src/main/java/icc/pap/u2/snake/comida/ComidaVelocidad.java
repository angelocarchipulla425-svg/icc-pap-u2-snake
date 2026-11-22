package icc.pap.u2.snake.comida;

import icc.pap.u2.snake.juego.Partida;

public class ComidaVelocidad extends Comida {
    public ComidaVelocidad(int x, int y) {
        super(x, y);
    }

    @Override
    public void aplicarEfecto(Partida partida) {
        partida.getSerpiente().crecer();
        partida.sumarPuntaje(15);
        // Aquí tu compañero envolverá las reglas con ReglasVelocidadModificada
    }
}