package sim.emergencias.core;

import sim.emergencias.model.Emergencia;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ColaEmergencias {
    private final ConcurrentLinkedQueue<Emergencia> cola = new ConcurrentLinkedQueue<>();

    public void agregar(Emergencia e) { cola.add(e); }
    public List<Emergencia> instantanea() { return new ArrayList<>(cola); }
    public boolean eliminar(Emergencia e) { return cola.remove(e); }
    public int tamano() { return cola.size(); }
}
