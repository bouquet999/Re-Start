package restart.model;

public class Student {

    public static final int MINIMO = 0;
    public static final int MAXIMO = 100;

    private int energia;
    private int estres;

    public Student() {
        this.energia = 70;
        this.estres = 60;
    }

    public int obtenerEnergia() {
        return energia;
    }

    public int obtenerEstres() {
        return estres;
    }

    public void gastarEnergia(int cantidad) {
        energia = limitar(energia - cantidad);
    }

    public void recuperarEnergia(int cantidad) {
        energia = limitar(energia + cantidad);
    }

    public void aumentarEstres(int cantidad) {
        estres = limitar(estres + cantidad);
    }

    public void reducirEstres(int cantidad) {
        estres = limitar(estres - cantidad);
    }

    // Se usa al cargar una partida guardada (también respeta los límites)
    public void restaurar(int energia, int estres) {
        this.energia = limitar(energia);
        this.estres = limitar(estres);
    }

    private int limitar(int valor) {
        return Math.max(MINIMO, Math.min(MAXIMO, valor));
    }
}
