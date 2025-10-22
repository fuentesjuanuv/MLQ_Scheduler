package com.example.mlq.model;

import java.util.*;

public class PlanificadorMLQ {

    private List<Cola> colas;

    public PlanificadorMLQ(List<Cola> colas) {
        this.colas = colas;
    }

    public void ejecutar() {
        int tiempoActual = 0;

        // Recorre las colas por nivel de prioridad (1 más alta)
        for (Cola cola : colas) {
            // Ordena procesos por prioridad descendente (5 más alta)
            List<Proceso> lista = new ArrayList<>(cola.getProcesos());
            lista.sort(Comparator.comparingInt(Proceso::getPrioridad).reversed());

            Queue<Proceso> procesosOrdenados = new LinkedList<>(lista);

            switch (cola.getEsquema()) {
                case "RR" -> tiempoActual = ejecutarRoundRobin(procesosOrdenados, cola.getQuantum(), tiempoActual);
                case "SJF" -> tiempoActual = ejecutarSJF(procesosOrdenados, tiempoActual);
                default -> System.out.println("Esquema desconocido en la cola " + cola.getNivel());
            }
        }
    }

    // Round Robin (simulación real del quantum)
    private int ejecutarRoundRobin(Queue<Proceso> procesos, int quantum, int tiempoActual) {
        List<Proceso> lista = new ArrayList<>(procesos);
        Map<String, Integer> restante = new HashMap<>();
        Map<String, Boolean> iniciado = new HashMap<>();

        for (Proceso p : lista) {
            restante.put(p.getEtiqueta(), p.getBurstTime());
            iniciado.put(p.getEtiqueta(), false);
        }

        int tiempo = tiempoActual;
        boolean terminado = false;

        while (!terminado) {
            terminado = true;

            for (Proceso p : lista) {
                int tiempoRestante = restante.get(p.getEtiqueta());

                if (tiempoRestante > 0) {
                    terminado = false;

                    // Primera vez que se ejecuta: tiempo de respuesta
                    if (!iniciado.get(p.getEtiqueta())) {
                        iniciado.put(p.getEtiqueta(), true);
                        p.setResponseTime(tiempo - p.getArrivalTime());
                    }

                    // Ejecutar quantum o lo que reste
                    int usoCPU = Math.min(quantum, tiempoRestante);
                    tiempo += usoCPU;
                    restante.put(p.getEtiqueta(), tiempoRestante - usoCPU);

                    // Si el proceso termina
                    if (restante.get(p.getEtiqueta()) == 0) {
                        p.setCompletionTime(tiempo);
                        p.setTurnAroundTime(tiempo - p.getArrivalTime());
                        p.setWaitingTime(p.getTurnAroundTime() - p.getBurstTime());
                    }
                }
            }
        }
        return tiempo;
    }

    // SJF (Shortest Job First con tiempos de llegada)
    private int ejecutarSJF(Queue<Proceso> procesos, int tiempoActual) {
        List<Proceso> lista = new ArrayList<>(procesos);
        lista.sort(Comparator.comparingInt(Proceso::getArrivalTime));

        int tiempo = tiempoActual;
        List<Proceso> listaListos = new ArrayList<>();

        while (!lista.isEmpty() || !listaListos.isEmpty()) {
            // Añadir procesos que ya llegaron
            Iterator<Proceso> it = lista.iterator();
            while (it.hasNext()) {
                Proceso p = it.next();
                if (p.getArrivalTime() <= tiempo) {
                    listaListos.add(p);
                    it.remove();
                }
            }

            if (!listaListos.isEmpty()) {
                // Seleccionar el proceso con menor Burst Time
                listaListos.sort(Comparator.comparingInt(Proceso::getBurstTime));
                Proceso actual = listaListos.remove(0);

                if (tiempo < actual.getArrivalTime())
                    tiempo = actual.getArrivalTime();

                int inicio = tiempo;
                tiempo += actual.getBurstTime();
                int fin = tiempo;

                actual.setCompletionTime(fin);
                actual.setTurnAroundTime(fin - actual.getArrivalTime());
                actual.setWaitingTime(actual.getTurnAroundTime() - actual.getBurstTime());
                actual.setResponseTime(actual.getWaitingTime());
            } else {
                tiempo++; // Avanza el tiempo si no hay procesos listos
            }
        }
        return tiempo;
    }
}
