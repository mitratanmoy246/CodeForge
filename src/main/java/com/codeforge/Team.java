package com.codeforge;

public class Team{
    public int id;
    public String name;
    public String desc;
    public int leaderId;
    public String leaderName;
    public int count;

    public Team(int id,String name,String desc,int leaderId,String leaderName,int count){
        this.id=id;
        this.name=name;
        if(desc==null){
            this.desc="";
        }else{
            this.desc=desc;
        }
        this.leaderId=leaderId;
        if(leaderName==null){
            this.leaderName="";
        }else{
            this.leaderName=leaderName;
        }
        this.count=count;
    }

    public String toString(){
        return name+" ("+count+")";
    }
}