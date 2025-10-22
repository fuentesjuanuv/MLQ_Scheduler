package com.example.mlq;

import com.example.mlq.model.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        // Lee procesos desde archivo
        List<Proceso> procesos = ArchivoManager.leerProcesos("src/mlq002.txt");

        // Crea colas según el esquema (RR(1), RR(3), SJF)
        Cola cola1 = new Cola(1, "RR", 1);
        Cola cola2 = new Cola(2, "RR", 3);
        Cola cola3 = new Cola(3, "SJF", 0);

        // Asigna procesos a sus colas
        for (Proceso p : procesos) {
            switch (p.getQueue()) {
                case 1 -> cola1.agregarProceso(p);
                case 2 -> cola2.agregarProceso(p);
                case 3 -> cola3.agregarProceso(p);
                default -> System.out.println("Cola desconocida: " + p.getEtiqueta());
            }
        }

        // Crear planificador
        List<Cola> colas = Arrays.asList(cola1, cola2, cola3);
        PlanificadorMLQ planificador = new PlanificadorMLQ(colas);

        // Ejecutar simulación
        planificador.ejecutar();

        // Escribir salida
        ArchivoManager.escribirSalida("salida_mlq.txt", procesos);

        System.out.println("Procesos completados, abre el archivo 'salida_mlq.txt' para ver los resultados");
    }
}
