package icc.pap.u2.snake.dominio;

public class Tablero {
    private int ancho;
    private int alto;

    public Tablero(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
    }

    public boolean esPosicionValida(int x, int y) {
        return x >= 0 && x < ancho && y >= 0 && y < alto;
    }

    public boolean estaOcupada(int x, int y, Serpiente serpiente) {
        return serpiente.colisionaCon(new Coordenada(x, y));
    }

    // Sobrecarga fiel a la firma exacta del UML si el tablero guarda referencia o consulta estado
    public boolean estaOcupada(int x, int y) {
        return !esPosicionValida(x, y);
    }

    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
}