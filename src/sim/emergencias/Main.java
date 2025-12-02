package sim.emergencias;

import sim.emergencias.core.MotorEMS;

public class Main {
    public static void main(String[] args) {
        System.out.println("== SIMULADOR SISTEMA DE GESTIÓN DE EMERGENCIAS MÉDICAS ==");
        int duracion = 40;
        int ambulancias = 3;
        if (args.length >= 1) {
            try { duracion = Integer.parseInt(args[0]); } catch (Exception e) {}
        }
        if (args.length >= 2) {
            try { ambulancias = Integer.parseInt(args[1]); } catch (Exception e) {}
        }
        MotorEMS motor = new MotorEMS(ambulancias);
        motor.iniciarSimulacion(duracion);
    }
}
