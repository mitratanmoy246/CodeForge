package com.codeforge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class AppWindow extends JFrame{
    User me;
    CardLayout cards=new CardLayout();
    JPanel mainPanel=new JPanel(cards);
    JLabel cfLabel=UI.label("",13,false,UI.TEXT);
    JLabel statsLabel=UI.label("",13,true,UI.BLUE);
    JLabel dashRating=UI.label("0",28,true,UI.BLUE);
    JLabel dashMax=UI.label("0",28,true,new Color(80,200,140));
    JLabel dashSolved=UI.label("0",28,true,new Color(245,190,65));
    JLabel dashRank=UI.label("unrated",20,true,UI.TEXT);
    TeamView teamView;
    ChatView chatView;
    BoardView boardView;

    public AppWindow(User me){
        this.me=me;
        setTitle("CodeForge - "+me.name);
        setSize(1060,660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root=new JPanel(new BorderLayout());
        root.setBackground(UI.BG);

        JPanel side=new JPanel();
        side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));
        side.setBackground(UI.PANEL);
        side.setPreferredSize(new Dimension(185,0));
        side.setBorder(new EmptyBorder(18,12,16,12));

        JLabel logo=UI.label("CODEFORGE",19,true,UI.BLUE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);
        side.add(Box.createVerticalStrut(22));

        side.add(navButton("Dashboard","DASH"));
        side.add(Box.createVerticalStrut(6));
        side.add(navButton("Teams","TEAMS"));
        side.add(Box.createVerticalStrut(6));
        side.add(navButton("Chat","CHAT"));
        side.add(Box.createVerticalStrut(6));
        side.add(navButton("Leaderboard","BOARD"));
        side.add(Box.createVerticalStrut(6));
        side.add(navButton("Profile","PROFILE"));

        side.add(Box.createVerticalGlue());

        JButton logout=UI.button("Logout",UI.RED);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                chatView.stop();
                dispose();
                new LoginWindow().setVisible(true);
            }
        });
        side.add(logout);

        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT,12,10));
        top.setBackground(UI.PANEL);
        top.add(UI.label(me.name,13,true,UI.TEXT));
        top.add(cfLabel);
        top.add(statsLabel);
        JButton syncBtn=UI.button("Sync CF",UI.BLUE);
        syncBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                sync();
            }
        });
        top.add(syncBtn);

        teamView=new TeamView(me);
        chatView=new ChatView(me);
        boardView=new BoardView(me);
        mainPanel.add(dashPanel(),"DASH");
        mainPanel.add(teamView,"TEAMS");
        mainPanel.add(chatView,"CHAT");
        mainPanel.add(boardView,"BOARD");
        mainPanel.add(profilePanel(),"PROFILE");

        root.add(side,BorderLayout.WEST);
        root.add(top,BorderLayout.NORTH);
        root.add(mainPanel,BorderLayout.CENTER);
        setContentPane(root);
        refreshTop();

        addWindowListener(new WindowAdapter(){
            public void windowClosing(WindowEvent e){
                chatView.stop();
            }
        });
    }

    JButton navButton(final String text,final String key){
        JButton b=UI.button(text,UI.CARD);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                goTo(key);
            }
        });
        return b;
    }

    void goTo(String key){
        cards.show(mainPanel,key);
        if(key.equals("TEAMS")){
            teamView.load();
        }
        if(key.equals("CHAT")){
            chatView.open();
        }else{
            chatView.stop();
        }
        if(key.equals("BOARD")){
            boardView.load();
        }
    }

    JPanel dashPanel(){
        JPanel wrap=new JPanel(new BorderLayout(0,18));
        wrap.setBackground(UI.BG);
        wrap.setBorder(new EmptyBorder(24,24,24,24));

        // Top greeting banner
        UI.Bubble hero=new UI.Bubble(UI.PANEL);
        hero.setBorder(new EmptyBorder(18,22,18,22));
        JPanel heroLeft=new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft,BoxLayout.Y_AXIS));
        heroLeft.add(UI.label("Welcome back, "+me.name,22,true,UI.TEXT));
        heroLeft.add(Box.createVerticalStrut(4));
        String subText=me.email;
        if(!me.cf.isEmpty()){
            subText="Codeforces: "+me.cf+"  |  "+me.email;
        }
        heroLeft.add(UI.label(subText,13,false,UI.SUB));

        JButton heroSync=UI.button("Sync Codeforces",UI.BLUE);
        heroSync.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                sync();
            }
        });
        hero.add(heroLeft,BorderLayout.WEST);
        hero.add(heroSync,BorderLayout.EAST);

        // 4 stat cards in one horizontal row
        JPanel statsRow=new JPanel(new GridLayout(1,4,14,0));
        statsRow.setOpaque(false);
        statsRow.add(kpiCard("CURRENT RATING",dashRating));
        statsRow.add(kpiCard("MAX RATING",dashMax));
        statsRow.add(kpiCard("PROBLEMS SOLVED",dashSolved));
        statsRow.add(kpiCard("RANK",dashRank));

        // Quick actions row
        JPanel actionsBox=new JPanel();
        actionsBox.setOpaque(false);
        actionsBox.setLayout(new BoxLayout(actionsBox,BoxLayout.Y_AXIS));
        JLabel actTitle=UI.label("Quick Actions",15,true,UI.TEXT);
        actTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsBox.add(actTitle);
        actionsBox.add(Box.createVerticalStrut(10));

        JPanel actRow=new JPanel(new GridLayout(1,3,14,0));
        actRow.setOpaque(false);
        actRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actRow.add(actionCard("Team Chat","Live messaging with \\cq and \\code blocks.","Open Chat","CHAT"));
        actRow.add(actionCard("Manage Teams","Create teams, send invites, review requests.","Go to Teams","TEAMS"));
        actRow.add(actionCard("Leaderboard","Compare global and team Codeforces ratings.","View Ranks","BOARD"));
        actionsBox.add(actRow);

        JPanel center=new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,110));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsBox.setMaximumSize(new Dimension(Integer.MAX_VALUE,175));
        actionsBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(statsRow);
        center.add(Box.createVerticalStrut(22));
        center.add(actionsBox);

        wrap.add(hero,BorderLayout.NORTH);
        wrap.add(center,BorderLayout.CENTER);
        return wrap;
    }

    JPanel kpiCard(String title,JLabel value){
        UI.Bubble card=new UI.Bubble(UI.PANEL);
        card.setBorder(new EmptyBorder(16,18,16,18));
        JPanel inner=new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner,BoxLayout.Y_AXIS));
        inner.add(UI.label(title,11,true,UI.SUB));
        inner.add(Box.createVerticalStrut(8));
        inner.add(value);
        card.add(inner,BorderLayout.CENTER);
        return card;
    }

    JPanel actionCard(String title,String desc,String btnText,final String key){
        UI.Bubble card=new UI.Bubble(UI.PANEL);
        card.setBorder(new EmptyBorder(16,18,16,18));
        JPanel inner=new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner,BoxLayout.Y_AXIS));
        inner.add(UI.label(title,15,true,UI.TEXT));
        inner.add(Box.createVerticalStrut(6));
        inner.add(UI.label(desc,12,false,UI.SUB));
        inner.add(Box.createVerticalStrut(14));
        JButton b=UI.button(btnText,UI.CARD);
        b.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                goTo(key);
            }
        });
        inner.add(b);
        card.add(inner,BorderLayout.CENTER);
        return card;
    }

    JPanel profilePanel(){
        JPanel p=new JPanel(new GridLayout(0,1,8,8));
        p.setBackground(UI.PANEL);
        p.setBorder(new EmptyBorder(22,22,22,22));
        final JTextField emailField=UI.textField(20);
        emailField.setText(me.email);
        final JTextField cfField=UI.textField(20);
        cfField.setText(me.cf);
        final JPasswordField passField=UI.passField(20);
        p.add(UI.label("Email",12,false,UI.SUB));
        p.add(emailField);
        p.add(UI.label("CF Handle",12,false,UI.SUB));
        p.add(cfField);
        p.add(UI.label("New Password (optional)",12,false,UI.SUB));
        p.add(passField);
        JButton save=UI.button("Save",UI.BLUE);
        save.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                try{
                    Auth.update(me,emailField.getText(),cfField.getText(),new String(passField.getPassword()));
                    refreshTop();
                    UI.info(AppWindow.this,"Profile saved");
                }catch(Exception ex){
                    UI.error(AppWindow.this,ex.getMessage());
                }
            }
        });
        p.add(save);
        return p;
    }

    void sync(){
        statsLabel.setText("Syncing...");
        new SwingWorker<Void,Void>(){
            protected Void doInBackground() throws Exception{
                CF.sync(me);
                return null;
            }
            protected void done(){
                try{
                    get();
                    refreshTop();
                    UI.info(AppWindow.this,"Synced: "+me.rating+" / "+me.solved+" solved");
                }catch(Exception e){
                    refreshTop();
                    UI.error(AppWindow.this,e.getMessage());
                }
            }
        }.execute();
    }

    void refreshTop(){
        if(me.cf.isEmpty()){
            cfLabel.setText("CF: none");
        }else{
            cfLabel.setText("CF: "+me.cf);
        }
        statsLabel.setText("Rating: "+me.rating+" | Solved: "+me.solved+" | "+me.rank);
        dashRating.setText(""+me.rating);
        dashMax.setText(""+me.maxRating);
        dashSolved.setText(""+me.solved);
        dashRank.setText(me.rank);
    }
}