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

public class ContrasenaInvalida extends ErrorJuego {
    public ContrasenaInvalida() {
        super(Idioma.claveInvalida());
    }
}