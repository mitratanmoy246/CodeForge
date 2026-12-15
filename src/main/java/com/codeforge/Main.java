package com.codeforge;

import javax.swing.*;

public class Main{
    public static void main(String[] args){
        System.setProperty("sun.java2d.uiScale","2");
        SwingUtilities.invokeLater(new Runnable(){
            public void run(){
                UI.init();
                new LoginWindow().setVisible(true);
            }
        });
    }
}