/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.File;
import java.util.ArrayList;

public class Archivos {

    public static void buscar(File carpeta, String nombre, ArrayList<File> salida) {
        if (carpeta == null || !carpeta.isDirectory()) {
            return;
        }
        File[] hijos = carpeta.listFiles();
        if (hijos == null) {
            return;
        }
        for (File hijo : hijos) {
            if (hijo.isDirectory()) {
                buscar(hijo, nombre, salida);
            } else if (hijo.getName().equals(nombre)) {
                salida.add(hijo);
            }
        }
    }
}