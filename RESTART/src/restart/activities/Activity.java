package restart.activities;

import restart.model.Student;

public abstract class Activity {

    // Umbrales que afectan el rendimiento (la interfaz también los usa para dibujar las barras)
    public static final int ENERGIA_BAJA = 50;
    public static final int ESTRES_ALTO = 80;

    private String nombre;
    private int horas;

    public Activity(String nombre, int horas) {
        this.nombre = nombre;
        this.horas = horas;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public int obtenerHoras() {
        return horas;
    }

    // Por defecto una actividad NO termina el día. Dormir lo cambia
    public boolean terminaElDia() {
        return false;
    }

    // Cuántas veces se puede hacer en un mismo día. 0 = sin límite (las hijas lo sobrescriben)
    public int obtenerLimiteDiario() {
        return 0;
    }

    // Por defecto una actividad siempre se puede hacer. Hacer tarea lo cambia
    public boolean esPosible() {
        return true;
    }

    // protected: lo pueden usar las clases hijas, pero no cualquier clase de afuera.
    // Estudiar y hacer tarea rinden la mitad si estás cansado, y otra mitad si estás estresado
    protected double factorRendimiento(Student alumno) {
        double factor = 1.0;
        if (alumno.obtenerEnergia() < ENERGIA_BAJA) {
            factor = factor / 2;
        }
        if (alumno.obtenerEstres() >= ESTRES_ALTO) {
            factor = factor / 2;
        }
        return factor;
    }

    // Texto que explica por qué una actividad rindió menos
    protected String avisoRendimiento(Student alumno) {
        String aviso = "";
        if (alumno.obtenerEnergia() < ENERGIA_BAJA) {
            aviso = aviso + " Estabas cansado, rindió menos.";
        }
        if (alumno.obtenerEstres() >= ESTRES_ALTO) {
            aviso = aviso + " Con tanto estrés rindió menos.";
        }
        return aviso;
    }

    // Método abstracto: aquí no tiene código, cada hija lo escribe a su manera.
    // Devuelve un texto que describe lo que pasó (lo muestra la interfaz)
    public abstract String ejecutar(Student alumno);
}
