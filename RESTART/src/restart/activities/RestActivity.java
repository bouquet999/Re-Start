package restart.activities;

import restart.model.Student;

public class RestActivity extends Activity {

    public RestActivity() {
        super("Descansar", 2);
    }

    @Override
    public String ejecutar(Student alumno) {
        alumno.reducirEstres(12);
        alumno.recuperarEnergia(8);
        return "Descansaste: bajó el estrés y recuperaste un poco de energía.";
    }
}
