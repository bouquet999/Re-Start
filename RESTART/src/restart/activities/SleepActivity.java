package restart.activities;

import restart.model.Student;

public class SleepActivity extends Activity {

    public SleepActivity() {
        super("Dormir", 8);
    }

    // Sobrescribe el método de Activity: dormir SÍ termina el día
    @Override
    public boolean terminaElDia() {
        return true;
    }

    @Override
    public String ejecutar(Student alumno) {
        alumno.recuperarEnergia(45);
        alumno.reducirEstres(5);
        return "Dormiste y el día terminó.";
    }
}
