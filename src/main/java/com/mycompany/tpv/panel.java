/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.tpv;

import com.mycompany.tpv.componentes.Categoria;
import com.mycompany.tpv.componentes.PanelCategoria;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractCellEditor;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

/**
 *
 * @author adrian
 */
public class panel extends javax.swing.JFrame {

     private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(panel.class.getName());

    public PanelCategoria PanelCategoria; // tu panel contenedor principal
public Map<String, PanelCategoria> mapaCategorias = new HashMap<>();

    public static DefaultTableModel modelo;
    public static categoriaXML categoriaXML = new categoriaXML("categorias.xml");

    
    
    
    public panel() {
        initComponents();
        cargarCategoriasDesdeXML();
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                redimensionarProductos();
            }
        });

        String[] columnas = {"Cantidad", "Producto", "Precio/Unidad", "Total", "Editar"};
        modelo = new DefaultTableModel(null, columnas);
        jTable1.setModel(modelo);

// Formateador a 2 decimales
        DecimalFormat df = new DecimalFormat("#0.00");

// Renderer personalizado
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(df.format(value));
                } else {
                    super.setValue(value);
                }
            }
        };

// Aplicar renderer a las columnas "Precio/Unidad" y "Total"
        jTable1.getColumnModel().getColumn(2).setCellRenderer(renderer); // Precio/Unidad
        jTable1.getColumnModel().getColumn(3).setCellRenderer(renderer); // Total

        PlusMinusCell pm = new PlusMinusCell();
        jTable1.getColumnModel().getColumn(4).setCellRenderer(pm);
        jTable1.getColumnModel().getColumn(4).setCellEditor(pm);

        modelo.addTableModelListener(e -> actualizarSuma());

    }

