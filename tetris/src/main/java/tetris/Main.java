package tetris;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import tetris.database.DatabaseManager;
import tetris.view.MainFrame;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        DatabaseManager.getInstance().initialiser();

        SwingUtilities.invokeLater(MainFrame::new);
    }
}                              
