package icc.pap.u2.snake.decorator;

import icc.pap.u2.snake.juego.ReglasJuego;

public class ReglasPuntosDobles extends DecoradorReglas{
    private int duracionRestante;    

    
    public ReglasPuntosDobles(ReglasJuego reglasEnvueltas, int duracionRestante) {
        super(reglasEnvueltas);
        this.duracionRestante = duracionRestante;
    }


    public int obtenerPuntajeComida(int puntosBase){

        int puntajeCalculado = reglasDecoradas.obtenerPuntajeComida(puntosBase);
        if(duracionRestante > 0){
            duracionRestante--;
            return puntajeCalculado * 2;
        }
        return puntajeCalculado;
    }
   @Override
    public int obtenerIntervaloMovimiento() {
        return reglasDecoradas.obtenerIntervaloMovimiento();
    }

    public int getDuracionRestante() {
        return duracionRestante;
    }
}
