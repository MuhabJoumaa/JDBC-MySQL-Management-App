package gui.with.jdbc.project;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

public class DatabaseConfig {

    private String restaurantDbUrl, mysqlDbUrl, defaultUsername,
            defaultPassword, adminUsername, guestUsername, guestPassword;

    public DatabaseConfig() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getResourceAsStream("database_properties.properties")) {
            properties.load(input);
            this.restaurantDbUrl = properties.getProperty("RESTAUANT_DB_URL");
            this.mysqlDbUrl = properties.getProperty("MYSQL_DB_URL");
            this.defaultUsername = properties.getProperty("DEFAULT_USERNAME");
            this.defaultPassword = properties.getProperty("DEFAULT_PASSWORD");
            this.adminUsername = properties.getProperty("ADMIN_USERNAME");
            this.guestUsername = properties.getProperty("GUEST_USERNAME");
            this.guestPassword = properties.getProperty("GUEST_PASSWORD");
        } catch (IOException ex) {
            Logger.getLogger(DatabaseConfig.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(null, "Error while loading database properties.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public String getRestaurantDbUrl() {
        return this.restaurantDbUrl;
    }

    public String getMysqlDbUrl() {
        return this.mysqlDbUrl;
    }

    public String getDefaultUsername() {
        return this.defaultUsername;
    }

    public String getDefaultPassword() {
        return this.defaultPassword;
    }

    public String getAdminUsername() {
        return this.adminUsername;
    }

    public String getGuestUsername() {
        return this.guestUsername;
    }

    public String getGuestPassword() {
        return this.guestPassword;
    }
}
