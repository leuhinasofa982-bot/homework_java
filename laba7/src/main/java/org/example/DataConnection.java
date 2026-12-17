package org.example;

import java.sql.*;

public class DataConnection {
    public Connection getConnection() throws SQLException {
        // Отдельная учебная база в папке проекта.
        return DriverManager.getConnection("jdbc:h2:./laba7_demo", "sa", "");
    }
}
