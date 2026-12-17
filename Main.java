package hospital;

import javax.swing.SwingUtilities;

// Starting point of the program.
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitalGUI().setVisible(true));
    }
}
