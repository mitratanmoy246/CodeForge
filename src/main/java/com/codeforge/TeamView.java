package com.codeforge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class TeamView extends JPanel{
    User me;
    DefaultListModel<Team> myModel=new DefaultListModel<>();
    DefaultListModel<Team> searchModel=new DefaultListModel<>();
    DefaultListModel<String> inviteModel=new DefaultListModel<>();
    JList<Team> myList=new JList<>(myModel);
    JList<Team> searchList=new JList<>(searchModel);
    JList<String> inviteList=new JList<>(inviteModel);
    ArrayList<String[]> invitesData=new ArrayList<>();
    JTextArea detailArea=new JTextArea();

    public TeamView(User me){
        this.me=me;
        setLayout(new BorderLayout(8,8));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10,10,10,10));
        JTabbedPane tabs=new JTabbedPane();
        tabs.addTab("My Teams",myPanel());
        tabs.addTab("Discover",searchPanel());
        tabs.addTab("Invites",invitePanel());
        add(tabs,BorderLayout.CENTER);
    }

    JPanel myPanel(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        p.setBackground(UI.BG);
        myList.setBackground(UI.PANEL);
        myList.setForeground(UI.TEXT);
        JPanel left=new JPanel(new BorderLayout(4,4));
        left.setPreferredSize(new Dimension(220,0));
        left.add(new JScrollPane(myList),BorderLayout.CENTER);

        JButton createBtn=UI.button("Create Team",UI.BLUE);
        createBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                final String name=JOptionPane.showInputDialog(TeamView.this,"Team name:");
                if(name==null||name.trim().isEmpty()){
                    return;
                }
                final String desc=JOptionPane.showInputDialog(TeamView.this,"Description:");
                new SwingWorker<Void,Void>(){
                    protected Void doInBackground() throws Exception{
                        Teams.create(name,desc,me.id);
                        return null;
                    }
                    protected void done(){
                        try{
                            get();
                            UI.info(TeamView.this,"Team created");
                            load();
                        }catch(Exception ex){
                            UI.error(TeamView.this,ex.getMessage());
                        }
                    }
                }.execute();
            }
        });
        left.add(createBtn,BorderLayout.SOUTH);

        detailArea.setEditable(false);
        detailArea.setBackground(UI.PANEL);
        detailArea.setForeground(UI.TEXT);
        myList.addListSelectionListener(new ListSelectionListener(){
            public void valueChanged(ListSelectionEvent e){
                if(!e.getValueIsAdjusting()){
                    showDetail();
                }
            }
        });

        JPanel acts=new JPanel(new FlowLayout(FlowLayout.LEFT,5,5));
        acts.setBackground(UI.PANEL);
        JButton inviteBtn=UI.button("Invite",UI.BLUE);
        JButton reqBtn=UI.button("Requests",UI.CARD);
        JButton remBtn=UI.button("Remove",UI.RED);
        JButton xferBtn=UI.button("Transfer Lead",UI.CARD);
        JButton leaveBtn=UI.button("Leave",UI.RED);

        inviteBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                final Team t=myList.getSelectedValue();
                if(t==null){
                    return;
                }
                final String user=JOptionPane.showInputDialog(TeamView.this,"Username:");
                if(user==null){
                    return;
                }
                new SwingWorker<Void,Void>(){
                    protected Void doInBackground() throws Exception{
                        Teams.invite(t.id,me.id,user);
                        return null;
                    }
                    protected void done(){
                        try{
                            get();
                            UI.info(TeamView.this,"Invited "+user);
                        }catch(Exception ex){
                            UI.error(TeamView.this,ex.getMessage());
                        }
                    }
                }.execute();
            }
        });

        reqBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                showRequests();
            }
        });

        remBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                memberOp(true);
            }
        });

        xferBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                memberOp(false);
            }
        });

        leaveBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                final Team t=myList.getSelectedValue();
                if(t==null){
                    return;
                }
                new SwingWorker<Void,Void>(){
                    protected Void doInBackground() throws Exception{
                        Teams.leave(t.id,me.id);
                        return null;
                    }
                    protected void done(){
                        try{
                            get();
                            UI.info(TeamView.this,"Left team");
                            load();
                        }catch(Exception ex){
                            UI.error(TeamView.this,ex.getMessage());
                        }
                    }
                }.execute();
            }
        });

        acts.add(inviteBtn);
        acts.add(reqBtn);
        acts.add(remBtn);
        acts.add(xferBtn);
        acts.add(leaveBtn);

        JPanel right=new JPanel(new BorderLayout(6,6));
        right.add(new JScrollPane(detailArea),BorderLayout.CENTER);
        right.add(acts,BorderLayout.SOUTH);
        p.add(left,BorderLayout.WEST);
        p.add(right,BorderLayout.CENTER);
        return p;
    }

    JPanel searchPanel(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        p.setBackground(UI.BG);
        final JTextField q=UI.textField(20);
        JButton searchBtn=UI.button("Search",UI.BLUE);
        searchBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                find(q.getText());
            }
        });
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(UI.PANEL);
        top.add(q);
        top.add(searchBtn);
        searchList.setBackground(UI.PANEL);
        searchList.setForeground(UI.TEXT);
        JButton joinBtn=UI.button("Request Join",UI.BLUE);
        joinBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                final Team t=searchList.getSelectedValue();
                if(t==null){
                    return;
                }
                new SwingWorker<Void,Void>(){
                    protected Void doInBackground() throws Exception{
                        Teams.requestJoin(t.id,me.id);
                        return null;
                    }
                    protected void done(){
                        try{
                            get();
                            UI.info(TeamView.this,"Request sent");
                        }catch(Exception ex){
                            UI.error(TeamView.this,ex.getMessage());
                        }
                    }
                }.execute();
            }
        });
        p.add(top,BorderLayout.NORTH);
        p.add(new JScrollPane(searchList),BorderLayout.CENTER);
        p.add(joinBtn,BorderLayout.SOUTH);
        return p;
    }

    JPanel invitePanel(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        p.setBackground(UI.BG);
        inviteList.setBackground(UI.PANEL);
        inviteList.setForeground(UI.TEXT);
        JPanel bot=new JPanel(new FlowLayout(FlowLayout.LEFT));
        bot.setBackground(UI.PANEL);
        JButton acceptBtn=UI.button("Accept",UI.BLUE);
        JButton rejectBtn=UI.button("Reject",UI.RED);
        acceptBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                actInvite(true);
            }
        });
        rejectBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                actInvite(false);
            }
        });
        bot.add(acceptBtn);
        bot.add(rejectBtn);
        p.add(new JScrollPane(inviteList),BorderLayout.CENTER);
        p.add(bot,BorderLayout.SOUTH);
        return p;
    }

    public void load(){
        new SwingWorker<Void,Void>(){
            ArrayList<Team> mt;
            ArrayList<String[]> inv;
            protected Void doInBackground() throws Exception{
                mt=Teams.myTeams(me.id);
                inv=Teams.getInvites(me.id);
                return null;
            }
            protected void done(){
                try{
                    get();
                    myModel.clear();
                    for(int i=0;i<mt.size();i++){
                        myModel.addElement(mt.get(i));
                    }
                    inviteModel.clear();
                    invitesData.clear();
                    for(int i=0;i<inv.size();i++){
                        String[] row=inv.get(i);
                        invitesData.add(row);
                        inviteModel.addElement(row[1]+" (from "+row[2]+")");
                    }
                    find("");
                }catch(Exception e){
                    UI.error(TeamView.this,e.getMessage());
                }
            }
        }.execute();
    }

    void find(final String word){
        new SwingWorker<ArrayList<Team>,Void>(){
            protected ArrayList<Team> doInBackground() throws Exception{
                return Teams.search(word);
            }
            protected void done(){
                try{
                    searchModel.clear();
                    ArrayList<Team> list=get();
                    for(int i=0;i<list.size();i++){
                        searchModel.addElement(list.get(i));
                    }
                }catch(Exception e){
                    UI.error(TeamView.this,e.getMessage());
                }
            }
        }.execute();
    }

    void showDetail(){
        final Team t=myList.getSelectedValue();
        if(t==null){
            detailArea.setText("");
            return;
        }
        detailArea.setText("Loading...");
        new SwingWorker<ArrayList<User>,Void>(){
            protected ArrayList<User> doInBackground() throws Exception{
                return CF.board(t.id);
            }
            protected void done(){
                try{
                    String text=t.name+" | Leader: "+t.leaderName+"\n"+t.desc+"\n\nMembers:\n";
                    ArrayList<User> list=get();
                    for(int i=0;i<list.size();i++){
                        User u=list.get(i);
                        text=text+u.name+" (id="+u.id+") CF:"+u.cf+" Rating:"+u.rating+" Solved:"+u.solved+"\n";
                    }
                    detailArea.setText(text);
                }catch(Exception e){
                    detailArea.setText(e.getMessage());
                }
            }
        }.execute();
    }

    void showRequests(){
        final Team t=myList.getSelectedValue();
        if(t==null){
            return;
        }
        new SwingWorker<ArrayList<String[]>,Void>(){
            protected ArrayList<String[]> doInBackground() throws Exception{
                return Teams.getRequests(t.id,me.id);
            }
            protected void done(){
                try{
                    ArrayList<String[]> list=get();
                    if(list.isEmpty()){
                        UI.info(TeamView.this,"No pending requests");
                        return;
                    }
                    for(int i=0;i<list.size();i++){
                        final String[] row=list.get(i);
                        int choice=JOptionPane.showConfirmDialog(TeamView.this,"Accept "+row[1]+"?","Join Request",JOptionPane.YES_NO_CANCEL_OPTION);
                        if(choice==JOptionPane.YES_OPTION||choice==JOptionPane.NO_OPTION){
                            final boolean acc=(choice==JOptionPane.YES_OPTION);
                            new SwingWorker<Void,Void>(){
                                protected Void doInBackground() throws Exception{
                                    Teams.handleRequest(Integer.parseInt(row[0]),t.id,Integer.parseInt(row[2]),me.id,acc);
                                    return null;
                                }
                                protected void done(){
                                    try{
                                        get();
                                        if(acc){
                                            UI.info(TeamView.this,"Accepted "+row[1]);
                                        }else{
                                            UI.info(TeamView.this,"Rejected "+row[1]);
                                        }
                                        load();
                                    }catch(Exception ex){
                                        UI.error(TeamView.this,ex.getMessage());
                                    }
                                }
                            }.execute();
                        }
                    }
                }catch(Exception e){
                    UI.error(TeamView.this,e.getMessage());
                }
            }
        }.execute();
    }

    void memberOp(final boolean remove){
        final Team t=myList.getSelectedValue();
        if(t==null){
            return;
        }
        String input=JOptionPane.showInputDialog(this,"Target user ID:");
        if(input==null||input.trim().isEmpty()){
            return;
        }
        final int targetId=Integer.parseInt(input.trim());
        new SwingWorker<Void,Void>(){
            protected Void doInBackground() throws Exception{
                if(remove){
                    Teams.removeMember(t.id,me.id,targetId);
                }else{
                    Teams.transferLeader(t.id,me.id,targetId);
                }
                return null;
            }
            protected void done(){
                try{
                    get();
                    if(remove){
                        UI.info(TeamView.this,"Member removed");
                    }else{
                        UI.info(TeamView.this,"Leadership transferred");
                    }
                    load();
                }catch(Exception e){
                    UI.error(TeamView.this,e.getMessage());
                }
            }
        }.execute();
    }

    void actInvite(final boolean accept){
        int idx=inviteList.getSelectedIndex();
        if(idx<0){
            return;
        }
        final String[] row=invitesData.get(idx);
        new SwingWorker<Void,Void>(){
            protected Void doInBackground() throws Exception{
                Teams.handleInvite(Integer.parseInt(row[0]),Integer.parseInt(row[3]),me.id,accept);
                return null;
            }
            protected void done(){
                try{
                    get();
                    if(accept){
                        UI.info(TeamView.this,"Joined "+row[1]);
                    }else{
                        UI.info(TeamView.this,"Rejected invite");
                    }
                    load();
                }catch(Exception e){
                    UI.error(TeamView.this,e.getMessage());
                }
            }
        }.execute();
    }
}