package com.codeforge;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DB{
    static String url;
    static String user;
    static String pass;
    static Connection conn;

    public static Connection get() throws Exception{
        if(url==null){
            Properties p=new Properties();
            InputStream in=DB.class.getClassLoader().getResourceAsStream("db.properties");
            p.load(in);
            in.close();
            url=p.getProperty("db.url");
            user=p.getProperty("db.user");
            pass=p.getProperty("db.password");
            Class.forName("org.postgresql.Driver");
        }
        if(conn==null||conn.isClosed()||!conn.isValid(2)){
            conn=DriverManager.getConnection(url,user,pass);
        }
        return conn;
    }
}