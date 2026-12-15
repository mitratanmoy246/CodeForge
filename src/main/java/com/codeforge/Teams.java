package com.codeforge;

import java.sql.*;
import java.util.*;

public class Teams{
    public static int create(String name,String desc,int leaderId) throws Exception{
        name=name.trim();
        if(desc==null){
            desc="";
        }else{
            desc=desc.trim();
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("INSERT INTO teams(name,description,leader_id) VALUES(?,?,?) RETURNING id");
        ps.setString(1,name);
        ps.setString(2,desc);
        ps.setInt(3,leaderId);
        ResultSet rs=ps.executeQuery();
        rs.next();
        int teamId=rs.getInt(1);
        rs.close();
        ps.close();

        PreparedStatement ps2=conn.prepareStatement("INSERT INTO team_members(team_id,user_id) VALUES(?,?)");
        ps2.setInt(1,teamId);
        ps2.setInt(2,leaderId);
        ps2.executeUpdate();
        ps2.close();
        return teamId;
    }

    public static ArrayList<Team> myTeams(int userId) throws Exception{
        String sql="SELECT t.id,t.name,t.description,t.leader_id,u.username,"
                +"(SELECT COUNT(*) FROM team_members x WHERE x.team_id=t.id) "
                +"FROM teams t JOIN team_members tm ON t.id=tm.team_id "
                +"JOIN users u ON t.leader_id=u.id WHERE tm.user_id=? ORDER BY t.name";
        ArrayList<Team> list=new ArrayList<>();
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setInt(1,userId);
        ResultSet rs=ps.executeQuery();
        while(rs.next()){
            list.add(new Team(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5),rs.getInt(6)));
        }
        rs.close();
        ps.close();
        return list;
    }

