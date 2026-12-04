package restart.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import restart.activities.Activity;
import restart.model.Assignment;
import restart.model.Student;
import restart.model.Subject;
import restart.model.SubjectStatus;

public class Game {

    public static final int DIAS_SEMESTRE = 14;
    public static final int HORAS_POR_DIA = 12;

    // Reglas del atraso: cada día que dejas una tarea sin entregar pasa esto
    public static final double PENALIZACION_POR_TAREA = 0.1;
    public static final int ESTRES_POR_TAREA = 3;

    // Promedio mínimo para el final excelente
    public static final double PROMEDIO_EXCELENTE = 8.0;

    private Student alumno;
    private List<Subject> materias;
    private int diaActual;
    private int horasRestantes;
    private boolean semestreTerminado;

    // Modo aleatorio: las materias salen de una semilla. Con la misma semilla salen las mismas
    // materias, así que para guardar la partida basta con guardar la semilla
    private boolean aleatorio;
    private long semilla;

    // Cuántas veces se hizo cada actividad hoy (clave = nombre de la clase de la actividad)
    private Map<String, Integer> usosHoy;

    // Semestre clásico: las 3 materias de siempre
    public Game() {
        this(false, 0);
    }

    // Semestre aleatorio: materias, calificaciones y cantidad salen de la semilla
    public Game(long semilla) {
        this(true, semilla);
    }

    private Game(boolean aleatorio, long semilla) {
        alumno = new Student();
        materias = new ArrayList<>();
        usosHoy = new HashMap<>();
        diaActual = 1;
        horasRestantes = HORAS_POR_DIA;
        semestreTerminado = false;
        this.aleatorio = aleatorio;
        this.semilla = semilla;
        if (aleatorio) {
            materias.addAll(SubjectGenerator.generar(semilla));
        } else {
            crearMaterias();
        }
    }

    // Las 3 materias con las que arranca el semestre, todas en riesgo
    private void crearMaterias() {
        Subject programacion = new Subject("Programación", 4.5, 2);
        programacion.agregarTarea(new Assignment("Práctica de arreglos", 2));
        programacion.agregarTarea(new Assignment("Proyecto final", 5));

        Subject matematicas = new Subject("Matemáticas", 5.0, 3);
        matematicas.agregarTarea(new Assignment("Tarea de derivadas", 2));
        matematicas.agregarTarea(new Assignment("Tarea de integrales", 3));

        Subject estructuras = new Subject("Estructuras de Datos", 3.5, 2);
        estructuras.agregarTarea(new Assignment("Lista enlazada", 3));
        estructuras.agregarTarea(new Assignment("Árboles", 4));

        materias.add(programacion);
        materias.add(matematicas);
        materias.add(estructuras);
    }

    // ¿Se puede hacer esta actividad ahora mismo?
    public boolean puedeRealizar(Activity actividad) {
        if (semestreTerminado) {
            return false;
        }
        if (!actividad.esPosible()) {
            return false;
        }
        if (actividad.terminaElDia()) {
            return true;   // dormir siempre se puede
        }
        int limite = actividad.obtenerLimiteDiario();
        if (limite > 0 && obtenerUsosHoy(actividad) >= limite) {
            return false;   // ya llegaste al máximo de hoy (por ejemplo, 2 comidas)
        }
        return actividad.obtenerHoras() <= horasRestantes;
    }

    // Aquí está el polimorfismo: no sabemos qué actividad es, solo la ejecutamos
    public String realizar(Activity actividad) {
        if (semestreTerminado) {
            return "El semestre ya terminó.";
        }
        if (!puedeRealizar(actividad)) {
            return "No puedes hacer ahora: " + actividad.obtenerNombre();
        }

        String resultado = actividad.ejecutar(alumno);

        if (actividad.terminaElDia()) {
            resultado = resultado + terminarDia();
        } else {
            horasRestantes = horasRestantes - actividad.obtenerHoras();
            usosHoy.merge(clave(actividad), 1, Integer::sum);
        }
        return resultado;
    }

