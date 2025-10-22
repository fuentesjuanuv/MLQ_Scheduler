package com.example.mlq.model;

import java.io.*;
import java.util.*;

public class ArchivoManager {

    // Lee el archivo de entrada
    public static List<Proceso> leerProcesos(String rutaArchivo) {
        List<Proceso> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.startsWith("#") || linea.trim().isEmpty()) continue;

                String[] partes = linea.split(";");
                String etiqueta = partes[0].trim();
                int bt = Integer.parseInt(partes[1].trim());
                int at = Integer.parseInt(partes[2].trim());
                int q = Integer.parseInt(partes[3].trim());
                int pr = Integer.parseInt(partes[4].trim());

                lista.add(new Proceso(etiqueta, bt, at, q, pr));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // Crea el archivo de salida
    public static void escribirSalida(String ruta, List<Proceso> procesos) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            bw.write("#Etiqueta;BT;AT;Q;Pr;WT;CT;RT;TAT\n");
            double sumWT = 0, sumCT = 0, sumRT = 0, sumTAT = 0;

            for (Proceso p : procesos) {
                bw.write(p.toString() + "\n");
                sumWT += p.getWaitingTime();
                sumCT += p.getCompletionTime();
                sumRT += p.getResponseTime();
                sumTAT += p.getTurnAroundTime();
            }

            int n = procesos.size();
            bw.write(String.format("WT=%.2f; CT=%.2f; RT=%.2f; TAT=%.2f;",
                    sumWT / n, sumCT / n, sumRT / n, sumTAT / n));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
