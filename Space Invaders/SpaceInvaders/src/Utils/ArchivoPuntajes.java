package Utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import Model.Puntaje;

/*
 * Lee y guarda el top 5 de puntajes en datos/puntajes.csv (una linea por puntaje:
 * NOMBRE;PUNTOS;FECHA).
 * - Si el archivo no existe, se empieza con la lista vacia.
 * - Si una linea esta danada, se salta y se sigue con las demas.
 * - Si no se puede leer o escribir, lanza ArchivoJuegoException.
 */
public class ArchivoPuntajes {

    public static final int MAXIMO = 5;
    private static final Path RUTA = Paths.get("datos", "puntajes.csv");

    public static List<Puntaje> cargarTop() throws ArchivoJuegoException {
        List<Puntaje> lista = new ArrayList<>();
        if (!Files.exists(RUTA)) {
            return lista; // todavia no hay puntajes guardados
        }

        try (BufferedReader lector = Files.newBufferedReader(RUTA, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                try {
                    lista.add(Puntaje.desdeCsv(linea));
                } catch (ArchivoJuegoException e) {
                    System.err.println("Se ignora una linea danada: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new ArchivoJuegoException("No se pudo leer el archivo de puntajes.", e);
        }

        Collections.sort(lista);
        return recortar(lista);
    }

    // agrega el puntaje nuevo, ordena y deja solo los 5 mejores
    public static List<Puntaje> guardar(String nombre, int puntos) throws ArchivoJuegoException {
        List<Puntaje> lista;
        try {
            lista = new ArrayList<>(cargarTop());
        } catch (ArchivoJuegoException e) {
            lista = new ArrayList<>(); // si el archivo viejo no sirve, se empieza de nuevo
        }

        lista.add(new Puntaje(nombre, puntos, LocalDate.now().toString()));
        Collections.sort(lista);
        lista = recortar(lista);

        try {
            Files.createDirectories(RUTA.getParent());
            try (BufferedWriter escritor = Files.newBufferedWriter(RUTA, StandardCharsets.UTF_8)) {
                for (Puntaje p : lista) {
                    escritor.write(p.aCsv());
                    escritor.newLine();
                }
            }
        } catch (IOException e) {
            throw new ArchivoJuegoException("No se pudo guardar el puntaje.", e);
        }
        return lista;
    }

    // true si ese puntaje alcanzaria a entrar al top 5
    public static boolean entraAlTop(int puntos) {
        try {
            List<Puntaje> top = cargarTop();
            return top.size() < MAXIMO || puntos > top.get(top.size() - 1).getPuntos();
        } catch (ArchivoJuegoException e) {
            return true;
        }
    }

    private static List<Puntaje> recortar(List<Puntaje> lista) {
        if (lista.size() > MAXIMO) {
            return new ArrayList<>(lista.subList(0, MAXIMO));
        }
        return lista;
    }
}
