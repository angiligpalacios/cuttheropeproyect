/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
public abstract class Premio extends Figura {

    protected int valor;
    protected boolean tomado;

    public Premio(int x, int y, int radio, int valor) {
        super(x, y, radio);
        this.valor = valor;
        this.tomado = false;
    }

    public abstract int puntos();

    public boolean tomar() {
        if (tomado) {
            return false;
        }
        tomado = true;
        return true;
    }

    public boolean estaTomado() {
        return tomado;
    }

    @Override
    public void mover() {
    }
}