package sim.emergencias.core;

import sim.emergencias.model.Emergencia;
import sim.emergencias.model.Emergencia.Severidad;
import sim.emergencias.model.Ubicacion;

import java.util.Random;

public class GeneradorEmergencias implements Runnable {
    private final ColaEmergencias cola;
    private final String nombre;
    private final Random rnd = new Random();
    private volatile boolean activo = true;

    public GeneradorEmergencias(String nombre, ColaEmergencias cola) {
        this.nombre = nombre;
        this.cola = cola;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Severidad s = gravedadAleatoria();
                Ubicacion u = new Ubicacion(rnd.nextDouble()*10, rnd.nextDouble()*10);

                
                Emergencia em = new Emergencia(s, u);

                cola.agregar(em);
                System.out.println("[" + nombre + "] Nueva emergencia: " + em);

                Thread.sleep(800 + rnd.nextInt(1200));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private Severidad gravedadAleatoria() {
        int v = rnd.nextInt(100);
        if (v < 10) return Severidad.CRITICA;
        if (v < 35) return Severidad.GRAVE;
        if (v < 75) return Severidad.MODERADA;
        return Severidad.LEVE;
    }

    public void detener() {
        activo = false;
    }
}
