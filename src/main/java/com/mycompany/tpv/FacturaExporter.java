/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tpv;

import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.UnitValue;
import javax.swing.JTable;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FacturaExporter {
    public static void generarPDFdesdeHTML(JTable jTable1) {
    try {
        // Ruta de plantilla
        String plantillaPath = "C:\\Users\\adrian\\Desktop\\empresa\\factura_template.html";

        // Ruta base donde están "facturas" y "fotos"
        String carpetaFacturasBase = "C:\\Users\\adrian\\Desktop\\empresa\\facturas";

        File carpetaBase = new File(carpetaFacturasBase);
        if (!carpetaBase.exists()) carpetaBase.mkdirs();

        // ----------- BUSCAR SIGUIENTE CLIENTE N -----------
        int siguienteNumero = 1;

        File[] carpetas = carpetaBase.listFiles(File::isDirectory);
        if (carpetas != null) {
            for (File f : carpetas) {
                String nombre = f.getName().trim().toLowerCase();
                if (nombre.startsWith("cliente")) {
                    try {
                        int num = Integer.parseInt(nombre.replace("cliente", "").trim());
                        if (num >= siguienteNumero) siguienteNumero = num + 1;
                    } catch (Exception ignored) {}
                }
            }
        }

        // Carpeta final para esta factura
        String carpetaClienteRuta = carpetaFacturasBase + "\\Cliente " + siguienteNumero;
        File carpetaCliente = new File(carpetaClienteRuta);
        carpetaCliente.mkdirs();

        // ----------- FECHAS -----------
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formatterArchivo = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        DateTimeFormatter formatterHTML = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        String fechaArchivo = ahora.format(formatterArchivo);
        String fechaHTML = ahora.format(formatterHTML);

        // ----------- LEER PLANTILLA HTML -----------
        String htmlTemplate = new String(Files.readAllBytes(Paths.get(plantillaPath)));

        // ----------- GENERAR FILAS -----------
        StringBuilder filas = new StringBuilder();
        double subtotal = 0;

        for (int i = 0; i < jTable1.getRowCount(); i++) {
            Object cantidad = jTable1.getValueAt(i, 0);
            Object producto = jTable1.getValueAt(i, 1);
            Object unidad = jTable1.getValueAt(i, 2);
            Object totalObj = jTable1.getValueAt(i, 3);

            double totalFila = 0;
            try {
                totalFila = Double.parseDouble(totalObj.toString().replace(",", "."));
            } catch (Exception ignored) {}

            subtotal += totalFila;

            filas.append("<tr>")
                    .append("<td>").append(cantidad).append("</td>")
                    .append("<td>").append(unidad).append(" €</td>")
                    .append("<td>").append(producto).append("</td>")
                    .append("<td>").append(String.format("%.2f €", totalFila)).append("</td>")
                    .append("</tr>");
        }

        double iva = subtotal * 0.21;
        double totalFinal = subtotal + iva;

        // ----------- REEMPLAZAR CAMPOS EN HTML -----------
        htmlTemplate = htmlTemplate
                .replace("{{FECHA}}", fechaHTML)
                .replace("{{FILAS}}", filas.toString())
                .replace("{{SUBTOTAL}}", String.format("%.2f €", subtotal))
                .replace("{{IVA}}", String.format("%.2f €", iva))
                .replace("{{TOTAL}}", String.format("%.2f €", totalFinal));

        // ----------- GUARDAR HTML -----------
        String rutaHTML = carpetaClienteRuta + "\\factura_" + fechaArchivo + ".html";
        try (PrintWriter pw = new PrintWriter(new FileWriter(rutaHTML))) {
            pw.write(htmlTemplate);
        }

        // ----------- CONVERTIR A PDF -----------
        String rutaPDF = carpetaClienteRuta + "\\factura_" + fechaArchivo + ".pdf";
        HtmlConverter.convertToPdf(new File(rutaHTML), new File(rutaPDF));

        System.out.println("Factura generada en: " + carpetaClienteRuta);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

}
