package sim.emergencias.model;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class EquipoMedico {
    private final String id;
    private final ReentrantLock cerrojo = new ReentrantLock();
    private volatile boolean disponible = true;

    public EquipoMedico(String id) { this.id = id; }
    public String getId() { return id; }
    public boolean estaDisponible() { return disponible; }

    public boolean reservar(long timeoutMs) throws InterruptedException {
        boolean ok = cerrojo.tryLock(timeoutMs, TimeUnit.MILLISECONDS);
        if (ok) disponible = false;
        return ok;
    }
    public void liberar() {
        disponible = true;
        if (cerrojo.isHeldByCurrentThread()) cerrojo.unlock();
    }

    @Override public String toString() {
        return "Equipo-" + id + (disponible ? " (disponible)" : " (ocupado)");
    }
}
