import frontend.FrmGrup;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            FrmGrup form = new FrmGrup();
            form.setVisible(true);
        });

    }
}
