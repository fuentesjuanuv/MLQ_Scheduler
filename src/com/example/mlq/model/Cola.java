package com.example.mlq.model;

import java.util.LinkedList;
import java.util.Queue;

public class Cola {
    private int nivel;
    private String esquema;  // RR(1), RR(3), SJF
    private int quantum;
    private Queue<Proceso> procesos;

    public Cola(int nivel, String esquema, int quantum) {
        this.nivel = nivel;
        this.esquema = esquema;
        this.quantum = quantum;
        this.procesos = new LinkedList<>();
    }

    public void agregarProceso(Proceso p) {
        procesos.add(p);
    }

    public Queue<Proceso> getProcesos() { 
        return procesos;
    }
    
    public String getEsquema() { 
        return esquema;
    }
    
    public int getQuantum() { 
        return quantum;
    }
    
    public int getNivel() { 
        return nivel;
    }
}
