package sim.emergencias.model;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class Ambulancia implements Runnable {
    private final String id;
    private final ReentrantLock cerrojo = new ReentrantLock();
    private volatile boolean disponible = true;
    private volatile boolean funcionando = true;
    private final LinkedBlockingQueue<Runnable> tareas = new LinkedBlockingQueue<>();
    private final Ubicacion base = new Ubicacion(0,0);

    public Ambulancia(String id) { this.id = id; }
    public String getId() { return id; }
    public boolean estaDisponible() { return disponible; }
    public Ubicacion getBase() { return base; }

    public boolean reservar(long timeoutMs) throws InterruptedException {
        boolean ok = cerrojo.tryLock(timeoutMs, TimeUnit.MILLISECONDS);
        if (ok) disponible = false;
        return ok;
    }
    public void liberar() {
        disponible = true;
        if (cerrojo.isHeldByCurrentThread()) cerrojo.unlock();
    }

    public void asignarTarea(Runnable r) { tareas.offer(r); }

    public void apagar() { funcionando = false; }

    @Override
    public void run() {
        try {
            while (funcionando && !Thread.currentThread().isInterrupted()) {
                Runnable r = tareas.poll(1, TimeUnit.SECONDS);
                if (r != null) r.run();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override public String toString() {
        return "Ambulancia-" + id + (disponible ? " (disponible)" : " (ocupada)") + " base=" + base;
    }
}
