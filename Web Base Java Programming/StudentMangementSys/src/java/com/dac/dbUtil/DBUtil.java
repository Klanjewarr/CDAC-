package com.dac.dbUtil;

import java.sql.*;

public class DBUtil {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/dac_aug_26?sslMode=DISABLED&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "12345678";
    
    private DBUtil(){}
        public static  Connection getConnection() throws SQLException,ClassNotFoundException{
            
        Class.forName(DRIVER);
        return DriverManager.getConnection(URL,USER,PASSWORD);
        
    }

}