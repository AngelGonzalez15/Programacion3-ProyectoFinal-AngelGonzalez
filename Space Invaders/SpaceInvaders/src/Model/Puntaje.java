package Model;



import Utils.ArchivoJuegoException;

/*
 * Un registro del top 5: nombre del jugador, puntos y fecha.
 * Sabe convertirse a una linea CSV y leerse desde una.
 * Implementa Comparable para ordenar de mayor a menor puntaje.
 */
public class Puntaje implements Comparable<Puntaje> {

    private static final String SEPARADOR = ";";

    private final String nombre;
    private final int puntos;
    private final String fecha;

    public Puntaje(String nombre, int puntos, String fecha) {
        this.nombre = limpiarNombre(nombre);
        this.puntos = puntos;
        this.fecha = fecha;
    }

    // quita el separador del nombre para no romper el CSV
    private static String limpiarNombre(String nombre) {
        String limpio = (nombre == null) ? "" : nombre.replace(SEPARADOR, "").trim();
        if (limpio.isEmpty()) {
            limpio = "JUGADOR";
        }
        if (limpio.length() > 12) {
            limpio = limpio.substring(0, 12);
        }
        return limpio.toUpperCase();
    }

    public String aCsv() {
        return nombre + SEPARADOR + puntos + SEPARADOR + fecha;
    }

    // lanza la excepcion propia si la linea esta danada
    public static Puntaje desdeCsv(String linea) throws ArchivoJuegoException {
        String[] partes = linea.split(SEPARADOR);
        if (partes.length != 3) {
            throw new ArchivoJuegoException("Linea con formato incorrecto: " + linea);
        }
        try {
            int puntos = Integer.parseInt(partes[1].trim());
            if (puntos < 0) {
                throw new ArchivoJuegoException("Puntaje negativo: " + linea);
            }
            return new Puntaje(partes[0], puntos, partes[2].trim());
        } catch (NumberFormatException e) {
            throw new ArchivoJuegoException("Puntaje que no es numero: " + linea, e);
        }
    }

    @Override
    public int compareTo(Puntaje otro) {
        return Integer.compare(otro.puntos, this.puntos); // de mayor a menor
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public String getFecha() {
        return fecha;
    }
}