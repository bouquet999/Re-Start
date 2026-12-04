package restart.model;

import java.util.ArrayList;
import java.util.List;

public class Subject {

    public static final double NOTA_APROBATORIA = 6.0;
    public static final double NOTA_MAXIMA = 10.0;

    private String nombre;
    private double calificacion;   // de 0.0 a 10.0
    private int dificultad;        // 1 = fácil, 2 = media, 3 = difícil
    private List<Assignment> tareas;

    public Subject(String nombre, double calificacion, int dificultad) {
        this.nombre = nombre;
        this.calificacion = calificacion;
        this.dificultad = dificultad;
        this.tareas = new ArrayList<>();
    }

    public void agregarTarea(Assignment tarea) {
        tareas.add(tarea);
    }

    // Sube la calificación, pero nunca pasa de 10
    public void mejorarCalificacion(double cantidad) {
        calificacion = Math.min(NOTA_MAXIMA, calificacion + cantidad);
    }

    // Baja la calificación, pero nunca pasa de 0
    public void bajarCalificacion(double cantidad) {
        calificacion = Math.max(0.0, calificacion - cantidad);
    }

    // Se usa al cargar una partida guardada
    public void restaurarCalificacion(double valor) {
        calificacion = Math.max(0.0, Math.min(NOTA_MAXIMA, valor));
    }

    // Devuelve la primera tarea pendiente, o null si ya no hay ninguna
    public Assignment obtenerSiguienteTarea() {
        for (Assignment t : tareas) {
            if (!t.estaEntregada()) {
                return t;
            }
        }
        return null;
    }

    // Entrega la primera tarea pendiente. Devuelve true si había una
    public boolean entregarSiguienteTarea() {
        Assignment siguiente = obtenerSiguienteTarea();
        if (siguiente == null) {
            return false;
        }
        siguiente.entregar();
        return true;
    }

    public int obtenerTareasPendientes() {
        int cantidad = 0;
        for (Assignment t : tareas) {
            if (!t.estaEntregada()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public int obtenerTareasEntregadas() {
        return tareas.size() - obtenerTareasPendientes();
    }

    // El estado se calcula según la calificación, no se guarda aparte
    public SubjectStatus obtenerEstado() {
        if (calificacion >= NOTA_APROBATORIA) {
            return SubjectStatus.APROBADA;
        }
        return SubjectStatus.EN_RIESGO;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public double obtenerCalificacion() {
        return calificacion;
    }

    public int obtenerDificultad() {
        return dificultad;
    }

    public List<Assignment> obtenerTareas() {
        return List.copyOf(tareas);
    }
}
