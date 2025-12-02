package sim.emergencias.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class CSVLogger {
    private final String archivo;
    private PrintWriter pw;

    public CSVLogger(String archivo) {
        this.archivo = archivo;
        try { pw = new PrintWriter(new FileWriter(archivo, true)); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public synchronized void escribir(String linea) {
        if (pw != null) { pw.println(linea); pw.flush(); }
    }

    public void cerrar() { if (pw != null) pw.close(); }
}
