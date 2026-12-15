package com.codeforge;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.sql.*;
import java.util.*;

public class CF{
    static HttpClient client=HttpClient.newHttpClient();

    public static void sync(User u) throws Exception{
        String handle=u.cf.trim();
        if(handle.isEmpty()){
            throw new Exception("Set a Codeforces handle first");
        }

        String url1="https://codeforces.com/api/user.info?handles="+handle;
        HttpRequest req1=HttpRequest.newBuilder(URI.create(url1)).GET().build();
        String body1=client.send(req1,HttpResponse.BodyHandlers.ofString()).body();
        JsonObject obj1=JsonParser.parseString(body1).getAsJsonObject();
        if(!obj1.get("status").getAsString().equals("OK")){
            throw new Exception("Invalid handle");
        }

        JsonObject info=obj1.getAsJsonArray("result").get(0).getAsJsonObject();
        int rating=0;
        if(info.has("rating")){
            rating=info.get("rating").getAsInt();
        }
        int maxRating=0;
        if(info.has("maxRating")){
            maxRating=info.get("maxRating").getAsInt();
        }
        String rank="unrated";
        if(info.has("rank")){
            rank=info.get("rank").getAsString();
        }
        int contrib=0;
        if(info.has("contribution")){
            contrib=info.get("contribution").getAsInt();
        }

        String url2="https://codeforces.com/api/user.status?handle="+handle+"&from=1&count=5000";
        HttpRequest req2=HttpRequest.newBuilder(URI.create(url2)).GET().build();
        String body2=client.send(req2,HttpResponse.BodyHandlers.ofString()).body();
        JsonObject obj2=JsonParser.parseString(body2).getAsJsonObject();
        HashSet<String> solved=new HashSet<>();
        if(obj2.get("status").getAsString().equals("OK")){
            JsonArray arr=obj2.getAsJsonArray("result");
            for(int i=0;i<arr.size();i++){
                JsonObject sub=arr.get(i).getAsJsonObject();
                if(sub.has("verdict")&&sub.get("verdict").getAsString().equals("OK")){
                    JsonObject prob=sub.getAsJsonObject("problem");
                    String cid="0";
                    if(prob.has("contestId")){
                        cid=prob.get("contestId").getAsString();
                    }else if(prob.has("name")){
                        cid=prob.get("name").getAsString();
                    }
                    String idx="";
                    if(prob.has("index")){
                        idx=prob.get("index").getAsString();
                    }
                    solved.add(cid+idx);
                }
            }
        }

        u.rating=rating;
        u.maxRating=maxRating;
        u.rank=rank;
        u.contrib=contrib;
        u.solved=solved.size();

        Connection conn=DB.get();
        String sql="INSERT INTO user_statistics(user_id,cf_handle,rating,max_rating,rank_name,contribution,solved_count,updated_at) "
                +"VALUES(?,?,?,?,?,?,?,NOW()) "
                +"ON CONFLICT(user_id) DO UPDATE SET cf_handle=EXCLUDED.cf_handle,rating=EXCLUDED.rating,"
                +"max_rating=EXCLUDED.max_rating,rank_name=EXCLUDED.rank_name,"
                +"contribution=EXCLUDED.contribution,solved_count=EXCLUDED.solved_count,updated_at=NOW()";
        PreparedStatement ps=conn.prepareStatement(sql);
        ps.setInt(1,u.id);
        ps.setString(2,handle);
        ps.setInt(3,rating);
        ps.setInt(4,maxRating);
        ps.setString(5,rank);
        ps.setInt(6,contrib);
        ps.setInt(7,u.solved);
        ps.executeUpdate();
        ps.close();
    }

    public static ArrayList<User> board(int teamId) throws Exception{
        String sql;
        if(teamId<=0){
            sql="SELECT u.id,u.username,u.email,u.cf_handle,COALESCE(s.rating,0),COALESCE(s.max_rating,0),COALESCE(s.rank_name,'unrated'),COALESCE(s.contribution,0),COALESCE(s.solved_count,0) FROM users u LEFT JOIN user_statistics s ON u.id=s.user_id ORDER BY COALESCE(s.rating,0) DESC";
        }else{
            sql="SELECT u.id,u.username,u.email,u.cf_handle,COALESCE(s.rating,0),COALESCE(s.max_rating,0),COALESCE(s.rank_name,'unrated'),COALESCE(s.contribution,0),COALESCE(s.solved_count,0) FROM team_members tm JOIN users u ON tm.user_id=u.id LEFT JOIN user_statistics s ON u.id=s.user_id WHERE tm.team_id=? ORDER BY COALESCE(s.rating,0) DESC";
        }

        ArrayList<User> list=new ArrayList<>();
        Connection conn=DB.get();
        PreparedStatement ps=conn.prepareStatement(sql);
        if(teamId>0){
            ps.setInt(1,teamId);
        }
        ResultSet rs=ps.executeQuery();
        while(rs.next()){
            User u=new User(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4));
            u.rating=rs.getInt(5);
            u.maxRating=rs.getInt(6);
            u.rank=rs.getString(7);
            u.contrib=rs.getInt(8);
            u.solved=rs.getInt(9);
            list.add(u);
        }
        rs.close();
        ps.close();
        return list;
    }
}