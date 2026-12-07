package Model;



// Invasor de las filas del medio.
public class InvasorMedio extends Invasor {

    private static final long serialVersionUID = 1L;

    public InvasorMedio(double x, double y) {
        super(x, y);
    }

    @Override
    public int getPuntos() {
        return 20;
    }

    @Override
    public double getProbabilidadDisparo() {
        return 0.7;
    }

    @Override
    public int getTipo() {
        return 2;
    }
}