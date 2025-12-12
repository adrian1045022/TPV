/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.tpv;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 *
 * @author adrian
 */
public class Producto extends javax.swing.JPanel {

    /**
     * Creates new form producto
     */
    public int cantidad = 1;
    private String nombre;
    private float precio;
    private String categoria; // nueva variable
    private String rutaImagen;

    
    
    
    public Producto(String nombre, float precio, String categoria) {
        this.nombre = nombre;
    this.precio = precio;
    this.categoria = categoria;
    initComponents();
    

        // Configuración de BorderLayout y asignación de texto
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        jPanel1.add(jLabel1, java.awt.BorderLayout.CENTER);
        jPanel1.add(jLabel2, java.awt.BorderLayout.NORTH);
        jPanel1.add(jLabel3, java.awt.BorderLayout.SOUTH);

        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel3.setHorizontalAlignment(SwingConstants.CENTER);

        jLabel2.setText(nombre);
        jLabel3.setText(precio + " €");
        jLabel2.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // margen opcional

        // Imagen en el centro
        jPanel1.add(jLabel1, java.awt.BorderLayout.CENTER);
        // Nombre arriba
        jPanel1.add(jLabel2, java.awt.BorderLayout.NORTH);
        // Precio abajo
        jPanel1.add(jLabel3, java.awt.BorderLayout.SOUTH);

        // Centrar contenido de los labels
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setVerticalAlignment(SwingConstants.CENTER);
        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel3.setHorizontalAlignment(SwingConstants.CENTER);

        // Asignar texto
        jLabel2.setText(nombre);
        jLabel3.setText(precio + " €");
jLabel2.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        // Listener de click
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);

                if (existe(nombre)) {
                    for (int i = 0; i < panel.modelo.getRowCount(); i++) {
                        if (panel.modelo.getValueAt(i, 1).equals(nombre)) {
                            int cantidadActual = Integer.parseInt(panel.jTable1.getValueAt(i, 0).toString());
                            int nuevaCantidad = cantidadActual + 1;

                            panel.modelo.setValueAt(nuevaCantidad, i, 0);
                            panel.modelo.setValueAt(nuevaCantidad * precio, i, 3);
                        }
                    }
                } else {
                    panel.modelo.addRow(new Object[]{1, nombre, precio, precio});
                }

                panel.jPanel3.revalidate();
                panel.jPanel3.repaint();
            }
        });

        // 🔹 Ajuste de tamaños de jPanel1 y jLabel1 (opcional)
        SwingUtilities.invokeLater(() -> {
            Dimension d = panel.jPanel7.getSize();
            if (d.width == 0 || d.height == 0) {
                d = panel.jPanel7.getPreferredSize();
            }

            int newWidth = (d.width - 27) / 4;
            int newHeight = d.height / 4;

            jPanel1.setPreferredSize(new Dimension(newWidth, newHeight));
            this.setPreferredSize(new Dimension(newWidth, newHeight));

            // Ajustar tamaño de la imagen
            int labelWidth = newWidth - 20; // margen horizontal
            int labelHeight = (newHeight / 2) - 10; // mitad del alto
            jLabel1.setPreferredSize(new Dimension(labelWidth, labelHeight));
        });
    }

    // ---------------------------------------------------------
    // PEGA ESTO DENTRO DE TU CLASE PRODUCTO
    // ---------------------------------------------------------

public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
        cargarImagenVisualmente();
    }

    public void cargarImagenVisualmente() {
        if (this.rutaImagen == null || this.rutaImagen.isEmpty()) return;

        SwingUtilities.invokeLater(() -> {
            try {
                java.io.File f = new java.io.File(rutaImagen);
                if (!f.exists()) return;

                // Usamos el tamaño actual del componente. 
                // Si aún no se ha pintado, usamos 150x150 por defecto.
                int targetW = jLabel1.getWidth();
                int targetH = jLabel1.getHeight();
                
                if (targetW < 20) targetW = 130; // Margen de seguridad
                if (targetH < 20) targetH = 100;

                ImageIcon iconOriginal = new javax.swing.ImageIcon(rutaImagen);
                Image img = iconOriginal.getImage();

                // Lógica para no deformar la imagen (Aspect Ratio)
                float ratioImg = (float) iconOriginal.getIconWidth() / iconOriginal.getIconHeight();
                float ratioLabel = (float) targetW / targetH;

                int finalW = targetW;
                int finalH = targetH;

                if (ratioImg > ratioLabel) {
                    finalH = (int) (targetW / ratioImg);
                } else {
                    finalW = (int) (targetH * ratioImg);
                }

                Image imgEscalada = img.getScaledInstance(finalW, finalH, java.awt.Image.SCALE_SMOOTH);
                
                jLabel1.setIcon(new javax.swing.ImageIcon(imgEscalada));
                jLabel1.setText(""); 
                
            } catch (Exception e) {
                System.out.println("Error cargando imagen: " + rutaImagen);
            }
        });
    }
        
    public boolean existe(String nombre) {
        for (int i = 0; i < panel.modelo.getRowCount(); i++) {
            if (panel.modelo.getValueAt(i, 1).equals(nombre)) {
                return true;
            }
        }
        return false;
    }
    public String getNombre() {
        return nombre;
    }

    // Getter para obtener el precio del producto si necesitas
    public float getPrecio() {
        return precio;
    }
    
    public String getCategoria() {
    return categoria;
}

// Setter (opcional)
public void setCategoria(String categoria) {
    this.categoria = categoria;
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0, 0, 0));
        setMaximumSize(new java.awt.Dimension(150, 150));
        setMinimumSize(new java.awt.Dimension(150, 150));
        setPreferredSize(new java.awt.Dimension(150, 150));

        jPanel1.setBackground(new java.awt.Color(255, 51, 102));
        jPanel1.setMaximumSize(new java.awt.Dimension(50, 50));
        jPanel1.setMinimumSize(new java.awt.Dimension(50, 50));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jLabel2.setText("Producto");
        jPanel1.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        jLabel1.setText("aa");
        jLabel1.setMaximumSize(new java.awt.Dimension(50, 50));
        jLabel1.setMinimumSize(new java.awt.Dimension(50, 50));
        jLabel1.setPreferredSize(new java.awt.Dimension(50, 50));
        jPanel1.add(jLabel1, java.awt.BorderLayout.CENTER);

        jLabel3.setText("Precio");
        jPanel1.add(jLabel3, java.awt.BorderLayout.PAGE_END);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    public static javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
