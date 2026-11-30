package icc.pap.u2.snake;

import javax.swing.SwingUtilities;

public class MainSwing {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaSnake ventana = new VentanaSnake();
            ventana.setVisible(true);
       
        });
    }
}