package sim.emergencias.core;

import sim.emergencias.model.Emergencia;
import sim.emergencias.model.Ambulancia;
import sim.emergencias.model.EquipoMedico;
import java.util.List;

public class Despachador implements Runnable {
    private final ColaEmergencias cola;
    private final AdministradorRecursos admin;
    private volatile boolean activo = true;

    public Despachador(ColaEmergencias cola, AdministradorRecursos admin) {
        this.cola = cola; this.admin = admin;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Emergencia elegida = seleccionarMejor();
                if (elegida == null) { Thread.sleep(200); continue; }

                Ambulancia a = null;
                EquipoMedico e = null;
                try {
                    a = admin.adquirirAmbulancia(500);
                    if (a == null) { Thread.sleep(100); continue; }
                    e = admin.adquirirEquipo(500);
                    if (e == null) { admin.liberarAmbulancia(a); Thread.sleep(100); continue; }

                    boolean removed = cola.eliminar(elegida);
                    if (!removed) { admin.liberarAmbulancia(a); admin.liberarEquipo(e); continue; }

                    elegida.setEstado("ASIGNADA");
                    System.out.println("[Despachador] Asignada " + elegida + " -> " + a + " + " + e);

                    Ambulancia amb = a; EquipoMedico team = e; Emergencia em = elegida;
                    amb.asignarTarea(() -> {
                        try {
                            em.setEstado("EN_CURSO");
                            double dist = amb.getBase().distanceTo(em.getUbicacion());
                            long viajeMs = (long)(dist * 300);
                            dormirSilencioso(viajeMs);
                            System.out.println("[Ambulancia-" + amb.getId() + "] Llegó a " + em);
                            long servicioMs = tiempoAtencionPorGravedad(em.getSeveridad());
                            dormirSilencioso(servicioMs);
                            em.setEstado("RESUELTA");
                            System.out.println("[Ambulancia-" + amb.getId() + "] Resuelta " + em);
                        } finally {
                            admin.liberarAmbulancia(amb);
                            admin.liberarEquipo(team);
                        }
                    });

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private long tiempoAtencionPorGravedad(Emergencia.Severidad sev) {
        switch (sev) {
            case CRITICA: return 6000;
            case GRAVE: return 4000;
            case MODERADA: return 2500;
            default: return 1500;
        }
    }

    private void dormirSilencioso(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
    }

    private Emergencia seleccionarMejor() {
        List<Emergencia> snap = cola.instantanea();
        if (snap.isEmpty()) return null;
        Emergencia mejor = null; double mejorScore = Double.NEGATIVE_INFINITY;
        for (Emergencia em : snap) {
            double score = calcularPuntaje(em);
            if (score > mejorScore) { mejorScore = score; mejor = em; }
        }
        return mejor;
    }

    private double calcularPuntaje(Emergencia e) {
    double puntaje = e.getPuntaje(); // Severidad
    double espera = Math.max(0, e.segundosEspera()); // Entre más espera, más prioridad
    double minDist = Double.POSITIVE_INFINITY; // Ambulancia más cercana

    for (Ambulancia a : admin.getAmbulancias()) {
        double d = a.getBase().distanceTo(e.getUbicacion());
        if (d < minDist) minDist = d;
    }

    // Pesos ajustables
    double W_severidad = 1.0;
    double W_espera = 0.5;
    double W_distancia = 2.0;

    return W_severidad * puntaje + W_espera * espera - W_distancia * minDist;
}

    public void detener() { activo = false; }
}