private void cargarCategoriasDesdeXML() {
    List<Categoria> categorias = categoriaXML.cargarCategorias(this);

    for (Categoria cat : categorias) {
        String nombreCat = cat.getName(); 
        
        // --- FIX: SEGURIDAD DE NOMBRE ---
        // A veces al cargar, el 'Name' interno puede venir nulo aunque el texto esté bien.
        // Esto asegura que el botón tenga un nombre válido para buscar su panel después.
        if (nombreCat == null || nombreCat.isEmpty()) {
            nombreCat = cat.jLabel1.getText();
            cat.setName(nombreCat);
        }

        // --- FIX: LISTENER COMPLETO ---
        // Creamos un listener y se lo pegamos a TODOS los componentes del botón.
        // Así, hagas clic en el texto o en el color de fondo, funcionará.
        java.awt.event.MouseAdapter listenerClick = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                seleccionarCategoria(cat);
            }
        };

        cat.addMouseListener(listenerClick);          // 1. Al contenedor principal
        cat.jLabel1.addMouseListener(listenerClick);  // 2. A la etiqueta de texto
        if (cat.jPanel1 != null) {
            cat.jPanel1.addMouseListener(listenerClick); // 3. Al panel de color (el fondo)
        }
        // -----------------------------

        // 2. Añadimos la categoría visual al menú lateral (jPanel6)
        jPanel6.add(cat);
        cat.setVisible(true);

        // 3. Verificamos si existe su panel de productos (PanelCategoria) en el centro
        PanelCategoria pc = getPanelCategoriaPorNombre(nombreCat);
        
        if (pc == null) {
            // Si no existe (es lo normal al abrir la app), lo creamos
            pc = new PanelCategoria(nombreCat); 
            pc.setName(nombreCat); // ¡Crucial para que findComponent o tu mapa funcionen!
            
            jPanel7.add(pc);
            pc.setVisible(false); // Empieza oculto
            
            // Lo guardamos en tu mapa para acceso rápido
            mapaCategorias.put(nombreCat, pc); 
        }
    }
    
    // 4. Refrescamos la interfaz para asegurar que se pinten los botones
    jPanel6.revalidate();
    jPanel6.repaint();
    jPanel7.revalidate();
    jPanel7.repaint();

    // 5. Opcional: Seleccionar automáticamente la primera categoría al iniciar
    if (!categorias.isEmpty()) {
        seleccionarCategoria(categorias.get(0));
    }
    }

    public PanelCategoria getPanelCategoriaPorNombre(String nombre) {
if (nombre == null) return null;
    return mapaCategorias.get(nombre);
    }

    class PlusMinusCell extends AbstractCellEditor implements TableCellEditor, TableCellRenderer {

        private JPanel panel = new JPanel();
        private JButton btnMinus = new JButton();
        private JButton btnPlus = new JButton();
        private int row;

        public PlusMinusCell() {
            panel.setLayout(new GridLayout(1, 2));

            // símbolo grande y centrado
            btnMinus.setText("−");
            btnPlus.setText("+");

            btnMinus.setFont(new Font("Arial", Font.BOLD, 20));
            btnPlus.setFont(new Font("Arial", Font.BOLD, 20));

            // elimina bordes y espacios para que entren bien
            btnMinus.setMargin(new Insets(0, 0, 0, 0));
            btnPlus.setMargin(new Insets(0, 0, 0, 0));

            btnMinus.setFocusable(false);
            btnPlus.setFocusable(false);

            panel.add(btnMinus);
            panel.add(btnPlus);

            btnMinus.addActionListener(e -> modificarCantidad(-1));
            btnPlus.addActionListener(e -> modificarCantidad(1));
        }

        private void modificarCantidad(int inc) {
            int cantidad = Integer.parseInt(panel.this.modelo.getValueAt(row, 0).toString());
            cantidad += inc;

            // si cantidad llega a 0 → BORRAR FILA
            if (cantidad <= 0) {
                panel.this.modelo.removeRow(row);

                // 🔥 IMPORTANTE: refrescar editores/renderers
                SwingUtilities.invokeLater(() -> {
                    jTable1.repaint();
                    jTable1.revalidate();
                });

                fireEditingStopped();
                return;
            }

            // actualizar cantidad y total
            double precio = Double.parseDouble(panel.this.modelo.getValueAt(row, 2).toString());
            double total = cantidad * precio;

// Redondear a 2 decimales
            total = Math.round(total * 100.0) / 100.0;

            panel.this.modelo.setValueAt(cantidad, row, 0);
            panel.this.modelo.setValueAt(total, row, 3); // ya con máximo 2 decimales

            panel.this.modelo.setValueAt(cantidad, row, 0);
            panel.this.modelo.setValueAt(total, row, 3);

            fireEditingStopped();
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            return panel;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return panel;
        }
    }

    public static Producto getProductoPorNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        // recorremos todos los PanelCategoria que hay en jPanel7
        for (Component c : jPanel7.getComponents()) {
            if (c instanceof PanelCategoria) {
                PanelCategoria pc = (PanelCategoria) c;
                // IMPORTANTE: jPanel2 debe ser accesible (public) o proporcionar un getter.
                if (pc.jPanel2 == null) {
                    continue;
                }
                for (Component pComp : pc.jPanel2.getComponents()) {
                    if (pComp instanceof Producto) {
                        Producto prod = (Producto) pComp;
                        // usa getNombre() (asegúrate de que existe y es público)
                        if (nombre.equals(prod.getNombre())) {
                            return prod;
                        }
                    }
                }
            }
        }
        return null;
    }

    private void actualizarSuma() {
        double suma = 0.0;

        for (int i = 0; i < jTable1.getRowCount(); i++) {
            Object valor = jTable1.getValueAt(i, 3); // Columna "Total" = índice 3
            if (valor != null && !valor.toString().isEmpty()) {
                try {
                    suma += Double.parseDouble(valor.toString());
                } catch (NumberFormatException ex) {
                    // Ignorar valores no numéricos para evitar errores
                }
            }
        }

        jLabel2.setText(String.valueOf(suma));
    }

    public static String CategoriaActual;

    private void redimensionarProductos() {
        if (PanelCategoria == null || PanelCategoria.jPanel2 == null) {
            return;
        }

        Dimension contenedor = PanelCategoria.jPanel2.getSize();

        for (Component c : PanelCategoria.jPanel2.getComponents()) {
            try {
                // Llama al método "redimensionar(Dimension)" de cualquier componente que lo tenga
                java.lang.reflect.Method m = c.getClass().getMethod("redimensionar", Dimension.class);
                m.invoke(c, contenedor);
            } catch (NoSuchMethodException ex) {
                // El componente no tiene redimensionar(), lo ignoramos
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        PanelCategoria.jPanel2.revalidate();
        PanelCategoria.jPanel2.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel6 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel7 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));
        jPanel2.setMaximumSize(new java.awt.Dimension(150, 652));
        jPanel2.setMinimumSize(new java.awt.Dimension(150, 652));
        jPanel2.setPreferredSize(new java.awt.Dimension(150, 652));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 204, 204));
        jPanel4.setMaximumSize(new java.awt.Dimension(130, 130));
        jPanel4.setMinimumSize(new java.awt.Dimension(130, 130));
        jPanel4.setPreferredSize(new java.awt.Dimension(130, 130));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jButton1.setText("Categoria");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 40, 90, -1));

        jButton2.setText("Producto");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 80, 90, -1));

        jPanel2.add(jPanel4, java.awt.BorderLayout.PAGE_END);

        jPanel5.setBackground(new java.awt.Color(255, 255, 204));
        jPanel5.setMaximumSize(new java.awt.Dimension(150, 552));
        jPanel5.setMinimumSize(new java.awt.Dimension(150, 552));
        jPanel5.setLayout(new java.awt.CardLayout());

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setMaximumSize(new java.awt.Dimension(150, 552));
        jPanel6.setLayout(new javax.swing.BoxLayout(jPanel6, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane1.setViewportView(jPanel6);

        jPanel5.add(jScrollPane1, "card2");

        jPanel2.add(jPanel5, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setMaximumSize(new java.awt.Dimension(450, 700));
        jPanel3.setMinimumSize(new java.awt.Dimension(450, 700));
        jPanel3.setPreferredSize(new java.awt.Dimension(450, 700));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(204, 204, 204));
        jPanel8.setMaximumSize(new java.awt.Dimension(300, 700));
        jPanel8.setMinimumSize(new java.awt.Dimension(300, 700));
        jPanel8.setPreferredSize(new java.awt.Dimension(200, 100));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Total:");
        jPanel8.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 20, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("0");
        jPanel8.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 20, 100, 30));

        jButton3.setText("Factura");
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton3MouseClicked(evt);
            }
        });
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel8.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 60, -1, -1));

        jPanel3.add(jPanel8, java.awt.BorderLayout.PAGE_END);

        jScrollPane2.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane2.setMaximumSize(new java.awt.Dimension(500, 700));
        jScrollPane2.setMinimumSize(new java.awt.Dimension(500, 700));
        jScrollPane2.setPreferredSize(new java.awt.Dimension(500, 700));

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
        jScrollPane2.setViewportView(jTable1);

        jPanel3.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.LINE_END);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setMaximumSize(new java.awt.Dimension(700, 652));
        jPanel7.setMinimumSize(new java.awt.Dimension(700, 652));
        jPanel7.setPreferredSize(new java.awt.Dimension(700, 652));
        jPanel7.setLayout(new javax.swing.OverlayLayout(jPanel7));
        jPanel1.add(jPanel7, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        formulario_categoria fc = new formulario_categoria(this, true, this);
        fc.setLocationRelativeTo(null);
        fc.setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        formulario_producto form = new formulario_producto(
                (java.awt.Frame) SwingUtilities.getWindowAncestor(this), // el JFrame principal
                true, // modal
                Categoria.categoriaActiva, // la categoría actual seleccionada
                panel.this // referencia al panel principal
        );
        form.setLocationRelativeTo(null);
        form.setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MouseClicked
        FacturaExporter.generarPDFdesdeHTML(jTable1);

    }//GEN-LAST:event_jButton3MouseClicked

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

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

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new panel().setVisible(true));
    }

    private static void resizeAllLabels(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel) {
                JLabel label = (JLabel) c;
                Icon icon = label.getIcon();
                if (icon instanceof ImageIcon) {
                    ImageIcon im = (ImageIcon) icon;
                    Image image = im.getImage();
                    Image newImage = image.getScaledInstance(label.getWidth(), label.getHeight(), Image.SCALE_SMOOTH);
                    ImageIcon newIcon = new ImageIcon(newImage);
                    label.setIcon(newIcon);
                }
            } else if (c instanceof Container) {
                resizeAllLabels((Container) c);
            }
        }
    }
    
    public void eliminarCategoriaActiva(String nombreCategoria) {
    Categoria categoriaAEliminar = null;

    // Buscar la categoría en jPanel6
    for (Component c : jPanel6.getComponents()) {
        if (c instanceof Categoria && nombreCategoria.equals(((Categoria)c).getNombre())) {
            categoriaAEliminar = (Categoria) c;
            break;
        }
    }

    if (categoriaAEliminar != null) {
        jPanel6.remove(categoriaAEliminar);
        jPanel6.revalidate();
        jPanel6.repaint();
    }

    // Buscar y eliminar el PanelCategoria correspondiente en jPanel7
    PanelCategoria panelCatAEliminar = getPanelCategoriaPorNombre(nombreCategoria);
    if (panelCatAEliminar != null) {
        jPanel7.remove(panelCatAEliminar);
        jPanel7.revalidate();
        jPanel7.repaint();
    }

    // Actualizar el XML
this.guardarCategoriasEnXML();
}

    public void mostrarPanelCategoria(String nombreCategoria) {
    for (Component comp : jPanel7.getComponents()) {
        if (comp instanceof PanelCategoria) {
            PanelCategoria pc = (PanelCategoria) comp;
            pc.setVisible(pc.getCategoryName().equals(nombreCategoria));
        }
    }

    PanelCategoria pc = getPanelCategoriaPorNombre(nombreCategoria);
    if (pc != null) {
        jPanel7.setComponentZOrder(pc, 0);
        jPanel7.revalidate();
        jPanel7.repaint();
    }

    CategoriaActual = nombreCategoria;
    System.out.println("Mostrando PanelCategoria: " + nombreCategoria);
}
    
    public void seleccionarCategoria(Categoria cat) {
if (Categoria.categoriaActiva != null && Categoria.categoriaActiva != cat) {
        // Al anterior le devolvemos su color original
        if (Categoria.categoriaActiva.jPanel1 != null) {
            Categoria.categoriaActiva.jPanel1.setBackground(Categoria.categoriaActiva.colorOriginal);
        }
    }
    
    // Al nuevo lo ponemos rojo para indicar selección
    Categoria.categoriaActiva = cat;
    if (cat.jPanel1 != null) {
        cat.jPanel1.setBackground(Color.RED);
    }
    
    String nombreCategoria = cat.getName();
    CategoriaActual = nombreCategoria;

    // 2. RECUPERAR EL PANEL DE PRODUCTOS DEL MAPA
    com.mycompany.tpv.componentes.PanelCategoria panelA_Mostrar = mapaCategorias.get(nombreCategoria);
    
    // Si no está en el mapa, buscamos por si acaso en los componentes
    if (panelA_Mostrar == null) {
        for(java.awt.Component c : jPanel7.getComponents()) {
            if (c instanceof com.mycompany.tpv.componentes.PanelCategoria && nombreCategoria.equals(c.getName())) {
                panelA_Mostrar = (com.mycompany.tpv.componentes.PanelCategoria) c;
                mapaCategorias.put(nombreCategoria, panelA_Mostrar);
                break;
            }
        }
    }

    // 3. LIMPIEZA Y MOSTRADO (AQUÍ ESTÁ EL TRUCO DEL COLOR)
    jPanel7.removeAll(); // Borramos todo lo anterior
    
    if (panelA_Mostrar != null) {
        // 🔥 ESTA ES LA LÍNEA NUEVA DEL PASO 2:
        // Forzamos al panel central a tener el color ORIGINAL de la categoría.
        // Así, aunque se guardara mal, aquí lo corregimos visualmente al instante.
        if (cat.colorOriginal != null) {
             panelA_Mostrar.jPanel1.setBackground(cat.colorOriginal);
        }

        jPanel7.add(panelA_Mostrar);
        panelA_Mostrar.setVisible(true);
        
        // Forzamos repintado de productos
        if (panelA_Mostrar.jPanel2 != null) {
            panelA_Mostrar.jPanel2.revalidate();
            panelA_Mostrar.jPanel2.repaint();
        }
    } else {
        // Si no existe, creamos uno nuevo
        com.mycompany.tpv.componentes.PanelCategoria nuevo = new com.mycompany.tpv.componentes.PanelCategoria(nombreCategoria);
        nuevo.setName(nombreCategoria);
        
        // Aquí también aplicamos el color original
        if (cat.colorOriginal != null) {
            nuevo.jPanel1.setBackground(cat.colorOriginal);
        }
        
        mapaCategorias.put(nombreCategoria, nuevo);
        jPanel7.add(nuevo);
    }

    // 4. Refresco final
    jPanel7.revalidate();
    jPanel7.repaint();
}
    
    public void guardarCategoriasEnXML() {
categoriaXML.guardarCategorias(this);
}
    

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    public static javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    public static javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    public static javax.swing.JPanel jPanel5;
    public static javax.swing.JPanel jPanel6;
    public static javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    public static javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
