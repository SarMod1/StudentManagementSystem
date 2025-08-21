package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConfig {
    private static DataBaseConfig dataBaseConfig;
    private Connection connection;

    public Connection getConnection(){
        return connection;
    }

    private DataBaseConfig(){
        try{
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/student_db",
                    "root", "");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized static DataBaseConfig GET_INSTANCE(){
        if(dataBaseConfig == null){
            dataBaseConfig = new DataBaseConfig();
        }
        return dataBaseConfig;
    }
}
