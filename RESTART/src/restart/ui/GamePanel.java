package restart.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import restart.activities.Activity;
import restart.activities.AssignmentActivity;
import restart.activities.EatActivity;
import restart.activities.ExerciseActivity;
import restart.activities.RestActivity;
import restart.activities.SleepActivity;
import restart.activities.StudyActivity;
import restart.game.Game;
import restart.model.Student;
import restart.model.Subject;
import restart.persistence.SaveManager;

// Pantalla principal del juego. Solo muestra el estado y manda las acciones a Game:
// las reglas viven en Game y en las actividades, no aquí
@SuppressWarnings("serial")
public class GamePanel extends JPanel {

    private static final int MAXIMO_MENSAJES = 3;

    private MainFrame ventana;
    private Game juego;
    private SaveManager guardado = new SaveManager();
    private Subject materiaElegida;
    private List<String> mensajes = new ArrayList<>();

    private ScenePanel escena = new ScenePanel();
    private JLabel etiquetaDia = new JLabel("", JLabel.CENTER);
    private JLabel etiquetaMateria = new JLabel();
    private StatBar barraHoras = new StatBar("Horas", Game.HORAS_POR_DIA, 0, false);
    private StatBar barraEnergia = new StatBar("Energía", Student.MAXIMO, Activity.ENERGIA_BAJA, false);
    private StatBar barraEstres = new StatBar("Estrés", Student.MAXIMO, Activity.ESTRES_ALTO, true);
    private JPanel zonaMaterias = new JPanel();
    private List<SubjectCard> tarjetas = new ArrayList<>();

    private GameButton botonEstudiar = new GameButton("ESTUDIAR", "", Theme.ACENTO);
    private GameButton botonTarea = new GameButton("HACER TAREA", "", Theme.AZUL);
    private GameButton botonComer = new GameButton("COMER", "", Theme.NARANJA);
    private GameButton botonEjercicio = new GameButton("EJERCICIO", "", Theme.TURQUESA);
    private GameButton botonDescansar = new GameButton("DESCANSAR", "", Theme.VERDE);
    private GameButton botonDormir = new GameButton("DORMIR", "termina el día", Theme.MORADO);
    private JTextArea bitacora = new JTextArea();

