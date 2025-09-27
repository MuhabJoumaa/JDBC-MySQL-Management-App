package gui.with.jdbc.project;

import java.awt.EventQueue;
import javax.swing.JOptionPane;

public class GUIWithJDBCProject {

    private static DatabaseManager databaseManager;

    public static void main(String[] args) {
        databaseManager = new DatabaseManager();
        boolean result = databaseManager.connect();
        if (result) {
            result = databaseManager.createDatabaseAndDishTable();
            if (result) {
                result = databaseManager.createStoredProceduresForRestaurantDB();
                if (result) {
                    EventQueue.invokeLater(() -> {
                        LoginFrame loginFrame = new LoginFrame(databaseManager);
                        loginFrame.setTitle("Login");
                        loginFrame.setVisible(true);
                    });
                } else {
                    JOptionPane.showMessageDialog(null, "Error while creating stored procedures for database 'restaurant_db'.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Error while creating database 'restaurant_db' or table.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null, "Error while connecting to the database.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}
