package Utils;


import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import Model.EstadoPartida;

/*
 * Guarda y carga la partida con serializacion en datos/partida.dat.
 * Cualquier problema (no existe, esta danado, es de otra version) se convierte
 * en ArchivoJuegoException para que la pantalla muestre un mensaje.
 */
public class ArchivoPartida {

    private static final Path RUTA = Paths.get("datos", "partida.dat");

    public static void guardar(EstadoPartida estado) throws ArchivoJuegoException {
        try {
            Files.createDirectories(RUTA.getParent());
            try (OutputStream archivo = Files.newOutputStream(RUTA);
                 ObjectOutputStream salida = new ObjectOutputStream(archivo)) {
                salida.writeObject(estado);
            }
        } catch (IOException e) {
            throw new ArchivoJuegoException("No se pudo guardar la partida.", e);
        }
    }

    public static EstadoPartida cargar() throws ArchivoJuegoException {
        if (!existe()) {
            throw new ArchivoJuegoException("No hay ninguna partida guardada.");
        }
        try (InputStream archivo = Files.newInputStream(RUTA);
             ObjectInputStream entrada = new ObjectInputStream(archivo)) {
            Object leido = entrada.readObject();
            if (!(leido instanceof EstadoPartida)) {
                throw new ArchivoJuegoException("El archivo de partida no es valido.");
            }
            return (EstadoPartida) leido;
        } catch (IOException | ClassNotFoundException e) {
            throw new ArchivoJuegoException("El archivo de partida esta danado.", e);
        }
    }

    public static boolean existe() {
        return Files.exists(RUTA);
    }

    // al perder se borra la partida guardada para no poder continuarla
    public static void borrar() {
        try {
            Files.deleteIfExists(RUTA);
        } catch (IOException e) {
            System.err.println("No se pudo borrar la partida guardada: " + e.getMessage());
        }
    }
}
