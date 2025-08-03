package com.airlinems.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static final String BASE_URL = "jdbc:mysql://127.0.0.1:3306/train_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "password";
    private static final String EXTRA = "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new ExceptionInInitializerError("MySQL driver not found"); }
    }
    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(BASE_URL + EXTRA, USERNAME, PASSWORD);
    }
    public static Connection getConnectionToDb(String dbName) throws SQLException {
        String url = "jdbc:mysql://127.0.0.1:3306/" + dbName + "?user=root" + EXTRA;
        return DriverManager.getConnection(url, USERNAME, PASSWORD);
    }
}
