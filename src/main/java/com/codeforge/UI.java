package com.codeforge;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class UI{
    public static Color BG=new Color(30,31,34);
    public static Color PANEL=new Color(43,45,49);
    public static Color CARD=new Color(56,58,64);
    public static Color BLUE=new Color(0,132,255);
    public static Color GRAY=new Color(62,64,68);
    public static Color RED=new Color(220,76,76);
    public static Color TEXT=new Color(235,237,240);
    public static Color SUB=new Color(160,165,175);

    public static void init(){
        UIManager.put("Panel.background",BG);
        UIManager.put("Label.foreground",TEXT);
        UIManager.put("OptionPane.background",PANEL);
        UIManager.put("OptionPane.messageForeground",TEXT);
    }

    public static JButton button(String text,Color bg){
        JButton b=new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6,12,6,12));
        return b;
    }

    public static JTextField textField(int cols){
        JTextField f=new JTextField(cols);
        f.setBackground(CARD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(new EmptyBorder(5,8,5,8));
        return f;
    }

    public static JPasswordField passField(int cols){
        JPasswordField f=new JPasswordField(cols);
        f.setBackground(CARD);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(new EmptyBorder(5,8,5,8));
        return f;
    }

    public static JLabel label(String text,int size,boolean bold,Color color){
        JLabel l=new JLabel(text);
        if(bold){
            l.setFont(new Font("SansSerif",Font.BOLD,size));
        }else{
            l.setFont(new Font("SansSerif",Font.PLAIN,size));
        }
        l.setForeground(color);
        return l;
    }

    public static void error(Component parent,String msg){
        JOptionPane.showMessageDialog(parent,msg,"Error",JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent,String msg){
        JOptionPane.showMessageDialog(parent,msg,"Info",JOptionPane.INFORMATION_MESSAGE);
    }

    public static class Bubble extends JPanel{
        Color color;
        public Bubble(Color color){
            this.color=color;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(6,10,6,10));
        }
        protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}