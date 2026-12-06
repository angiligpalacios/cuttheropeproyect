/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope.excepciones;

/**
 *
 * @author ANGILI PALACIOS
 */
import cuttherope.Idioma;

public class ContrasenasNoCoinciden extends ErrorJuego {
    public ContrasenasNoCoinciden() {
        super(Idioma.clavesDistintas());
    }
}