/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.tpv;

import com.mycompany.tpv.componentes.PanelCategoria;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author adrian
 */
public class Tpv {
        public Map<String, PanelCategoria> categoriasMap = new HashMap<>();

    public static void main(String[] args) {
        panel pepe = new panel();
        pepe.setLocationRelativeTo(null);
        pepe.setVisible(true);

    }

}
