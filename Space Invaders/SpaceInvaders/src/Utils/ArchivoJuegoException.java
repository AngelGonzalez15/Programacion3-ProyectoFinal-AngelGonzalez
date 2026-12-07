package Utils;


/*
 * Excepcion propia del juego: se lanza cuando un archivo (puntajes o partida)
 * no existe, no se puede leer o esta danado. Las pantallas la atrapan y muestran
 * un mensaje en vez de cerrar el programa.
 */
public class ArchivoJuegoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ArchivoJuegoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoJuegoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}