    // Privado: solo Game decide cuándo cambia el día. Devuelve un texto con lo que pasó
    private String terminarDia() {
        int pendientes = 0;
        for (Subject m : materias) {
            int sinEntregar = m.obtenerTareasPendientes();
            pendientes = pendientes + sinEntregar;
            m.bajarCalificacion(PENALIZACION_POR_TAREA * sinEntregar);
        }
        alumno.aumentarEstres(ESTRES_POR_TAREA * pendientes);

        String resumen = "";
        if (pendientes > 0) {
            resumen = " Tareas sin entregar: " + pendientes
                    + " (suben el estrés y bajan tus notas).";
        }

        usosHoy.clear();   // empieza un día nuevo: se reinician los límites

        if (diaActual >= DIAS_SEMESTRE) {
            semestreTerminado = true;
            return resumen + " Se acabó el semestre.";
        }
        diaActual++;
        horasRestantes = HORAS_POR_DIA;
        return resumen;
    }

    private String clave(Activity actividad) {
        return actividad.getClass().getSimpleName();
    }

    public int obtenerUsosHoy(Activity actividad) {
        return usosHoy.getOrDefault(clave(actividad), 0);
    }

    // Todos los usos de hoy (lo necesita SaveManager para guardar)
    public Map<String, Integer> obtenerUsosDeHoy() {
        return Map.copyOf(usosHoy);
    }

    // Se usa al cargar una partida guardada
    public void restaurarUsos(String clave, int veces) {
        if (veces > 0) {
            usosHoy.put(clave, veces);
        }
    }

    public boolean esAleatorio() {
        return aleatorio;
    }

    public long obtenerSemilla() {
        return semilla;
    }

    public double obtenerPromedio() {
        double suma = 0;
        for (Subject m : materias) {
            suma = suma + m.obtenerCalificacion();
        }
        return suma / materias.size();
    }

    // Se calcula con las materias aprobadas (solo tiene sentido al terminar el semestre)
    public Ending obtenerFinal() {
        int aprobadas = 0;
        for (Subject m : materias) {
            if (m.obtenerEstado() == SubjectStatus.APROBADA) {
                aprobadas++;
            }
        }
        if (aprobadas == materias.size()) {
            if (obtenerPromedio() >= PROMEDIO_EXCELENTE) {
                return Ending.EXCELENTE;
            }
            return Ending.TODAS_APROBADAS;
        }
        if (aprobadas > 0) {
            return Ending.ALGUNAS_APROBADAS;
        }
        return Ending.SEMESTRE_PERDIDO;
    }

    // Se usa al cargar una partida guardada. Valida que los datos tengan sentido
    public void restaurar(int dia, int horas, int energia, int estres,
                          double[] notas, int[] tareasEntregadas) {
        if (notas.length != materias.size() || tareasEntregadas.length != materias.size()) {
            throw new IllegalArgumentException("La partida no coincide con las materias del juego");
        }
        diaActual = Math.max(1, Math.min(DIAS_SEMESTRE, dia));
        horasRestantes = Math.max(0, Math.min(HORAS_POR_DIA, horas));
        alumno.restaurar(energia, estres);

        for (int i = 0; i < materias.size(); i++) {
            Subject materia = materias.get(i);
            materia.restaurarCalificacion(notas[i]);
            for (int k = 0; k < tareasEntregadas[i]; k++) {
                materia.entregarSiguienteTarea();
            }
        }
    }

    public Student obtenerAlumno() {
        return alumno;
    }

    public List<Subject> obtenerMaterias() {
        return List.copyOf(materias);
    }

    public int obtenerDiaActual() {
        return diaActual;
    }

    public int obtenerSemana() {
        return (diaActual - 1) / 7 + 1;
    }

    public int obtenerHorasRestantes() {
        return horasRestantes;
    }

    public boolean estaTerminado() {
        return semestreTerminado;
    }
}
