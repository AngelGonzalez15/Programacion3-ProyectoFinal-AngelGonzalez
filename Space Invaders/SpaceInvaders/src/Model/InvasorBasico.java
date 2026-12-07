package Model;

// Invasor de las filas de abajo: el mas comun, da pocos puntos y dispara poco.
public class InvasorBasico extends Invasor {

    private static final long serialVersionUID = 1L;

    public InvasorBasico(double x, double y) {
        super(x, y);
    }

    @Override
    public int getPuntos() {
        return 10;
    }

    @Override
    public double getProbabilidadDisparo() {
        return 0.5;
    }

    @Override
    public int getTipo() {
        return 1;
    }
}
