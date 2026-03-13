/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package lab7_rmusica_22541052;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author mjosu
 */
public class Lab7_RMUSICA_22541052 {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}