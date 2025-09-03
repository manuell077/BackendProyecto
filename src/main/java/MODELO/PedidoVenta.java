/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class PedidoVenta {
     
    private int idPedido;
    private String fechaEntrega;
    private int valor;

    public PedidoVenta(int idPedido, String fechaEntrega, int valor) {
        this.idPedido = idPedido;
        this.fechaEntrega = fechaEntrega;
        this.valor = valor;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public int getValor() {
        return valor;
    }
}