    public static ArrayList<Team> search(String word) throws Exception{
        if(word==null){
            word="";
        }else{
            word=word.trim();
        }
        String sql="SELECT t.id,t.name,t.description,t.leader_id,u.username,"
                +"(SELECT COUNT(*) FROM team_members x WHERE x.team_id=t.id) "
                +"FROM teams t JOIN users u ON t.leader_id=u.id "
                +"WHERE LOWER(t.name) LIKE LOWER(?) ORDER BY t.name";
        ArrayList<Team> list=new ArrayList<>();
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setString(1,"%"+word+"%");
        ResultSet rs=ps.executeQuery();
        while(rs.next()){
            list.add(new Team(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5),rs.getInt(6)));
        }
        rs.close();
        ps.close();
        return list;
    }

    public static boolean isMember(int teamId,int userId) throws Exception{
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("SELECT 1 FROM team_members WHERE team_id=? AND user_id=?");
        ps.setInt(1,teamId);
        ps.setInt(2,userId);
        ResultSet rs=ps.executeQuery();
        boolean ok=rs.next();
        rs.close();
        ps.close();
        return ok;
    }

    public static boolean isLeader(int teamId,int userId) throws Exception{
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("SELECT 1 FROM teams WHERE id=? AND leader_id=?");
        ps.setInt(1,teamId);
        ps.setInt(2,userId);
        ResultSet rs=ps.executeQuery();
        boolean ok=rs.next();
        rs.close();
        ps.close();
        return ok;
    }

    public static void requestJoin(int teamId,int userId) throws Exception{
        if(isMember(teamId,userId)){
            throw new Exception("Already a member");
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("INSERT INTO join_requests(team_id,user_id) VALUES(?,?)");
        ps.setInt(1,teamId);
        ps.setInt(2,userId);
        ps.executeUpdate();
        ps.close();
    }

    public static ArrayList<String[]> getRequests(int teamId,int leaderId) throws Exception{
        ArrayList<String[]> list=new ArrayList<>();
        if(!isLeader(teamId,leaderId)){
            return list;
        }
        Connection conn=DB.get();
        String sql="SELECT r.id,u.username,r.user_id FROM join_requests r JOIN users u ON r.user_id=u.id WHERE r.team_id=? AND r.status='PENDING'";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setInt(1,teamId);
        ResultSet rs=ps.executeQuery();
        while(rs.next()){
            list.add(new String[]{rs.getString(1),rs.getString(2),rs.getString(3)});
        }
        rs.close();
        ps.close();
        return list;
    }

    public static void handleRequest(int reqId,int teamId,int targetId,int leaderId,boolean accept) throws Exception{
        if(!isLeader(teamId,leaderId)){
            throw new Exception("Leader only");
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("UPDATE join_requests SET status=? WHERE id=?");
        if(accept){
            ps.setString(1,"ACCEPTED");
        }else{
            ps.setString(1,"REJECTED");
        }
        ps.setInt(2,reqId);
        ps.executeUpdate();
        ps.close();

        if(accept){
            PreparedStatement ps2=conn.prepareStatement("INSERT INTO team_members(team_id,user_id) VALUES(?,?) ON CONFLICT DO NOTHING");
            ps2.setInt(1,teamId);
            ps2.setInt(2,targetId);
            ps2.executeUpdate();
            ps2.close();
        }
    }

    public static void invite(int teamId,int leaderId,String username) throws Exception{
        if(!isLeader(teamId,leaderId)){
            throw new Exception("Leader only");
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("SELECT id FROM users WHERE username=?");
        ps.setString(1,username.trim());
        ResultSet rs=ps.executeQuery();
        if(!rs.next()){
            rs.close();
            ps.close();
            throw new Exception("User not found");
        }
        int targetId=rs.getInt(1);
        rs.close();
        ps.close();

        if(isMember(teamId,targetId)){
            throw new Exception("Already a member");
        }
        PreparedStatement ps2=conn.prepareStatement("INSERT INTO team_invitations(team_id,from_user_id,to_user_id) VALUES(?,?,?)");
        ps2.setInt(1,teamId);
        ps2.setInt(2,leaderId);
        ps2.setInt(3,targetId);
        ps2.executeUpdate();
        ps2.close();
    }

    public static ArrayList<String[]> getInvites(int userId) throws Exception{
        ArrayList<String[]> list=new ArrayList<>();
        Connection conn=DB.get();
        String sql="SELECT i.id,t.name,u.username,i.team_id FROM team_invitations i JOIN teams t ON i.team_id=t.id JOIN users u ON i.from_user_id=u.id WHERE i.to_user_id=? AND i.status='PENDING'";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setInt(1,userId);
        ResultSet rs=ps.executeQuery();
        while(rs.next()){
            list.add(new String[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)});
        }
        rs.close();
        ps.close();
        return list;
    }

    public static void handleInvite(int invId,int teamId,int userId,boolean accept) throws Exception{
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("UPDATE team_invitations SET status=? WHERE id=? AND to_user_id=?");
        if(accept){
            ps.setString(1,"ACCEPTED");
        }else{
            ps.setString(1,"REJECTED");
        }
        ps.setInt(2,invId);
        ps.setInt(3,userId);
        ps.executeUpdate();
        ps.close();

        if(accept){
            PreparedStatement ps2=conn.prepareStatement("INSERT INTO team_members(team_id,user_id) VALUES(?,?) ON CONFLICT DO NOTHING");
            ps2.setInt(1,teamId);
            ps2.setInt(2,userId);
            ps2.executeUpdate();
            ps2.close();
        }
    }

    public static void removeMember(int teamId,int leaderId,int targetId) throws Exception{
        if(!isLeader(teamId,leaderId)){
            throw new Exception("Leader only");
        }
        if(leaderId==targetId){
            throw new Exception("Transfer leadership first");
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("DELETE FROM team_members WHERE team_id=? AND user_id=?");
        ps.setInt(1,teamId);
        ps.setInt(2,targetId);
        ps.executeUpdate();
        ps.close();
    }

    public static void leave(int teamId,int userId) throws Exception{
        if(isLeader(teamId,userId)){
            throw new Exception("Transfer leadership first");
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("DELETE FROM team_members WHERE team_id=? AND user_id=?");
        ps.setInt(1,teamId);
        ps.setInt(2,userId);
        ps.executeUpdate();
        ps.close();
    }

    public static void transferLeader(int teamId,int leaderId,int newLeaderId) throws Exception{
        if(!isLeader(teamId,leaderId)){
            throw new Exception("Leader only");
        }
        if(!isMember(teamId,newLeaderId)){
            throw new Exception("Not a team member");
        }
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement("UPDATE teams SET leader_id=? WHERE id=?");
        ps.setInt(1,newLeaderId);
        ps.setInt(2,teamId);
        ps.executeUpdate();
        ps.close();
    }
}