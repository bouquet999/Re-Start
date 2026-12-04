package restart.activities;

import restart.model.Student;

// Comer: rápido y barato, pero solo se puede un par de veces al día
public class EatActivity extends Activity {

    public static final int LIMITE_POR_DIA = 2;

    public EatActivity() {
        super("Comer", 1);
    }

    @Override
    public int obtenerLimiteDiario() {
        return LIMITE_POR_DIA;
    }

    @Override
    public String ejecutar(Student alumno) {
        alumno.recuperarEnergia(10);
        alumno.reducirEstres(2);
        return "Comiste algo: recuperaste energía.";
    }
}
