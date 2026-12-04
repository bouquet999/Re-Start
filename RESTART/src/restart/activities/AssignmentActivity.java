package restart.activities;

import restart.model.Assignment;
import restart.model.Student;
import restart.model.Subject;

public class AssignmentActivity extends Activity {

    private Subject materia;

    public AssignmentActivity(Subject materia) {
        super("Hacer tarea de " + materia.obtenerNombre(), horasDeSiguienteTarea(materia));
        this.materia = materia;
    }

    // Método estático porque se usa dentro del super(...), antes de que el objeto exista
    private static int horasDeSiguienteTarea(Subject materia) {
        Assignment tarea = materia.obtenerSiguienteTarea();
        if (tarea == null) {
            return 0;
        }
        return tarea.obtenerHorasNecesarias();
    }

    // Solo se puede hacer si la materia todavía tiene tareas pendientes
    @Override
    public boolean esPosible() {
        return materia.obtenerTareasPendientes() > 0;
    }

    @Override
    public String ejecutar(Student alumno) {
        Assignment tarea = materia.obtenerSiguienteTarea();
        if (tarea == null) {
            return "En " + materia.obtenerNombre() + " ya no tienes tareas pendientes.";
        }

        // Entregar una tarea larga da más puntos
        double bono = (0.2 + 0.1 * tarea.obtenerHorasNecesarias()) * factorRendimiento(alumno);
        String aviso = avisoRendimiento(alumno);

        materia.entregarSiguienteTarea();
        materia.mejorarCalificacion(bono);
        alumno.gastarEnergia(4 * tarea.obtenerHorasNecesarias());
        alumno.reducirEstres(5);   // quitarte un pendiente de encima alivia

        return String.format("Entregaste \"%s\": +%.2f en %s.",
                tarea.obtenerNombre(), bono, materia.obtenerNombre()) + aviso;
    }
}
