package icc.pap.u2.snake.comida;

public class FabricaComidaNormal extends FabricaComida {
    @Override
    public Comida crearComida(int x, int y) {
        return new ComidaNormal(x, y);
    }
}
