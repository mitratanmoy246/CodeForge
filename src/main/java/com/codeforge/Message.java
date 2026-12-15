package com.codeforge;

import java.sql.Timestamp;

public class Message{
    public long id;
    public int teamId;
    public int senderId;
    public String senderName;
    public String body;
    public Timestamp time;

    public Message(long id,int teamId,int senderId,String senderName,String body,Timestamp time){
        this.id=id;
        this.teamId=teamId;
        this.senderId=senderId;
        this.senderName=senderName;
        this.body=body;
        this.time=time;
    }
}