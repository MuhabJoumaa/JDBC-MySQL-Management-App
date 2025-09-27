package gui.with.jdbc.project;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {

    private Connection connection;
    private final DatabaseConfig databaseConfig;

    public DatabaseManager() {
        this.databaseConfig = new DatabaseConfig();
    }

    private boolean connect(final String url, final String username, final String password) {
        try {
            this.connection = DriverManager.getConnection(url, username, password);
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean connect() {
        try {
            this.connection = DriverManager.getConnection(this.databaseConfig.getMysqlDbUrl(), this.databaseConfig.getDefaultUsername(), this.databaseConfig.getDefaultPassword());
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean disconnect() {
        try {
            if (this.connection != null && !this.connection.isClosed()) {
                this.connection.close();
            }
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean createDatabaseAndDishTable() {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL mysql.create_database_and_dish_table()")) {
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public void executeGrantQueries() throws SQLException {
        try (Statement statement = this.connection.createStatement()) {
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.create_admin_user TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.create_guest_user TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.delete_database TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.clear_dish_table TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.add_dish TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.get_the_dishes TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.search_dish_by_name TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.update_dish_tuple TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.delete_dish_by_name TO 'admin'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.get_the_dishes TO 'guest'@'localhost'");
            statement.executeUpdate("GRANT EXECUTE ON PROCEDURE restaurant_db.search_dish_by_name TO 'guest'@'localhost'");
            statement.executeUpdate("FLUSH PRIVILEGES");
        }
    }

    public boolean createStoredProceduresForRestaurantDB() {
        try (Statement statement = this.connection.createStatement()) {
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.create_admin_user");
            statement.execute("CREATE PROCEDURE restaurant_db.create_admin_user()\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " CREATE USER IF NOT EXISTS 'admin'@'localhost' IDENTIFIED BY 'root';\n"
                    + " GRANT ALL PRIVILEGES ON restaurant_db.dish TO 'admin'@'localhost';\n"
                    + " FLUSH PRIVILEGES;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.create_guest_user");
            statement.execute("CREATE PROCEDURE restaurant_db.create_guest_user()\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " CREATE USER IF NOT EXISTS 'guest'@'localhost' IDENTIFIED BY '';\n"
                    + " GRANT SELECT ON restaurant_db.dish TO 'guest'@'localhost';\n"
                    + " FLUSH PRIVILEGES;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.delete_database");
            statement.execute("CREATE PROCEDURE restaurant_db.delete_database()\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " DROP DATABASE IF EXISTS restaurant_db;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.clear_dish_table");
            statement.execute("CREATE PROCEDURE restaurant_db.clear_dish_table()\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " DELETE FROM dish;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.add_dish");
            statement.execute("CREATE PROCEDURE restaurant_db.add_dish(\n"
                    + " IN dish_name VARCHAR(100),\n"
                    + " IN dish_description VARCHAR(255),\n"
                    + " IN dish_price DECIMAL(10, 2),\n"
                    + " IN dish_category VARCHAR(50)\n"
                    + ")\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " INSERT INTO dish (name, description, price, category)\n"
                    + " VALUES (dish_name, dish_description, dish_price, dish_category);\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.get_the_dishes");
            statement.execute("CREATE PROCEDURE restaurant_db.get_the_dishes()\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " SELECT * FROM dish;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.search_dish_by_name");
            statement.execute("CREATE PROCEDURE restaurant_db.search_dish_by_name(\n"
                    + " IN dish_name VARCHAR(100)\n"
                    + ")\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " SELECT * FROM dish WHERE name = dish_name;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.update_dish_tuple");
            statement.execute("CREATE PROCEDURE restaurant_db.update_dish_tuple(\n"
                    + " IN dish_id INT,\n"
                    + " IN new_dish_name VARCHAR(100),\n"
                    + " IN new_dish_description VARCHAR(255),\n"
                    + " IN new_dish_price DECIMAL(10, 2),\n"
                    + " IN new_dish_category VARCHAR(50)\n"
                    + ")\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " UPDATE dish SET name = new_dish_name, description = new_dish_description, price = new_dish_price, category = new_dish_category WHERE id = dish_id;\n"
                    + " END IF;\n"
                    + "END");
            statement.execute("DROP PROCEDURE IF EXISTS restaurant_db.delete_dish_by_name");
            statement.execute("CREATE PROCEDURE restaurant_db.delete_dish_by_name(\n"
                    + " IN dish_name VARCHAR(100)\n"
                    + ")\n"
                    + "BEGIN\n"
                    + " IF EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = 'restaurant_db') THEN\n"
                    + " DELETE FROM dish WHERE name = dish_name;\n"
                    + " END IF;\n"
                    + "END");
            this.executeGrantQueries();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean createAdminUser() {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL create_admin_user()")) {
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean createGuestUser() {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL create_guest_user()")) {
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean connectAsAdminUser(final String adminPassword) {
        this.disconnect();
        return this.connect(this.databaseConfig.getRestaurantDbUrl(), this.databaseConfig.getAdminUsername(), adminPassword);
    }

    public boolean connectAsGuestUser() {
        this.disconnect();
        return this.connect(this.databaseConfig.getRestaurantDbUrl(), this.databaseConfig.getGuestUsername(), this.databaseConfig.getGuestPassword());
    }

    public boolean deleteDatabase() {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL delete_database()")) {
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean clearDishTable() {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL clear_dish_table()")) {
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public boolean addDish(final String name, final String description, final double price, final String category) {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL add_dish(?, ?, ?, ?)")) {
            callableStatement.setString(1, name);
            callableStatement.setString(2, description);
            callableStatement.setDouble(3, price);
            callableStatement.setString(4, category);
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }

    public List<Dish> getTheDishes() throws SQLException {
        List<Dish> dishList = new ArrayList<>();
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL get_the_dishes()"); ResultSet resultSet = callableStatement.executeQuery()) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String description = resultSet.getString("description");
                double price = resultSet.getDouble("price");
                String category = resultSet.getString("category");
                Dish dish = new Dish(id, name, description, price, category);
                dishList.add(dish);
            }
        }
        return dishList;
    }

    public List<Dish> searchDishByName(final String name) throws SQLException {
        List<Dish> dishList = new ArrayList<>();
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL search_dish_by_name(?)")) {
            callableStatement.setString(1, name);
            try (ResultSet resultSet = callableStatement.executeQuery()) {
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String dishName = resultSet.getString("name");
                    String description = resultSet.getString("description");
                    double price = resultSet.getDouble("price");
                    String category = resultSet.getString("category");
                    Dish dish = new Dish(id, dishName, description, price, category);
                    dishList.add(dish);
                }
            }
        }
        return dishList;
    }

    public boolean updateDishTuple(final int id, final String newName, final String neweDscription, final double newPrice, final String newCategory) {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL update_dish_tuple(?, ?, ?, ?, ?)")) {
            callableStatement.setInt(1, id);
            callableStatement.setString(2, newName);
            callableStatement.setString(3, neweDscription);
            callableStatement.setDouble(4, newPrice);
            callableStatement.setString(5, newCategory);
            int rowsAffected = callableStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public boolean deleteDishByName(final String name) {
        try (CallableStatement callableStatement = this.connection.prepareCall("CALL delete_dish_by_name(?)")) {
            callableStatement.setString(1, name);
            callableStatement.execute();
        } catch (SQLException ex) {
            Logger.getLogger(DatabaseManager.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        return true;
    }
}
