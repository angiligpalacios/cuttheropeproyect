/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.Graphics2D;
import java.util.Stack;

public abstract class NivelBase extends Pantalla {

    protected final Stack<String> jugadas = new Stack<>();

    public abstract void iniciar();

    public abstract void actualizar();

    public abstract void dibujar(Graphics2D g);

    public abstract boolean victoria();

    public void aplicar(String evento) {
    }

    protected void anotar(String jugada) {
        jugadas.push(jugada);
        Historial.anotar(jugada);
    }

    protected String deshacer() {
        if (jugadas.isEmpty()) {
            return "";
        }
        Historial.quitar();
        return jugadas.pop();
    }

    protected void pintar(Elemento elemento, Graphics2D g) {
        if (elemento != null) {
            elemento.dibujar(g);
        }
    }

    @Override
    public String nombrePantalla() {
        return "nivel";
    }
}