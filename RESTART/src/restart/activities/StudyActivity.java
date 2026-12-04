package restart.activities;

import restart.model.Student;
import restart.model.Subject;

public class StudyActivity extends Activity {

    private Subject materia;

    public StudyActivity(Subject materia) {
        super("Estudiar " + materia.obtenerNombre(), 3);
        this.materia = materia;
    }

    @Override
    public String ejecutar(Student alumno) {
        // Las materias difíciles suben más lento: 0.4, 0.3 o 0.2 según la dificultad
        double base = 0.5 - 0.1 * materia.obtenerDificultad();
        double mejora = base * factorRendimiento(alumno);
        String aviso = avisoRendimiento(alumno);

        materia.mejorarCalificacion(mejora);
        alumno.gastarEnergia(18);
        alumno.aumentarEstres(10);

        return String.format("Estudiaste %s: +%.2f de calificación.",
                materia.obtenerNombre(), mejora) + aviso;
    }
}
