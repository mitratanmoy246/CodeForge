package com.codeforge;

import java.sql.*;

public class Auth{
    public static User reg(String name,String email,String pass,String cf) throws Exception{
        name=name.trim();
        email=email.trim();
        if(cf==null){
            cf="";
        }else{
            cf=cf.trim();
        }
        if(name.length()<3){
            throw new Exception("Username too short");
        }
        if(!email.contains("@")){
            throw new Exception("Invalid email");
        }
        if(pass.length()<4){
            throw new Exception("Password too short");
        }

        Connection conn=DB.get();
        String sql="INSERT INTO users(username,email,password,cf_handle) VALUES(?,?,?,?) RETURNING id";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setString(1,name);
        ps.setString(2,email);
        ps.setString(3,pass);
        if(cf.isEmpty()){
            ps.setString(4,null);
        }else{
            ps.setString(4,cf);
        }
        ResultSet rs=ps.executeQuery();
        rs.next();
        int id=rs.getInt(1);
        rs.close();
        ps.close();

        PreparedStatement ps2=conn.prepareStatement("INSERT INTO user_statistics(user_id,cf_handle) VALUES(?,?)");
        ps2.setInt(1,id);
        if(cf.isEmpty()){
            ps2.setString(2,null);
        }else{
            ps2.setString(2,cf);
        }
        ps2.executeUpdate();
        ps2.close();
        return new User(id,name,email,cf);
    }

    public static User login(String input,String pass) throws Exception{
        input=input.trim();
        Connection conn=DB.get();
        String sql="SELECT u.id,u.username,u.email,u.password,u.cf_handle,"
                +"COALESCE(s.rating,0),COALESCE(s.max_rating,0),COALESCE(s.rank_name,'unrated'),"
                +"COALESCE(s.contribution,0),COALESCE(s.solved_count,0) "
                +"FROM users u LEFT JOIN user_statistics s ON u.id=s.user_id "
                +"WHERE u.username=? OR u.email=?";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setString(1,input);
        ps.setString(2,input);
        ResultSet rs=ps.executeQuery();
        if(!rs.next()){
            rs.close();
            ps.close();
            throw new Exception("User not found");


        }
        if(!rs.getString(4).equals(pass)){
            rs.close();
            ps.close();
            throw new Exception("Wrong password");
        }

        User u=new User(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(5));
        u.rating=rs.getInt(6);
        u.maxRating=rs.getInt(7);
        u.rank=rs.getString(8);
        u.contrib=rs.getInt(9);
        u.solved=rs.getInt(10);
        rs.close();
        ps.close();
        return u;
    }

    public static void update(User u,String email,String cf,String pass) throws Exception{
        email=email.trim();
        if(cf==null){
            cf="";
        }else{
            cf=cf.trim();
        }
        Connection conn=DB.get();
        PreparedStatement ps;
        if(pass!=null&&!pass.isEmpty()){
            ps=conn.prepareStatement("UPDATE users SET email=?,cf_handle=?,password=? WHERE id=?");
            ps.setString(1,email);
            if(cf.isEmpty()){
                ps.setString(2,null);
            }else{
                ps.setString(2,cf);
            }
            ps.setString(3,pass);
            ps.setInt(4,u.id);
        }else{
            ps=conn.prepareStatement("UPDATE users SET email=?,cf_handle=? WHERE id=?");
            ps.setString(1,email);
            if(cf.isEmpty()){
                ps.setString(2,null);
            }else{
                ps.setString(2,cf);
            }
            ps.setInt(3,u.id);
        }
        ps.executeUpdate();
        ps.close();
        u.email=email;
        u.cf=cf;
    }
}