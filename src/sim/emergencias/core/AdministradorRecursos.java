package sim.emergencias.core;

import sim.emergencias.model.Ambulancia;
import sim.emergencias.model.EquipoMedico;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Semaphore;

public class AdministradorRecursos {
    private final List<Ambulancia> ambulancias = new CopyOnWriteArrayList<>();
    private final List<EquipoMedico> equipos = new CopyOnWriteArrayList<>();
    private final Semaphore semaforoAmbulancias;
    private final Semaphore semaforoEquipos;

    public AdministradorRecursos(int numAmbulancias, int numEquipos) {
        for (int i = 1; i <= numAmbulancias; i++) ambulancias.add(new Ambulancia(String.valueOf(i)));
        for (int i = 1; i <= numEquipos; i++) equipos.add(new EquipoMedico(String.valueOf(i)));
        semaforoAmbulancias = new Semaphore(numAmbulancias, true);
        semaforoEquipos = new Semaphore(numEquipos, true);
    }

    public List<Ambulancia> getAmbulancias() { return ambulancias; }
    public List<EquipoMedico> getEquipos() { return equipos; }

    public Ambulancia adquirirAmbulancia(long timeoutMs) throws InterruptedException {
        if (!semaforoAmbulancias.tryAcquire(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)) return null;
        for (Ambulancia a : ambulancias) {
            if (a.estaDisponible()) {
                if (a.reservar(50)) return a;
            }
        }
        semaforoAmbulancias.release();
        return null;
    }

    public void liberarAmbulancia(Ambulancia a) {
        if (a != null) {
            a.liberar();
            semaforoAmbulancias.release();
        }
    }

    public EquipoMedico adquirirEquipo(long timeoutMs) throws InterruptedException {
        if (!semaforoEquipos.tryAcquire(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)) return null;
        for (EquipoMedico t : equipos) {
            if (t.estaDisponible()) {
                if (t.reservar(50)) return t;
            }
        }
        semaforoEquipos.release();
        return null;
    }

    public void liberarEquipo(EquipoMedico t) {
        if (t != null) {
            t.liberar();
            semaforoEquipos.release();
        }
    }

    public void detenerTodasAmbulancias() {
        for (Ambulancia a : ambulancias) a.apagar();
    }
}
