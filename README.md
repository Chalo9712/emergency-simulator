# Simulador EMS - Proyecto en Español

Proyecto Java que simula un Sistema de Gestión de Emergencias Médicas con concurrencia.

## Estructura
```
src/
  sim/emergencias/
    Main.java
    core/
    model/
    util/
```

## Requisitos
- JDK 17 (recomendado)
- Visual Studio Code con Extension Pack for Java (recomendado)

## Compilar y ejecutar (sin Maven)
1. Compilar:
   ```
   javac -d out $(find src -name "*.java")
   ```
   En Windows (PowerShell):
   ```
   javac -d out (Get-ChildItem -Recurse -Filter *.java -Name)
   ```
2. Ejecutar:
   ```
   java -cp out sim.emergencias.Main <duracionSegs> <numAmbulancias>
   ```
   Ejemplo:
   ```
   java -cp out sim.emergencias.Main 60 3
   ```

## Qué incluye
- Monitor gráfico (Swing) con textos en español.
- Implementación modular con `Despachador`, `AdministradorRecursos`, `Ambulancia`, `GeneradorEmergencias`, etc.
- Código y comentarios en español, listo para entregar como evidencia de aprendizaje.

## Notas
- Ajusta parámetros en `Main` o al ejecutar para cambiar duración y número de ambulancias.
- Si el entorno no soporta GUI (por ejemplo servidor sin display), puedes comentar la ejecución del monitor en `MotorEMS`.
