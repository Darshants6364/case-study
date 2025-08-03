package com.airlinems.dao;

import com.airlinems.util.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class BaseDAO {
    protected Connection getConnection() throws SQLException {
        return DBConnection.getConnectionToDb("airlinems");
    }
}
