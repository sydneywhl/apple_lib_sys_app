package com.apple.apple_lib_sys;

import java.sql.Connection;
import java.sql.DriverManager;

public class databaseConnection {
    public Connection databaseLink;

    public Connection getConnection(){
        String databaseName = "apple_lib_sys";
        String databaseUser = "root";
        String databasePassword = "";
        String url = "jdbc:mysql://localhost/" + databaseName;

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            databaseLink = DriverManager.getConnection(url, databaseUser, databasePassword);
        }
        catch(Exception e){
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to database", e);
        }
        return databaseLink;
    }

}
