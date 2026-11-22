package icc.pap.u2.snake.comida;

public class FabricaComidaDoble extends FabricaComida {
    @Override
    public Comida crearComida(int x, int y) {
        return new ComidaDoble(x, y);
    }
}