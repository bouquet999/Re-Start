package restart.game;

// Un enum también puede tener atributos y métodos: cada final guarda su propio título y texto
public enum Ending {

    EXCELENTE("FINAL EXCELENTE",
            "Aprobaste todas las materias y con muy buen promedio. De procrastinador a ejemplo."),
    TODAS_APROBADAS("FINAL DE RECUPERACIÓN",
            "Rescataste todas las materias que estaban en riesgo. Justo a tiempo."),
    ALGUNAS_APROBADAS("FINAL DE SUPERVIVENCIA",
            "Aprobaste algunas materias, pero otras se te quedaron en el camino."),
    SEMESTRE_PERDIDO("SEMESTRE PERDIDO",
            "No aprobaste ninguna materia. Toca recursar y empezar de nuevo.");

    private String titulo;
    private String descripcion;

    private Ending(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public String obtenerTitulo() {
        return titulo;
    }

    public String obtenerDescripcion() {
        return descripcion;
    }
}
