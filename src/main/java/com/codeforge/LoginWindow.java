package com.codeforge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginWindow extends JFrame{
    JTextField loginUser=UI.textField(18);
    JPasswordField loginPass=UI.passField(18);
    JTextField regUser=UI.textField(18);
    JTextField regEmail=UI.textField(18);
    JPasswordField regPass=UI.passField(18);
    JTextField regCf=UI.textField(18);
    JLabel status=UI.label(" ",12,false,UI.SUB);

    public LoginWindow(){
        setTitle("CodeForge");
        setSize(400,400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root=new JPanel(new BorderLayout(8,8));
        root.setBackground(UI.BG);
        root.setBorder(new EmptyBorder(16,20,16,20));
        root.add(UI.label("CODEFORGE",22,true,UI.BLUE),BorderLayout.NORTH);

        JTabbedPane tabs=new JTabbedPane();
        tabs.addTab("Login",loginPanel());
        tabs.addTab("Register",regPanel());
        root.add(tabs,BorderLayout.CENTER);
        root.add(status,BorderLayout.SOUTH);
        setContentPane(root);
    }

    JPanel loginPanel(){
        JPanel p=new JPanel(new GridLayout(0,1,6,6));
        p.setBackground(UI.PANEL);
        p.setBorder(new EmptyBorder(14,14,14,14));
        p.add(UI.label("Username or Email",12,false,UI.SUB));
        p.add(loginUser);
        p.add(UI.label("Password",12,false,UI.SUB));
        p.add(loginPass);
        JButton b=UI.button("Login",UI.BLUE);
        b.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                doLogin();
            }
        });
        p.add(b);
        return p;
    }

    JPanel regPanel(){
        JPanel p=new JPanel(new GridLayout(0,1,5,5));
        p.setBackground(UI.PANEL);
        p.setBorder(new EmptyBorder(10,14,10,14));
        p.add(UI.label("Username",12,false,UI.SUB));
        p.add(regUser);
        p.add(UI.label("Email",12,false,UI.SUB));
        p.add(regEmail);
        p.add(UI.label("Password",12,false,UI.SUB));
        p.add(regPass);
        p.add(UI.label("CF Handle (optional)",12,false,UI.SUB));
        p.add(regCf);
        JButton b=UI.button("Register",UI.BLUE);
        b.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                doReg();
            }
        });
        p.add(b);
        return p;
    }

    void doLogin(){
        final String u=loginUser.getText();
        final String p=new String(loginPass.getPassword());
        status.setText("Logging in...");
        new SwingWorker<User,Void>(){
            protected User doInBackground() throws Exception{
                return Auth.login(u,p);
            }
            protected void done(){
                try{
                    User user=get();
                    dispose();
                    new AppWindow(user).setVisible(true);
                }catch(Exception e){
                    status.setText(" ");
                    UI.error(LoginWindow.this,e.getMessage());
                }
            }
        }.execute();
    }

    void doReg(){
        final String u=regUser.getText();
        final String m=regEmail.getText();
        final String p=new String(regPass.getPassword());
        final String c=regCf.getText();
        status.setText("Registering...");
        new SwingWorker<User,Void>(){
            protected User doInBackground() throws Exception{
                return Auth.reg(u,m,p,c);
            }
            protected void done(){
                try{
                    User user=get();
                    dispose();
                    new AppWindow(user).setVisible(true);
                }catch(Exception e){
                    status.setText(" ");
                    UI.error(LoginWindow.this,e.getMessage());
                }
            }
        }.execute();
    }
}