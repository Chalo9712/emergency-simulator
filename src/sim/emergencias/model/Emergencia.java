package sim.emergencias.model;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;

public class Emergencia {
    public enum Severidad { CRITICA, GRAVE, MODERADA, LEVE }

    private final String id;
    private final Severidad severidad;
    private final Instant creadoEn;
    private final Ubicacion ubicacion;
    private volatile String estado = "PENDIENTE";

    public Emergencia(Severidad severidad, Ubicacion ubicacion) {
        this.id = UUID.randomUUID().toString();
        this.severidad = severidad;
        this.ubicacion = ubicacion;
        this.creadoEn = Instant.now();
    }

    public Severidad getSeveridad() { return severidad; }
    public Ubicacion getUbicacion() { return ubicacion; }
    public String getId() { return id; }

    public long segundosEspera() {
        return Duration.between(creadoEn, Instant.now()).getSeconds();
    }

    public void setEstado(String e) { this.estado = e; }
    public String getEstado() { return estado; }

    public double getPuntaje() {
        switch (severidad) {
            case CRITICA: return 100;
            case GRAVE: return 70;
            case MODERADA: return 40;
            default: return 10;
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) espera=%ds", id.substring(0,6), severidad, estado, segundosEspera());
    }
}
