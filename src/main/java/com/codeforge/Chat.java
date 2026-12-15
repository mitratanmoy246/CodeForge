package com.codeforge;

import java.sql.*;
import java.util.*;

public class Chat{
    public static Message send(int teamId,User u,String text) throws Exception{
        text=text.trim();
        if(text.isEmpty()){
            throw new Exception("Empty message");
        }
        Connection conn=DB.get();
        String sql="INSERT INTO messages(team_id,sender_id,body) VALUES(?,?,?) RETURNING id,created_at";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setInt(1,teamId);
        ps.setInt(2,u.id);
        ps.setString(3,text);
        ResultSet rs=ps.executeQuery();
        rs.next();
        Message m=new Message(rs.getLong(1),teamId,u.id,u.name,text,rs.getTimestamp(2));
        rs.close();
        ps.close();
        return m;
    }

    public static ArrayList<Message> getMessages(int teamId,long lastId) throws Exception{
        ArrayList<Message> list=new ArrayList<>();
        Connection conn=DB.get();
        String sql="SELECT m.id,m.team_id,m.sender_id,u.username,m.body,m.created_at "
                +"FROM messages m JOIN users u ON m.sender_id=u.id "
                +"WHERE m.team_id=? AND m.id>? ORDER BY m.id ASC";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setInt(1,teamId);
        ps.setLong(2,lastId);
        ResultSet rs=ps.executeQuery();
        while(rs.next()){
            list.add(new Message(rs.getLong(1),rs.getInt(2),rs.getInt(3),rs.getString(4),rs.getString(5),rs.getTimestamp(6)));
        }
        rs.close();
        ps.close();
        return list;
    }
}