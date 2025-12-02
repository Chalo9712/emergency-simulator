package sim.emergencias.model;

public class Ubicacion {
    private final double x, y;
    public Ubicacion(double x, double y) { this.x = x; this.y = y; }
    public double distanceTo(Ubicacion o) {
        double dx = x - o.x, dy = y - o.y;
        return Math.sqrt(dx*dx + dy*dy);
    }
    @Override public String toString() { return String.format("(%.2f,%.2f)", x, y); }
}
