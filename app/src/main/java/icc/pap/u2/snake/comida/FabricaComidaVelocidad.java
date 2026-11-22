package icc.pap.u2.snake.comida;

public class FabricaComidaVelocidad extends FabricaComida {
    @Override
    public Comida crearComida(int x, int y) {
        return new ComidaVelocidad(x, y);
    }
}