package restart.activities;

import restart.model.Student;

// Hacer ejercicio: cansa, pero baja mucho el estrés. Solo una vez al día
public class ExerciseActivity extends Activity {

    public static final int LIMITE_POR_DIA = 1;

    public ExerciseActivity() {
        super("Hacer ejercicio", 2);
    }

    @Override
    public int obtenerLimiteDiario() {
        return LIMITE_POR_DIA;
    }

    @Override
    public String ejecutar(Student alumno) {
        alumno.gastarEnergia(10);
        alumno.reducirEstres(20);
        return "Hiciste ejercicio: te cansaste un poco, pero el estrés bajó bastante.";
    }
}
