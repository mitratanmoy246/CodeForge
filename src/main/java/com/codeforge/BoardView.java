package com.codeforge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class BoardView extends JPanel{
    User me;
    DefaultTableModel model=new DefaultTableModel(new String[]{"#","User","CF","Rating","Max","Rank","Solved"},0);
    JComboBox<String> modeBox=new JComboBox<>(new String[]{"Global","Team"});
    JComboBox<Team> teamBox=new JComboBox<>();

    public BoardView(User me){
        this.me=me;
        setLayout(new BorderLayout(8,8));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10,10,10,10));

        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        top.setBackground(UI.PANEL);
        JButton refreshBtn=UI.button("Refresh",UI.BLUE);
        refreshBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                showBoard();
            }
        });
        modeBox.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                showBoard();
            }
        });
        teamBox.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                if(modeBox.getSelectedIndex()==1){
                    showBoard();
                }
            }
        });
        top.add(modeBox);
        top.add(teamBox);
        top.add(refreshBtn);

        JTable table=new JTable(model);
        table.setBackground(UI.PANEL);
        table.setForeground(UI.TEXT);
        table.setRowHeight(24);
        table.setEnabled(false);

        add(top,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
    }

    public void load(){
        new SwingWorker<ArrayList<Team>,Void>(){
            protected ArrayList<Team> doInBackground() throws Exception{
                return Teams.myTeams(me.id);
            }
            protected void done(){
                try{
                    teamBox.removeAllItems();
                    ArrayList<Team> list=get();
                    for(int i=0;i<list.size();i++){
                        teamBox.addItem(list.get(i));
                    }
                    showBoard();
                }catch(Exception e){
                    UI.error(BoardView.this,e.getMessage());
                }
            }
        }.execute();
    }

    void showBoard(){
        final boolean isGlobal=(modeBox.getSelectedIndex()==0);
        final Team t=(Team)teamBox.getSelectedItem();
        if(!isGlobal&&t==null){
            model.setRowCount(0);
            return;
        }
        final int teamId;
        if(isGlobal){
            teamId=0;
        }else{
            teamId=t.id;
        }
        new SwingWorker<ArrayList<User>,Void>(){
            protected ArrayList<User> doInBackground() throws Exception{
                return CF.board(teamId);
            }
            protected void done(){
                try{
                    model.setRowCount(0);
                    ArrayList<User> list=get();
                    for(int i=0;i<list.size();i++){
                        User u=list.get(i);
                        model.addRow(new Object[]{i+1,u.name,u.cf,u.rating,u.maxRating,u.rank,u.solved});
                    }
                }catch(Exception e){
                    UI.error(BoardView.this,e.getMessage());
                }
            }
        }.execute();
    }
}