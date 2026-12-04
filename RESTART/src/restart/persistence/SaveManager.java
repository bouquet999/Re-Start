package restart.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import restart.game.Game;
import restart.model.Subject;

// Guarda y carga la partida en un archivo de texto con pares clave=valor
public class SaveManager {

    public static final String ARCHIVO = "partida_restart.properties";

    public boolean existePartida() {
        return new File(ARCHIVO).exists();
    }

    // "throws IOException": avisa que guardar puede fallar (disco lleno, sin permisos, etc.)
    public void guardar(Game juego) throws IOException {
        Properties datos = new Properties();
        datos.setProperty("dia", String.valueOf(juego.obtenerDiaActual()));
        datos.setProperty("horas", String.valueOf(juego.obtenerHorasRestantes()));
        datos.setProperty("energia", String.valueOf(juego.obtenerAlumno().obtenerEnergia()));
        datos.setProperty("estres", String.valueOf(juego.obtenerAlumno().obtenerEstres()));

        // Si el semestre es aleatorio solo se guarda la semilla: con ella se vuelven a generar
        // las mismas materias al cargar
        datos.setProperty("aleatorio", String.valueOf(juego.esAleatorio()));
        datos.setProperty("semilla", String.valueOf(juego.obtenerSemilla()));

        // Cuántas veces se hizo cada actividad con límite diario (comer, ejercicio)
        for (Map.Entry<String, Integer> uso : juego.obtenerUsosDeHoy().entrySet()) {
            datos.setProperty("uso." + uso.getKey(), String.valueOf(uso.getValue()));
        }

        List<Subject> materias = juego.obtenerMaterias();
        for (int i = 0; i < materias.size(); i++) {
            Subject materia = materias.get(i);
            datos.setProperty("materia" + i + ".nota", String.valueOf(materia.obtenerCalificacion()));
            datos.setProperty("materia" + i + ".entregadas", String.valueOf(materia.obtenerTareasEntregadas()));
        }

        // try-with-resources: cierra el archivo solo, aunque ocurra un error
        try (FileOutputStream salida = new FileOutputStream(ARCHIVO)) {
            datos.store(salida, "RE:START - partida guardada");
        }
    }

    public Game cargar() throws IOException {
        Properties datos = new Properties();
        try (FileInputStream entrada = new FileInputStream(ARCHIVO)) {
            datos.load(entrada);
        }

        Game juego;
        try {
            if (Boolean.parseBoolean(datos.getProperty("aleatorio", "false"))) {
                juego = new Game(Long.parseLong(leer(datos, "semilla")));
            } else {
                juego = new Game();
            }
        } catch (NumberFormatException e) {
            throw new IOException("El archivo de guardado está dañado (la semilla no es número)", e);
        }
        int cantidad = juego.obtenerMaterias().size();
        double[] notas = new double[cantidad];
        int[] entregadas = new int[cantidad];

        try {
            for (int i = 0; i < cantidad; i++) {
                notas[i] = Double.parseDouble(leer(datos, "materia" + i + ".nota"));
                entregadas[i] = Integer.parseInt(leer(datos, "materia" + i + ".entregadas"));
            }
            juego.restaurar(
                    Integer.parseInt(leer(datos, "dia")),
                    Integer.parseInt(leer(datos, "horas")),
                    Integer.parseInt(leer(datos, "energia")),
                    Integer.parseInt(leer(datos, "estres")),
                    notas, entregadas);
            for (String clave : datos.stringPropertyNames()) {
                if (clave.startsWith("uso.")) {
                    juego.restaurarUsos(clave.substring(4), Integer.parseInt(datos.getProperty(clave)));
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("El archivo de guardado está dañado (un dato no es número)", e);
        } catch (IllegalArgumentException e) {
            throw new IOException("El archivo de guardado no coincide con el juego", e);
        }
        return juego;
    }

    // Lee un dato y avisa si falta
    private String leer(Properties datos, String clave) throws IOException {
        String valor = datos.getProperty(clave);
        if (valor == null) {
            throw new IOException("Al archivo de guardado le falta el dato: " + clave);
        }
        return valor;
    }
}
