package sim.emergencias.core;

import sim.emergencias.model.Emergencia;
import sim.emergencias.model.Ambulancia;
import sim.emergencias.model.EquipoMedico;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MonitorSwing implements Runnable {
    private final ColaEmergencias cola;
    private final AdministradorRecursos admin;
    private JFrame ventana;
    private JTextArea area;

    public MonitorSwing(ColaEmergencias cola, AdministradorRecursos admin) {
        this.cola = cola; this.admin = admin;
    }

    private void crearYMostrarGUI() {
        ventana = new JFrame("Monitor EMS - Sistema de Emergencias Médicas");
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setSize(800, 600);
        ventana.setLayout(new BorderLayout());

        area = new JTextArea();
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        ventana.add(sp, BorderLayout.CENTER);

        ventana.setVisible(true);
    }

    @Override
public void run() {
    SwingUtilities.invokeLater(this::crearYMostrarGUI);
    try {
        while (!Thread.currentThread().isInterrupted()) {
            SwingUtilities.invokeLater(this::refrescar);
            Thread.sleep(1500);
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    } finally {
        if (ventana != null) ventana.dispose();
    }
}


    private void refrescar() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MONITOR (EN TIEMPO REAL) ===\n");
        sb.append("Emergencias pendientes: ").append(cola.tamano()).append("\n\n");

        List<Emergencia> snap = cola.instantanea();
        for (Emergencia e : snap) {
            sb.append(" - ").append(e)
              .append("  puntaje=").append(String.format("%.2f", puntajePreliminar(e)))
              .append("\n");
        }

        sb.append("\nAmbulancias:\n");
        for (Ambulancia a : admin.getAmbulancias()) sb.append(" - ").append(a).append("\n");

        sb.append("\nEquipos médicos:\n");
        for (EquipoMedico t : admin.getEquipos()) sb.append(" - ").append(t).append("\n");

        sb.append("\n===============================\n");
        area.setText(sb.toString());
    }

    private double puntajePreliminar(Emergencia e) {
        // Se corrige: antes usaba e.getSeveridad().getPuntaje()
        double s = e.getPuntaje();
        double espera = Math.max(0, e.segundosEspera());
        return 1.0 * s + 0.5 * espera;
    }
}
