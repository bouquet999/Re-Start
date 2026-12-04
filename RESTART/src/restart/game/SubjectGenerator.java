package restart.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import restart.model.Assignment;
import restart.model.Subject;

// Genera un semestre al azar: cuántas materias, cuáles y con qué calificación.
// Usa una semilla: con la misma semilla siempre salen las mismas materias.
// Por eso se puede guardar la partida (se guarda la semilla, no cada materia)
public class SubjectGenerator {

    public static final int MINIMO_MATERIAS = 3;
    public static final int MAXIMO_MATERIAS = 4;

    private static final String[] NOMBRES = {
        "Programación", "Matemáticas", "Estructuras de Datos", "Física",
        "Álgebra Lineal", "Probabilidad", "Bases de Datos", "Redes",
        "Cálculo", "Sistemas Operativos"
    };

    // Constructor privado: solo se usa el método estático generar
    private SubjectGenerator() {
    }

    public static List<Subject> generar(long semilla) {
        Random azar = new Random(semilla);
        // Los primeros números de Random se parecen mucho entre semillas cercanas (1, 2, 3...),
        // así que se descartan unos cuantos para que el resultado se vea más variado
        for (int i = 0; i < 5; i++) {
            azar.nextInt();
        }

        // Cantidad de materias entre MINIMO y MAXIMO
        int cantidad = MINIMO_MATERIAS + azar.nextInt(MAXIMO_MATERIAS - MINIMO_MATERIAS + 1);

        // Se revuelve la lista de nombres y se toman los primeros (así no se repiten)
        List<String> nombres = new ArrayList<>();
        Collections.addAll(nombres, NOMBRES);
        Collections.shuffle(nombres, azar);

        List<Subject> materias = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            String nombre = nombres.get(i);
            double calificacion = 3.0 + azar.nextInt(26) / 10.0;   // de 3.0 a 5.5, siempre reprobando
            int dificultad = 1 + azar.nextInt(3);                  // de 1 a 3

            Subject materia = new Subject(nombre, calificacion, dificultad);
            materia.agregarTarea(new Assignment("Tarea 1 de " + nombre, 2 + azar.nextInt(2)));
            materia.agregarTarea(new Assignment("Proyecto de " + nombre, 3 + azar.nextInt(3)));
            materias.add(materia);
        }
        return materias;
    }
}
