/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ComplejoDeportivo;

import javax.swing.JOptionPane;

/**
 *
 * @author Romina Tarazona
 */
public class GestionCancha 
{
    private Cancha[] Canchas;
    private int conta;

    public GestionCancha() {
        Canchas = new Cancha[20];// SUPUESTO: tamaño del arreglo
        conta = 0;
    }

    public int getConta() {
        return conta;
    }

    public void setConta(int conta) {
        this.conta = conta;
    }
    
    public Cancha get(int i) 
    { 
     return Canchas[i]; 
    }
    
    public void ingresar(Cancha ref)
    {
        if (ref.getCodigo() == null || ref.getCodigo().isEmpty() || ref.getNombre().isEmpty() || ref.getTarifaB() <= 0)
       {
        JOptionPane.showMessageDialog(null, "Codigo, nombre y tarifa base (mayor a 0) son datos obligatorios");
        return;
       }
        for(int i=0;i<conta;i++)
       {
           if(ref.getCodigo().equalsIgnoreCase(Canchas[i].getCodigo()))
          {
            JOptionPane.showMessageDialog(null, "Codigo de cancha existente");
            return;
          }
       }
    
 
        
        if (conta < Canchas.length) 
        {
            Canchas[conta] = ref;
            conta++;
        } 
        else 
        {
            JOptionPane.showMessageDialog(null, "Cantidad de registros excedida");
        }
    }
 
 
    public void eliminar(String codigo)
    {
        int pos = buscarPosPorCodigo(codigo);

        if (pos == -1) 
        {
            JOptionPane.showMessageDialog(null, "No se encontro registro");
        } 
        else 
        {
            for (int i = pos; i < conta - 1; i++) 
            {
                Canchas[i] = Canchas[i + 1];
            }

            Canchas[conta - 1] = null;
            conta--;

            JOptionPane.showMessageDialog(null, "Registro de cancha eliminado");
        }
    }
    
    public boolean Modificar(String codigo, String nombre, double tarifaB, String estado, String tipo) 
    {
        int pos = buscarPosPorCodigo(codigo);

        if (pos == -1) 
        {
            return false;
        }

        Cancha can;

        if (tipo.equals("Fútbol 5"))
        {
            can = new Fut5(estado, nombre, Canchas[pos].getHorario());
        } 
        else if (tipo.equals("Fútbol 7")) 
        {
            can = new Fut7(estado, nombre, Canchas[pos].getHorario());
        } 
        else
        {
            can = new Fut11(estado, nombre, Canchas[pos].getHorario());
        }

        can.setCodigo(codigo);
        can.setTarifaB(tarifaB);

        Canchas[pos] = can;

        return true;
    }

    public int buscarPosPorCodigo(String codigo) 
    {
        for (int i = 0; i < conta; i++) 
        {
            if (Canchas[i].getCodigo().equalsIgnoreCase(codigo)) 
            {
                return i;
            }
        }
        return -1;
    }
    
    public void BUSCAR(String codigo)
    {
        
        boolean encontrar=false;
        for(int i=0;i<conta;i++)
        {
            if(Canchas[i].getCodigo().equals(codigo))
            {
                encontrar=true;
                break;
            }
        }
        if(encontrar)
        {
          JOptionPane.showMessageDialog(null, "Si esta ingresado.");
        }
       
        else
        {
         JOptionPane.showMessageDialog(null, "No existe");
        }
    }
    public Cancha obtenerCancha(String codigo) 
    {
    for (int i = 0; i < conta; i++)
    {
        if (Canchas[i].getCodigo().equalsIgnoreCase(codigo))
        {
            return Canchas[i];
        }
    }
    return null;
    }

}

    

