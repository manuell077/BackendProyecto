
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Deudores {
   private String nombreCliente;
    private int deuda;
  
    
     public Deudores(String nombreCliente, int deuda) {
        this.nombreCliente = nombreCliente;
        this.deuda = deuda;
    }
    
    public String getNombreCliente() {
        return nombreCliente;
    }
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }
    public int getDeuda() {
        return deuda;
    }
    public void setDeuda(int deuda) {
        this.deuda = deuda;
    }  
} 
