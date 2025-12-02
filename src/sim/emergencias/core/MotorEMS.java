package sim.emergencias.core;

import sim.emergencias.model.Ambulancia;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MotorEMS {

    private final AdministradorRecursos administrador;
    private final ColaEmergencias cola;
    private final Despachador despachador;
    private final List<GeneradorEmergencias> generadores;
    private final ExecutorService executor;
    private final MonitorSwing monitor;

    public MotorEMS(int ambulanciasIniciales) {
        cola = new ColaEmergencias();
        administrador = new AdministradorRecursos(ambulanciasIniciales, ambulanciasIniciales);
        despachador = new Despachador(cola, administrador);
        generadores = new ArrayList<>();
        executor = Executors.newCachedThreadPool();
        monitor = new MonitorSwing(cola, administrador);
    }

    public void iniciarSimulacion(int segundos) {
        System.out.println("Iniciando simulación: " + segundos + " segundos, ambulancias=" + administrador.getAmbulancias().size());

        // iniciar hilos de ambulancias
        for (Ambulancia a : administrador.getAmbulancias()) {
            executor.execute(a);
        }

        // iniciar despachador
        executor.execute(despachador);

        // iniciar generadores (operadores)
        for (int i = 0; i < 3; i++) {
            GeneradorEmergencias g = new GeneradorEmergencias("Operador-" + (i+1), cola);
            generadores.add(g);
            executor.execute(g);
        }

        // iniciar monitor gráfico
        executor.execute(monitor);

        try {
            Thread.sleep(segundos * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        finalizar();
    }

    private void finalizar() {
        System.out.println("Deteniendo simulación...");
        despachador.detener();
        generadores.forEach(GeneradorEmergencias::detener);
        administrador.detenerTodasAmbulancias();
        executor.shutdownNow();
        System.out.println("Simulación finalizada.");
    }
}