    public GamePanel(MainFrame ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout());
        setBackground(Theme.FONDO);

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearZonaInferior(), BorderLayout.SOUTH);
        conectarBotones();
    }

    // ---------- Construcción de la pantalla ----------

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Theme.PANEL);
        encabezado.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel titulo = new JLabel("RE:START");
        titulo.setFont(Theme.fuente(Font.BOLD, 22));
        titulo.setForeground(Theme.ACENTO);

        etiquetaDia.setFont(Theme.fuente(Font.BOLD, 17));
        etiquetaDia.setForeground(Theme.TEXTO);

        GameButton botonGuardar = new GameButton("GUARDAR", "", Theme.AZUL);
        botonGuardar.setPreferredSize(new Dimension(110, 40));
        botonGuardar.addActionListener(e -> guardarPartida());

        GameButton botonMenu = new GameButton("MENÚ", "", Theme.PANEL_CLARO);
        botonMenu.setPreferredSize(new Dimension(90, 40));
        botonMenu.addActionListener(e -> ventana.mostrarMenu());

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.add(botonGuardar);
        botones.add(botonMenu);

        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(etiquetaDia, BorderLayout.CENTER);
        encabezado.add(botones, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Theme.FONDO);
        centro.add(escena, BorderLayout.CENTER);

        // Barra lateral: estadísticas y materias
        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(Theme.FONDO);
        lateral.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 16));
        lateral.setPreferredSize(new Dimension(336, 0));

        lateral.add(crearTitulo("ESTUDIANTE"));
        lateral.add(barraHoras);
        lateral.add(barraEnergia);
        lateral.add(barraEstres);
        lateral.add(new JLabel(" "));
        lateral.add(crearTitulo("MATERIAS  (clic para elegir)"));

        barraHoras.establecerColorFijo(Theme.AZUL);
        zonaMaterias.setLayout(new GridLayout(0, 1, 0, 8));
        zonaMaterias.setBackground(Theme.FONDO);
        lateral.add(zonaMaterias);

        centro.add(lateral, BorderLayout.EAST);
        return centro;
    }

    private JLabel crearTitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Theme.fuente(Font.BOLD, 12));
        etiqueta.setForeground(Theme.TEXTO_SUAVE);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
        return etiqueta;
    }

    private JPanel crearZonaInferior() {
        JPanel inferior = new JPanel(new BorderLayout(0, 8));
        inferior.setBackground(Theme.FONDO);
        inferior.setBorder(BorderFactory.createEmptyBorder(4, 16, 14, 16));

        etiquetaMateria.setFont(Theme.fuente(Font.BOLD, 13));
        etiquetaMateria.setForeground(Theme.ACENTO);

        JPanel botones = new JPanel(new GridLayout(1, 6, 10, 0));
        botones.setOpaque(false);
        botones.add(botonEstudiar);
        botones.add(botonTarea);
        botones.add(botonComer);
        botones.add(botonEjercicio);
        botones.add(botonDescansar);
        botones.add(botonDormir);

        bitacora.setEditable(false);
        bitacora.setFocusable(false);
        bitacora.setLineWrap(true);
        bitacora.setWrapStyleWord(true);
        bitacora.setFont(Theme.fuente(Font.PLAIN, 13));
        bitacora.setForeground(Theme.TEXTO);
        bitacora.setBackground(Theme.PANEL);
        bitacora.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bitacora.setRows(3);

        JPanel arriba = new JPanel(new BorderLayout(0, 6));
        arriba.setOpaque(false);
        arriba.add(etiquetaMateria, BorderLayout.NORTH);
        arriba.add(botones, BorderLayout.CENTER);

        inferior.add(arriba, BorderLayout.NORTH);
        inferior.add(bitacora, BorderLayout.CENTER);
        return inferior;
    }

    // Cada botón crea su actividad y se la pasa a ejecutar(). Aquí se ve el polimorfismo:
    // ejecutar() recibe una Activity cualquiera
    private void conectarBotones() {
        botonEstudiar.addActionListener(e -> ejecutar(new StudyActivity(materiaElegida)));
        botonTarea.addActionListener(e -> ejecutar(new AssignmentActivity(materiaElegida)));
        botonComer.addActionListener(e -> ejecutar(new EatActivity()));
        botonEjercicio.addActionListener(e -> ejecutar(new ExerciseActivity()));
        botonDescansar.addActionListener(e -> ejecutar(new RestActivity()));
        botonDormir.addActionListener(e -> ejecutar(new SleepActivity()));
    }

    // ---------- Lógica de la pantalla ----------

    // Empieza (o continúa) una partida con el Game que reciba
    public void iniciar(Game juego) {
        this.juego = juego;
        escena.establecerJuego(juego);
        mensajes.clear();
        agregarMensaje("Quedan " + Game.DIAS_SEMESTRE + " días de semestre y todo va mal. Elige una materia y empieza a recuperarla.");
        if (juego.esAleatorio()) {
            agregarMensaje("Semestre aleatorio con " + juego.obtenerMaterias().size()
                    + " materias (semilla " + juego.obtenerSemilla() + ").");
        }

        tarjetas.clear();
        zonaMaterias.removeAll();
        for (Subject materia : juego.obtenerMaterias()) {
            SubjectCard tarjeta = new SubjectCard(materia, () -> elegirMateria(materia));
            tarjetas.add(tarjeta);
            zonaMaterias.add(tarjeta);
        }
        materiaElegida = juego.obtenerMaterias().get(0);
        actualizar();
    }

    private void elegirMateria(Subject materia) {
        materiaElegida = materia;
        actualizar();
    }

    private void ejecutar(Activity actividad) {
        String resultado = juego.realizar(actividad);
        agregarMensaje(resultado);
        actualizar();
        if (juego.estaTerminado()) {
            ventana.mostrarFinal(juego);
        }
    }

    private void guardarPartida() {
        try {
            guardado.guardar(juego);
            agregarMensaje("Partida guardada en " + SaveManager.ARCHIVO);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la partida:\n" + e.getMessage(),
                    "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarMensaje(String mensaje) {
        mensajes.add(mensaje);
        if (mensajes.size() > MAXIMO_MENSAJES) {
            mensajes.remove(0);
        }
        StringBuilder texto = new StringBuilder();
        for (String m : mensajes) {
            texto.append("> ").append(m).append("\n");
        }
        bitacora.setText(texto.toString().trim());
    }

    // Vuelve a pintar todo con el estado actual del juego
    private void actualizar() {
        Student alumno = juego.obtenerAlumno();
        etiquetaDia.setText("DÍA " + juego.obtenerDiaActual() + " DE " + Game.DIAS_SEMESTRE
                + "   ·   SEMANA " + juego.obtenerSemana());
        barraHoras.establecerValor(juego.obtenerHorasRestantes());
        barraEnergia.establecerValor(alumno.obtenerEnergia());
        barraEstres.establecerValor(alumno.obtenerEstres());

        for (SubjectCard tarjeta : tarjetas) {
            tarjeta.establecerSeleccionada(tarjeta.obtenerMateria() == materiaElegida);
            tarjeta.repaint();
        }
        etiquetaMateria.setText("Materia elegida: " + materiaElegida.obtenerNombre());
        actualizarBotones();
        escena.repaint();
    }

    // "3 h" si alcanzan las horas, o "necesita 3 h" si ya no alcanzan
    private String detalleDeHoras(Activity actividad) {
        if (juego.puedeRealizar(actividad)) {
            return actividad.obtenerHoras() + " h";
        }
        return "necesita " + actividad.obtenerHoras() + " h";
    }

    // Para actividades con límite diario: "1 h · quedan 2" o "ya no hoy"
    private String detalleConLimite(Activity actividad) {
        int quedan = actividad.obtenerLimiteDiario() - juego.obtenerUsosHoy(actividad);
        if (quedan <= 0) {
            return "ya no hoy";
        }
        if (!juego.puedeRealizar(actividad)) {
            return "necesita " + actividad.obtenerHoras() + " h";
        }
        return actividad.obtenerHoras() + " h · quedan " + quedan;
    }

    // Un botón se apaga si Game dice que esa actividad no se puede hacer ahora
    private void actualizarBotones() {
        Activity estudiar = new StudyActivity(materiaElegida);
        botonEstudiar.setEnabled(juego.puedeRealizar(estudiar));
        botonEstudiar.establecerDetalle(detalleDeHoras(estudiar));

        Activity tarea = new AssignmentActivity(materiaElegida);
        botonTarea.setEnabled(juego.puedeRealizar(tarea));
        if (tarea.esPosible()) {
            botonTarea.establecerDetalle(detalleDeHoras(tarea));
        } else {
            botonTarea.establecerDetalle("sin pendientes");
        }

        Activity comer = new EatActivity();
        botonComer.setEnabled(juego.puedeRealizar(comer));
        botonComer.establecerDetalle(detalleConLimite(comer));

        Activity ejercicio = new ExerciseActivity();
        botonEjercicio.setEnabled(juego.puedeRealizar(ejercicio));
        botonEjercicio.establecerDetalle(detalleConLimite(ejercicio));

        Activity descansar = new RestActivity();
        botonDescansar.setEnabled(juego.puedeRealizar(descansar));
        botonDescansar.establecerDetalle(detalleDeHoras(descansar));

        botonDormir.setEnabled(juego.puedeRealizar(new SleepActivity()));
    }
}
