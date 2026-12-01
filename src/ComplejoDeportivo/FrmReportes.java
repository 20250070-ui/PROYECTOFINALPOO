/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ComplejoDeportivo;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Usuario
 */
public class FrmReportes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmReportes.class.getName());
    private GestionCancha gc;
    private GestionReserva gr;
    private DefaultTableModel modelo;
    private int tipoReporte;
    private GestionEmpleado ge;
    private GestionJugador gj;

    /**
     * Creates new form FrmReportes
     */
   public FrmReportes(GestionCancha gc, GestionReserva gr, GestionEmpleado ge, GestionJugador gj)
    {
        initComponents();
        this.gc = gc;
        this.gr = gr;
        this.ge = ge;
        this.gj = gj;
        modelo = new DefaultTableModel();
        modelo.addColumn("Código");
        modelo.addColumn("Cancha");
        modelo.addColumn("Horas Reservadas");
        modelo.addColumn("% Ocupación");
        this.jTable1.setModel(modelo);
    }
    private void CargarTabla(int fechaInicio, int fechaFin) 
    {
        modelo.setRowCount(0);

        int totalHoras = 0;
        int dias = Fecha.aDias(fechaFin) - Fecha.aDias(fechaInicio) + 1;

        for (int i = 0; i < gc.getConta();i++) 
        {
            Cancha cancha = gc.get(i);
            int horas = 0;
            for (int j = 0; j < gr.getContador();j++) 
            {
                Reserva reserva = gr.obtenerreservaPorPosicion(j);
                if (reserva.getCodCancha().equals(cancha.getCodigo())) 
                {
                    if (reserva.getFecha() >= fechaInicio && reserva.getFecha() <= fechaFin)
                    {
                        if (reserva.getEstado().equals("Cancelada") == false) 
                        {
                            horas = horas + reserva.getDuracion();
                        }
                    }
                }
            }

            double porcentaje = (double) horas / (dias * 15) * 100;

            String[] datos = 
            {
                cancha.getCodigo(),
                cancha.getNombre(),
                String.valueOf(horas),
                String.format("%.2f%%", porcentaje)
            };

            modelo.addRow(datos);
            totalHoras = totalHoras + horas;
        }

        int totalHorasDisponibles = gc.getConta() * dias * 15;
        double porcentajeTotal = 0;

        if (totalHorasDisponibles > 0) 
        {
            porcentajeTotal = (double) totalHoras / totalHorasDisponibles * 100;
        }

        this.jLabel4.setText("Total de horas reservadas: " + totalHoras);
        this.jLabel5.setText("Porcentaje total de ocupación: " + String.format("%.2f%%", porcentajeTotal));
    }
    private void CargarProductividad(int fechaInicio, int fechaFin) {
        modelo.setRowCount(0);
        for (int i = 0; i < ge.getConta(); i++) {
            Empleado emp = ge.get(i);

            int reservas = 0;
            int partidos = 0;

            for (int j = 0; j < gr.getContador();j++)
            {
                Reserva r = gr.obtenerreservaPorPosicion(j);

                if (r.getFecha() >= fechaInicio && r.getFecha() <= fechaFin)
                {
                    if (r.getDniRecepcionista() != null && r.getDniRecepcionista().equals(emp.getDni())) 
                    {
                        reservas++;
                    }

                    if (r.getDniEncargado() != null && r.getDniEncargado().equals(emp.getDni())) 
                    {
                        partidos++;
                    }
                }
            }

            String[] datos = {
                emp.getNombre() + " " + emp.getApellido(),
                String.valueOf(reservas),
                String.valueOf(partidos)
            };

            modelo.addRow(datos);
        }
    }

    
    private void CargarJugadoresFrecuentes() 
    {
        modelo.setRowCount(0);

        Jugador[] jugadores = new Jugador[gj.getConta()];

        for (int i = 0; i < gj.getConta(); i++) 
        {
            jugadores[i] = gj.get(i);
        }

        // Ordenar de mayor a menor cantidad de reservas finalizadas
        for (int i = 0; i < gj.getConta() - 1; i++) {
            for (int j = i + 1; j < gj.getConta(); j++) {
                if (jugadores[i].getReservas() < jugadores[j].getReservas()) {
                    Jugador auxiliar = jugadores[i];
                    jugadores[i] = jugadores[j];
                    jugadores[j] = auxiliar;
                }
            }
        }

        for (int i = 0; i < gj.getConta(); i++) {
            String[] datos = {
                jugadores[i].getDni(),
                jugadores[i].getNombre() + " " + jugadores[i].getApellido(),
                String.valueOf(jugadores[i].getReservas())
            };

            modelo.addRow(datos);
        }
    }

    
    private void CargarIngresos(int fechaInicio, int fechaFin) {
        modelo.setRowCount(0);

        double totalAlquiler = 0;
        double totalServicios = 0;
        double totalPaquetes = 0;

        int horasAlquiler = 0;
        int cantidadServicios = 0;
        int cantidadPaquetes = 0;

        for (int i = 0; i < gr.getContador(); i++)
        {
            Reserva r = gr.obtenerreservaPorPosicion(i);

            if (r.getFecha() >= fechaInicio && r.getFecha() <= fechaFin) {
                if (r.getEstado().equals("Finalizada")) {
                    Cancha cancha = gc.obtenerCancha(r.getCodCancha());

                    if (cancha != null) {
                        double alquiler = r.calcularAlquiler(cancha);

                        Jugador jugador = gj.obtenerJugador(r.getDniTitular());
                        double descuento = 0;

                        if (jugador != null) {
                            descuento = jugador.Descuento(alquiler);
                        }

                        totalAlquiler += alquiler - descuento;
                        horasAlquiler += r.getDuracion();
                    }

                    for (int j = 0; j < r.getContadorServicios(); j++) {
                        totalServicios += r.Servicio(j).subtotal();
                        cantidadServicios += r.Servicio(j).getCantidad();
                    }

                    for (int j = 0; j < r.getContadorPaquetes(); j++) {
                        totalPaquetes += r.Paquete(j).subtotal();
                        cantidadPaquetes += r.Paquete(j).getCantidad();
                    }
                }
            }
        }

        modelo.addRow(new String[]{
            "Alquiler de canchas",
            String.valueOf(horasAlquiler),
            String.format("%.2f", totalAlquiler)
        });

        modelo.addRow(new String[]{
            "Servicios adicionales",
            String.valueOf(cantidadServicios),
            String.format("%.2f", totalServicios)
        });

        modelo.addRow(new String[]{
            "Paquetes promocionales",
            String.valueOf(cantidadPaquetes),
            String.format("%.2f", totalPaquetes)
        });

        double totalIngresos = totalAlquiler + totalServicios + totalPaquetes;

        modelo.addRow(new String[]{
            "TOTAL DE INGRESOS",
            "-",
            String.format("%.2f", totalIngresos)
        });
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton5 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("REPORTES GERENCIALES");

        jButton1.setText("Ocupacion por Cancha");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Productividad del Personal");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Jugadores Frecuentes");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Ingresos");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Fecha Incial: ");

        jTextField1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Fecha Final:");

        jButton5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton5.setText("Generar Reporte");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Total de Horas Reservadas:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Porcentaje Total de Ocupacion:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(59, 59, 59)
                        .addComponent(jButton1)
                        .addGap(35, 35, 35)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton2)
                                .addGap(48, 48, 48)
                                .addComponent(jButton3)
                                .addGap(54, 54, 54)
                                .addComponent(jButton4))
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(410, 410, 410)
                        .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(78, 78, 78)
                        .addComponent(jLabel2)
                        .addGap(32, 32, 32)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(66, 66, 66)
                        .addComponent(jLabel3)
                        .addGap(42, 42, 42)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(56, 56, 56)
                        .addComponent(jButton5))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(125, 125, 125)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 680, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(92, 92, 92)
                        .addComponent(jLabel4)
                        .addGap(215, 215, 215)
                        .addComponent(jLabel5)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton1)
                            .addComponent(jButton4)
                            .addComponent(jButton2)
                            .addComponent(jButton3)))
                    .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5))
                .addGap(36, 36, 36)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 312, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
         if (tipoReporte == 0) 
        {
            JOptionPane.showMessageDialog(this, "Seleccione un tipo de reporte");
        } 
         else if (tipoReporte == 3)
         {
            CargarJugadoresFrecuentes();
        } else if (jTextField1.getText().isEmpty() || jTextField2.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese las fechas");
        } else {
            int inicio = Integer.parseInt(jTextField1.getText());
            int fin = Integer.parseInt(jTextField2.getText());

            if (Fecha.esValida(inicio) == false || Fecha.esValida(fin) == false) {
                JOptionPane.showMessageDialog(this, "Ingrese fechas validas");
            } else if (inicio > fin) {
                JOptionPane.showMessageDialog(this, "La fecha inicial no puede ser mayor que la final");
            } else {
                if (tipoReporte == 1) {
                    CargarTabla(inicio, fin);
                } else if (tipoReporte == 2) {
                    CargarProductividad(inicio, fin);
                } else if (tipoReporte == 4) {
                    CargarIngresos(inicio, fin);
                }
            }
        }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        tipoReporte = 1;
        this.jLabel2.setVisible(true);
        this.jLabel3.setVisible(true);
        this.jTextField1.setVisible(true);
        this.jTextField2.setVisible(true);
        this.jButton5.setVisible(true);
        this.jLabel4.setVisible(true);
        this.jLabel5.setVisible(true);

        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        modelo.addColumn("Código");
        modelo.addColumn("Cancha");
        modelo.addColumn("Horas Reservadas");
        modelo.addColumn("% Ocupación");
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        tipoReporte = 2;
        this.jLabel2.setVisible(true);
        this.jLabel3.setVisible(true);
        this.jTextField1.setVisible(true);
        this.jTextField2.setVisible(true);
        this.jButton5.setVisible(true);
        this.jLabel4.setVisible(false);
        this.jLabel5.setVisible(false);
        // Cambiar columnas de la tabla
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        modelo.addColumn("Empleado");
        modelo.addColumn("Reservas Registradas");
        modelo.addColumn("Partidos Supervisados");
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        tipoReporte = 3;
        this.jLabel2.setVisible(false);
        this.jLabel3.setVisible(false);
        this.jTextField1.setVisible(false);
        this.jTextField2.setVisible(false);
        this.jButton5.setVisible(true);
        this.jLabel4.setVisible(false);
        this.jLabel5.setVisible(false);
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        modelo.addColumn("DNI");
        modelo.addColumn("Nombre del Jugador");
        modelo.addColumn("Reservas Finalizadas");
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        tipoReporte = 4;
        this.jLabel2.setVisible(true);
        this.jLabel3.setVisible(true);
        this.jTextField1.setVisible(true);
        this.jTextField2.setVisible(true);
        this.jButton5.setVisible(true);
        this.jLabel4.setVisible(false);
        this.jLabel5.setVisible(false);

        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        modelo.addColumn("Concepto");
        modelo.addColumn("Cantidad");
        modelo.addColumn("Ingreso Total");
    }//GEN-LAST:event_jButton4ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
