package Model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * La cuadricula de invasores. Se mueve como un solo bloque: avanza de lado,
 * y cuando un invasor toca el borde todos bajan un escalon y cambian de direccion.
 * Mientras menos invasores quedan, mas rapido se mueve.
 */
public class Formacion implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final double ESPACIO_X = 50;
    private static final double ESPACIO_Y = 40;
    private static final double DESCENSO = 20;
    private static final double ACELERACION_MAXIMA = 3.0; // con 1 invasor va 4 veces mas rapido

    private final List<Invasor> invasores;
    private final int total;
    private final double velocidadBase;
    private int direccion; // 1 derecha, -1 izquierda

    public Formacion(int filas, int columnas, double xInicial, double yInicial, double velocidadBase) {
        this.invasores = new ArrayList<>();
        this.velocidadBase = velocidadBase;
        this.direccion = 1;

        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 0; columna < columnas; columna++) {
                double x = xInicial + columna * ESPACIO_X;
                double y = yInicial + fila * ESPACIO_Y;
                invasores.add(crearInvasor(fila, filas, x, y));
            }
        }
        this.total = invasores.size();
    }

    // fila de arriba = elite, filas del medio = medio, filas de abajo = basico
    private Invasor crearInvasor(int fila, int filas, double x, double y) {
        if (fila == 0) {
            return new InvasorElite(x, y);
        }
        if (fila <= (filas - 1) / 2) {
            return new InvasorMedio(x, y);
        }
        return new InvasorBasico(x, y);
    }

    public static double anchoTotal(int columnas) {
        return (columnas - 1) * ESPACIO_X + Invasor.ANCHO;
    }

    public void actualizar(double dt, double limiteIzq, double limiteDer) {
        double dx = getVelocidadActual() * dt * direccion;
        boolean tocaBorde = false;

        for (Invasor inv : invasores) {
            if (!inv.estaActivo()) {
                continue;
            }
            if (direccion > 0 && inv.getX() + inv.getAncho() + dx >= limiteDer) {
                tocaBorde = true;
            }
            if (direccion < 0 && inv.getX() + dx <= limiteIzq) {
                tocaBorde = true;
            }
        }

        if (tocaBorde) { // todos bajan un escalon e invierten la direccion
            for (Invasor inv : invasores) {
                inv.mover(0, DESCENSO);
            }
            direccion = -direccion;
        } else {         // todos se mueven de lado
            for (Invasor inv : invasores) {
                inv.mover(dx, 0);
            }
        }
    }

    public double getVelocidadActual() {
        int vivos = contarVivos();
        double muertos = total - vivos;
        return velocidadBase * (1 + ACELERACION_MAXIMA * muertos / total);
    }

    public int contarVivos() {
        int vivos = 0;
        for (Invasor inv : invasores) {
            if (inv.estaActivo()) {
                vivos++;
            }
        }
        return vivos;
    }

    public boolean quedanVivos() {
        return contarVivos() > 0;
    }

    // la parte mas baja de la formacion: sirve para saber si llegaron a la nave
    public double getLimiteInferior() {
        double inferior = 0;
        for (Invasor inv : invasores) {
            if (inv.estaActivo() && inv.getY() + inv.getAlto() > inferior) {
                inferior = inv.getY() + inv.getAlto();
            }
        }
        return inferior;
    }

    // solo pueden disparar los invasores que no tienen a otro vivo debajo
    public List<Invasor> getTiradores() {
        List<Invasor> tiradores = new ArrayList<>();
        for (Invasor inv : invasores) {
            if (!inv.estaActivo()) {
                continue;
            }
            boolean tapado = false;
            for (Invasor otro : invasores) {
                if (otro != inv && otro.estaActivo()
                        && Math.abs(otro.getX() - inv.getX()) < Invasor.ANCHO
                        && otro.getY() > inv.getY()) {
                    tapado = true;
                    break;
                }
            }
            if (!tapado) {
                tiradores.add(inv);
            }
        }
        return tiradores;
    }

    public List<Invasor> getInvasores() {
        return Collections.unmodifiableList(invasores);
    }
}