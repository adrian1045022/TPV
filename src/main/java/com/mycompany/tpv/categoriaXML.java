/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tpv;

import com.mycompany.tpv.componentes.Categoria;
import com.mycompany.tpv.componentes.PanelCategoria;
import java.awt.Color;
import java.awt.Component;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author adrian
 */
public class categoriaXML {

    public categoriaXML(String categoriasxml) {
    }
private static final String FILE_PATH = "categorias.xml";
    // -------------------------
    // GUARDAR CATEGORÍAS
    // -------------------------
    public static void guardarCategorias(panel panelPrincipal) {
try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();
            Element rootElement = doc.createElement("categorias");
            doc.appendChild(rootElement);

            for (Component comp : panelPrincipal.jPanel6.getComponents()) {
                if (comp instanceof Categoria) {
                    Categoria cat = (Categoria) comp;
                    Element categoriaElement = doc.createElement("categoria");
                    categoriaElement.setAttribute("nombre", cat.getName());

                    // Guardar color original
                    int rgb = (cat.colorOriginal != null) ? cat.colorOriginal.getRGB() : cat.jPanel1.getBackground().getRGB();
                    categoriaElement.setAttribute("color", String.valueOf(rgb));

                    PanelCategoria panelCat = panelPrincipal.getPanelCategoriaPorNombre(cat.getName());
                    if (panelCat != null && panelCat.jPanel2 != null) {
                        for (Component pComp : panelCat.jPanel2.getComponents()) {
                            if (pComp instanceof Producto) {
                                Producto prod = (Producto) pComp;
                                Element productoElement = doc.createElement("producto");
                                productoElement.setAttribute("nombre", prod.getNombre());
                                productoElement.setAttribute("precio", String.valueOf(prod.getPrecio()));
                                
                                // --- ESTO ES LO QUE TE FALTABA ---
                                // Sin esto, el XML ignora la imagen
                                if (prod.getRutaImagen() != null) {
                                    productoElement.setAttribute("imagen", prod.getRutaImagen());
                                }
                                // ---------------------------------
                                
                                categoriaElement.appendChild(productoElement);
                            }
                        }
                    }
                    rootElement.appendChild(categoriaElement);
                }
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(FILE_PATH));
            transformer.transform(source, result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------
    // CARGAR CATEGORÍAS
    // -------------------------
public static List<Categoria> cargarCategorias(panel panelPrincipal) {
List<Categoria> listaCategorias = new ArrayList<>();
        try {
            File inputFile = new File(FILE_PATH);
            if (!inputFile.exists()) return listaCategorias;

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();

            NodeList listaNodos = doc.getElementsByTagName("categoria");
            for (int i = 0; i < listaNodos.getLength(); i++) {
                Node nodo = listaNodos.item(i);
                if (nodo.getNodeType() == Node.ELEMENT_NODE) {
                    Element elementoCat = (Element) nodo;
                    String nombre = elementoCat.getAttribute("nombre");
                    
                    Categoria nuevaCategoria = new Categoria(nombre, panelPrincipal);
                    nuevaCategoria.setName(nombre);

                    String colorStr = elementoCat.getAttribute("color");
                    if (colorStr != null && !colorStr.isEmpty()) {
                        try {
                            Color c = new Color(Integer.parseInt(colorStr));
                            nuevaCategoria.jPanel1.setBackground(c);
                            nuevaCategoria.colorOriginal = c; 
                        } catch (Exception e) {}
                    }
                    listaCategorias.add(nuevaCategoria);

                    PanelCategoria panelCat = new PanelCategoria(nombre);
                    panelCat.setName(nombre);
                    if (nuevaCategoria.jPanel1.getBackground() != null) {
                        panelCat.jPanel1.setBackground(nuevaCategoria.jPanel1.getBackground());
                    }

                    panelPrincipal.jPanel7.add(panelCat);
                    panelPrincipal.mapaCategorias.put(nombre, panelCat);
                    panelCat.setVisible(false);

                    NodeList listaProductos = elementoCat.getElementsByTagName("producto");
                    for (int j = 0; j < listaProductos.getLength(); j++) {
                        Node nodoProd = listaProductos.item(j);
                        if (nodoProd.getNodeType() == Node.ELEMENT_NODE) {
                            Element elemProd = (Element) nodoProd;
                            String nombreProd = elemProd.getAttribute("nombre");
                            String precioStr = elemProd.getAttribute("precio");
                            
                            float precio = 0;
                            try { precio = Float.parseFloat(precioStr); } catch(Exception e){}
                            
                            Producto p = new Producto(nombreProd, precio);
                            
                            // --- ESTO TAMBIÉN TE FALTABA ---
                            // Leer la ruta del XML y dársela al producto
                            String rutaImg = elemProd.getAttribute("imagen");
                            if (rutaImg != null && !rutaImg.isEmpty()) {
                                p.setRutaImagen(rutaImg); 
                            }
                            // -------------------------------
                            
                            panelCat.jPanel2.add(p);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return listaCategorias;
    }
    
    


    
    private static void seleccionarCategoria(Categoria cat, PanelCategoria panelCat, panel panelPrincipal) {
    // Desactivar anterior
    if (Categoria.categoriaActiva != null && Categoria.categoriaActiva != cat) {
        Categoria.categoriaActiva.jPanel1.setBackground(Categoria.categoriaActiva.colorOriginal);
    }

    // Activar esta
    Categoria.categoriaActiva = cat;
    cat.jPanel1.setBackground(Color.RED);

    panel.CategoriaActual = cat.getName();

    // Mostrar panel correcto
    for (Component comp : panel.jPanel7.getComponents()) {
        if (comp instanceof PanelCategoria) {
            comp.setVisible(comp.getName().equals(cat.getName()));
        }
    }

    panel.jPanel7.setComponentZOrder(panelCat, 0);
    panel.jPanel7.revalidate();
    panel.jPanel7.repaint();
}
}
