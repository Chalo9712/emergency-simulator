package sim.emergencias.model;

public enum Severidad {
    CRITICA(100),
    GRAVE(70),
    MODERADA(40),
    LEVE(10);

    private final int puntaje;
    Severidad(int p) { this.puntaje = p; }
    public int getPuntaje() { return puntaje; }
}
