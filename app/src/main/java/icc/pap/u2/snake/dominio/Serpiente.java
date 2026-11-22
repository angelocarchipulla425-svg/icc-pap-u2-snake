package icc.pap.u2.snake.dominio;

import java.util.LinkedList;
import java.util.List;

public class Serpiente {
    private List<Coordenada> segmentos;
    private Direccion direccion;
    private boolean debeCrecer;

    public Serpiente(Coordenada posicionInicial, Direccion direccionInicial) {
        this.segmentos = new LinkedList<>();
        this.segmentos.add(posicionInicial);
        this.direccion = direccionInicial;
        this.debeCrecer = false;
    }

    public void mover() {
        Coordenada cabeza = getCabeza();
        int nuevoX = cabeza.getX();
        int nuevoY = cabeza.getY();

        switch (direccion) {
            case ARRIBA:    nuevoY--; break;
            case ABAJO:     nuevoY++; break;
            case IZQUIERDA: nuevoX--; break;
            case DERECHA:   nuevoX++; break;
        }

        segmentos.add(0, new Coordenada(nuevoX, nuevoY));

        if (!debeCrecer) {
            segmentos.remove(segmentos.size() - 1);
        } else {
            debeCrecer = false;
        }
    }

    public void crecer() {
        this.debeCrecer = true;
    }

    public boolean colisionaCon(Coordenada c) {
        return segmentos.contains(c);
    }

    public boolean cambiarDireccion(Direccion d) {
        if (d == null) return false;
        // Evitar giro de 180 grados sobre sí misma
        if ((this.direccion == Direccion.ARRIBA && d == Direccion.ABAJO) ||
            (this.direccion == Direccion.ABAJO && d == Direccion.ARRIBA) ||
            (this.direccion == Direccion.IZQUIERDA && d == Direccion.DERECHA) ||
            (this.direccion == Direccion.DERECHA && d == Direccion.IZQUIERDA)) {
            return false;
        }
        this.direccion = d;
        return true;
    }

    public Coordenada getCabeza() {
        return segmentos.get(0);
    }

    public List<Coordenada> getSegmentos() {
        return segmentos;
    }
}