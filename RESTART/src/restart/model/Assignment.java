package restart.model;

public class Assignment {

    private String nombre;
    private int horasNecesarias;
    private boolean entregada;

    public Assignment(String nombre, int horasNecesarias) {
        this.nombre = nombre;
        this.horasNecesarias = horasNecesarias;
        this.entregada = false;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public int obtenerHorasNecesarias() {
        return horasNecesarias;
    }

    public boolean estaEntregada() {
        return entregada;
    }

    public void entregar() {
        this.entregada = true;
    }
}
