[README.md](https://github.com/user-attachments/files/35860169/README.md)
# RE:START — El último semestre

Videojuego 2D de simulación hecho en **Java con Swing**, como proyecto final de Programación Orientada a Objetos.

Eres un estudiante en su último semestre y las materias van mal. Tienes **14 días** (de 12 horas cada uno) para decidir en qué gastas tu tiempo y llegar a **6.0 o más** en todas, sin acabar sin energía ni estresado.

![Pantalla de juego](RESTART/docs/capturas/juego_clasico.png)

## Cómo se juega

Cada día tienes 12 horas. Eliges una materia y una actividad:

| Actividad | Horas | Energía | Estrés | Nota |
|---|---|---|---|---|
| Estudiar | 3 | −18 | +10 | Sube la nota de la materia (menos si es difícil) |
| Hacer tarea | las de la tarea | −4 por hora | −5 | Entrega la siguiente tarea y da un bono |
| Comer | 1 | +10 | −2 | Máximo 2 veces al día |
| Hacer ejercicio | 2 | −10 | −20 | Máximo 1 vez al día |
| Descansar | 2 | +8 | −12 | |
| Dormir | 8 | +45 | −5 | Termina el día |

Reglas importantes:

- Empiezas con energía 70 y estrés 60 (los dos de 0 a 100).
- Si la energía baja de 50 **o** el estrés llega a 80, estudiar y hacer tarea rinden la mitad (si pasan las dos cosas, una cuarta parte).
- Al terminar cada día, cada tarea sin entregar baja 0.1 la nota de su materia y sube 3 el estrés.
- Al terminar el día 14 se calcula uno de cuatro finales: **Excelente** (todas aprobadas y promedio de 8.0 o más), **Recuperación** (todas aprobadas), **Supervivencia** (solo algunas) o **Semestre perdido**.

### Modos de juego

- **Nuevo juego:** el semestre clásico, con Programación, Matemáticas y Estructuras de Datos.
- **Semestre aleatorio:** un generador escoge 3 o 4 materias, sus calificaciones iniciales, su dificultad y sus tareas. Se guarda la *semilla*, así que la partida también se puede guardar y continuar.
- **Continuar partida:** carga el archivo `partida_restart.properties`.

## Requisitos

- Java 21 o más reciente (JDK o JRE).

## Instalación y ejecución

**Opción 1 — Ejecutable (la más rápida)**

```
java -jar dist/RESTART.jar
```

**Opción 2 — Desde Eclipse**

1. Clona o descarga el repositorio.
2. `File > Import > General > Existing Projects into Workspace` y elige la carpeta del proyecto.
3. Ejecuta la clase `restart.Main` (clic derecho > Run As > Java Application).

**Opción 3 — Desde la terminal**

```
javac -d bin $(find src -name "*.java")
java -cp bin restart.Main
```

(En Windows usa `dir /s /b src\*.java > fuentes.txt` y `javac -d bin @fuentes.txt`.)

## Estructura del proyecto

```
RESTART/
├── src/restart/
│   ├── Main.java                 punto de entrada
│   ├── model/                    Student, Subject, Assignment, SubjectStatus
│   ├── activities/               Activity (abstracta) y sus 6 hijas
│   ├── game/                     Game, Ending, SubjectGenerator
│   ├── persistence/              SaveManager (guardar y cargar)
│   └── ui/                       interfaz gráfica Swing
├── docs/
│   ├── diagramas/                UML de clases, diagrama de flujo, diseño de la interfaz
│   ├── capturas/                 imágenes del juego
│   └── presentacion/             presentación final
└── dist/RESTART.jar              ejecutable
```

## Conceptos de POO aplicados

| Concepto | Dónde |
|---|---|
| Encapsulamiento | `Student` y `Subject`: atributos privados y métodos que validan (la energía nunca sale de 0–100) |
| Abstracción | `Activity` es abstracta y obliga a definir `ejecutar()` |
| Herencia | `StudyActivity`, `AssignmentActivity`, `EatActivity`, `ExerciseActivity`, `RestActivity` y `SleepActivity` extienden `Activity` |
| Polimorfismo | `Game.realizar(Activity)` ejecuta cualquier actividad sin saber cuál es |
| Composición | `Game` tiene un `Student` y varias `Subject`; cada `Subject` tiene sus `Assignment` |
| Enums con atributos | `Ending` (título y descripción de cada final) y `SubjectStatus` |
| Colecciones | `ArrayList`, `Map` (usos diarios de cada actividad) |
| Archivos y excepciones | `SaveManager` usa `Properties`, `try-with-resources` e `IOException` |
| Separación lógica / interfaz | `Game` no imprime nada; la interfaz solo le pide cosas a `Game` |

## Documentación

- UML de clases: [`docs/diagramas/uml_nucleo_completo.png`](docs/diagramas/uml_nucleo_completo.png) y [`uml_interfaz.png`](docs/diagramas/uml_interfaz.png)
- Diagrama de flujo: [`docs/diagramas/diagrama_flujo.png`](docs/diagramas/diagrama_flujo.png)
- Diseño de la interfaz: [`docs/diagramas/diseno_interfaz.png`](docs/diagramas/diseno_interfaz.png)
- Presentación final: carpeta [`docs/presentacion`](docs/presentacion)

## Trabajo futuro

- Exámenes parciales con fecha fija
- Estado de materia *Reprobada* durante el semestre
- Rachas y misiones diarias
- Inventario y habitación personalizable
- Sonido y animaciones
