package com.codeforge;

public class User{
    public int id;
    public String name;
    public String email;
    public String cf;
    public int rating;
    public int maxRating;
    public String rank="unrated";
    public int contrib;
    public int solved;

    public User(int id,String name,String email,String cf){
        this.id=id;
        this.name=name;
        this.email=email;
        if(cf==null){
            this.cf="";
        }else{
            this.cf=cf;
        }
    }

    public String toString(){
        return name;
    }
}