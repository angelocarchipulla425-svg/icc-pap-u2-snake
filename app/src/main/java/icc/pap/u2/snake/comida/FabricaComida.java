package icc.pap.u2.snake.comida;


import java.util.Random;

import icc.pap.u2.snake.dominio.Tablero;

public abstract class FabricaComida {
    private final Random random = new Random();

    // Factory Method
    public abstract Comida crearComida(int x, int y);

    // Método plantilla que fabrica y ubica en coordenadas válidas
    public Comida fabricarYUbicar(Tablero tablero) {
        int x, y;
        do {
            x = random.nextInt(tablero.getAncho());
            y = random.nextInt(tablero.getAlto());
        } while (!tablero.esPosicionValida(x, y) || tablero.estaOcupada(x, y));

        return crearComida(x, y);
    }
}