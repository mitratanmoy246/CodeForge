package com.codeforge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.*;

public class ChatView extends JPanel{
    User me;
    DefaultListModel<Team> teamModel=new DefaultListModel<>();
    JList<Team> teamList=new JList<>(teamModel);
    JLabel header=UI.label("Select team",15,true,UI.TEXT);
    JPanel msgBox=new JPanel();
    JScrollPane scroll;
    JTextArea input=new JTextArea(2,28);
    SimpleDateFormat timeFmt=new SimpleDateFormat("HH:mm");
    Team curTeam=null;
    long lastId=0;
    int lastSenderId=-1;
    boolean polling=false;
    HashSet<Long> seenIds=new HashSet<>();
    javax.swing.Timer timer;

    public ChatView(User me){
        this.me=me;
        setLayout(new BorderLayout(8,8));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10,10,10,10));

        teamList.setBackground(UI.PANEL);
        teamList.setForeground(UI.TEXT);
        teamList.setFixedCellHeight(38);
        teamList.addListSelectionListener(new ListSelectionListener(){
            public void valueChanged(ListSelectionEvent e){
                if(!e.getValueIsAdjusting()){
                    Team t=teamList.getSelectedValue();
                    if(t!=null&&(curTeam==null||t.id!=curTeam.id)){
                        pick(t);
                    }
                }
            }
        });

        JPanel side=new JPanel(new BorderLayout(4,4));
        side.setPreferredSize(new Dimension(210,0));
        side.setBackground(UI.BG);
        side.add(UI.label("Chats",13,true,UI.SUB),BorderLayout.NORTH);
        side.add(new JScrollPane(teamList),BorderLayout.CENTER);

        msgBox.setLayout(new BoxLayout(msgBox,BoxLayout.Y_AXIS));
        msgBox.setBackground(UI.BG);

        JPanel topWrap=new JPanel(new BorderLayout());
        topWrap.setBackground(UI.BG);
        topWrap.add(msgBox,BorderLayout.NORTH);

        scroll=new JScrollPane(topWrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        input.setBackground(UI.CARD);
        input.setForeground(UI.TEXT);
        input.setCaretColor(UI.TEXT);
        input.setLineWrap(true);
        input.setWrapStyleWord(true);
        input.setFont(new Font("SansSerif",Font.PLAIN,13));
        input.setBorder(new EmptyBorder(6,8,6,8));
        input.addKeyListener(new KeyAdapter(){
            public void keyPressed(KeyEvent e){
                if(e.getKeyCode()==KeyEvent.VK_ENTER){
                    if(e.isShiftDown()){
                        input.insert("\n",input.getCaretPosition());
                    }else{
                        e.consume();
                        send();
                    }
                }
            }
        });

        JScrollPane inputScroll=new JScrollPane(input);
        inputScroll.setBorder(null);

        JPanel bar=new JPanel(new BorderLayout(8,8));
        bar.setBackground(UI.PANEL);
        bar.setBorder(new EmptyBorder(8,8,8,8));
        JButton sendBtn=UI.button("Send",UI.BLUE);
        sendBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                send();
            }
        });
        bar.add(inputScroll,BorderLayout.CENTER);
        bar.add(sendBtn,BorderLayout.EAST);

        JPanel right=new JPanel(new BorderLayout(6,6));
        right.setBackground(UI.BG);
        right.add(header,BorderLayout.NORTH);
        right.add(scroll,BorderLayout.CENTER);
        right.add(bar,BorderLayout.SOUTH);

        add(side,BorderLayout.WEST);
        add(right,BorderLayout.CENTER);

        timer=new javax.swing.Timer(2000,new ActionListener(){
            public void actionPerformed(ActionEvent e){
                poll();
            }
        });
    }

    public void open(){
        new SwingWorker<ArrayList<Team>,Void>(){
            protected ArrayList<Team> doInBackground() throws Exception{
                return Teams.myTeams(me.id);
            }
            protected void done(){
                try{
                    ArrayList<Team> list=get();
                    teamModel.clear();
                    for(int i=0;i<list.size();i++){
                        teamModel.addElement(list.get(i));
                    }
                    if(curTeam==null&&!list.isEmpty()){
                        teamList.setSelectedIndex(0);
                    }
                    timer.start();
                }catch(Exception e){
                    UI.error(ChatView.this,e.getMessage());
                }
            }
        }.execute();
    }

    public void stop(){
        if(timer.isRunning()){
            timer.stop();
        }
    }

    void pick(Team t){
        curTeam=t;
        lastId=0;
        lastSenderId=-1;
        seenIds.clear();
        msgBox.removeAll();
        msgBox.revalidate();
        msgBox.repaint();
        header.setText(t.name+" ("+t.count+" members)");
        poll();
    }

    void poll(){
        if(curTeam==null||polling){
            return;
        }
        polling=true;
        final int teamId=curTeam.id;
        final long afterId=lastId;
        new SwingWorker<ArrayList<Message>,Void>(){
            protected ArrayList<Message> doInBackground() throws Exception{
                return Chat.getMessages(teamId,afterId);
            }
            protected void done(){
                polling=false;
                try{
                    if(curTeam==null||curTeam.id!=teamId){
                        return;
                    }
                    ArrayList<Message> list=get();
                    boolean added=false;
                    for(int i=0;i<list.size();i++){
                        Message m=list.get(i);
                        if(seenIds.add(m.id)){
                            addBubble(m);
                            if(m.id>lastId){
                                lastId=m.id;
                            }
                            added=true;
                        }
                    }
                    if(added){
                        scrollBottom();
                    }
                }catch(Exception e){
                    System.err.println(e.getMessage());
                }
            }
        }.execute();
    }

    void send(){
        if(curTeam==null){
            return;
        }
        String raw=input.getText().trim();
        if(raw.isEmpty()){
            return;
        }

        String text=raw;
        if(raw.startsWith("\\cq ")){
            String code=raw.substring(4).trim().replace(" ","").toUpperCase();
            int split=0;
            while(split<code.length()&&Character.isDigit(code.charAt(split))){
                split++;
            }
            if(split>0&&split<code.length()){
                String contestId=code.substring(0,split);
                String index=code.substring(split);
                text="\\cq "+contestId+index+"\nhttps://codeforces.com/contest/"+contestId+"/problem/"+index;
            }
        }else if(raw.equals("\\code")){
            String multi=askCode();
            if(multi==null||multi.trim().isEmpty()){
                return;
            }
            text="\\code\n"+multi;
        }else if(raw.startsWith("\\code\n")){
            text="\\code\n"+raw.substring(6);
        }else if(raw.startsWith("\\code ")){
            text="\\code\n"+raw.substring(6);
        }

        input.setText("");
        final int teamId=curTeam.id;
        final String finalText=text;
        new SwingWorker<Message,Void>(){
            protected Message doInBackground() throws Exception{
                return Chat.send(teamId,me,finalText);
            }
            protected void done(){
                try{
                    Message m=get();
                    if(curTeam!=null&&curTeam.id==teamId&&seenIds.add(m.id)){
                        addBubble(m);
                        if(m.id>lastId){
                            lastId=m.id;
                        }
                        scrollBottom();
                    }
                }catch(Exception e){
                    UI.error(ChatView.this,e.getMessage());
                }
            }
        }.execute();
    }

    String askCode(){
        JTextArea area=new JTextArea(12,42);
        area.setFont(new Font("Monospaced",Font.PLAIN,13));
        area.setBackground(new Color(22,24,28));
        area.setForeground(new Color(220,225,235));
        area.setCaretColor(Color.WHITE);
        area.setTabSize(4);
        JScrollPane sp=new JScrollPane(area);
        int ok=JOptionPane.showConfirmDialog(this,sp,"Paste Code",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(ok==JOptionPane.OK_OPTION){
            return area.getText();
        }
        return null;
    }

    void openUrl(String url){
        try{
            Desktop.getDesktop().browse(new URI(url));
        }catch(Exception e){
            UI.error(this,"Could not open link: "+url);
        }
    }

    void scrollBottom(){
        msgBox.revalidate();
        msgBox.repaint();
        SwingUtilities.invokeLater(new Runnable(){
            public void run(){
                JScrollBar v=scroll.getVerticalScrollBar();
                v.setValue(v.getMaximum());
            }
        });
    }

    void addBubble(Message m){
        boolean isMine=(m.senderId==me.id);
        boolean sameSender=(m.senderId==lastSenderId);
        lastSenderId=m.senderId;

        JPanel row=new JPanel(new BorderLayout());
        row.setOpaque(false);
        if(sameSender){
            row.setBorder(new EmptyBorder(2,10,2,10));
        }else{
            row.setBorder(new EmptyBorder(8,10,2,10));
        }

        JPanel stack=new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));

        if(!sameSender){
            String t="";
            if(m.time!=null){
                t=timeFmt.format(m.time);
            }
            JLabel nameLbl=UI.label(m.senderName+"  "+t,11,false,UI.SUB);
            if(isMine){
                nameLbl.setAlignmentX(RIGHT_ALIGNMENT);
            }else{
                nameLbl.setAlignmentX(LEFT_ALIGNMENT);
            }
            stack.add(nameLbl);
        }

        JPanel bubble;
        if(m.body.startsWith("\\code\n")){
            bubble=makeCodeBubble(m.body.substring(6));
        }else if(m.body.startsWith("\\cq ")){
            bubble=makeCqBubble(m.body);
        }else{
            Color bg;
            if(isMine){
                bg=UI.BLUE;
            }else{
                bg=UI.GRAY;
            }
            JTextArea area=new JTextArea(m.body);
            area.setEditable(false);
            area.setOpaque(false);
            area.setForeground(Color.WHITE);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(new Font("SansSerif",Font.PLAIN,13));
            int cols=m.body.length();
            if(cols<6){
                cols=6;
            }
            if(cols>28){
                cols=28;
            }
            area.setColumns(cols);
            bubble=new UI.Bubble(bg);
            bubble.add(area,BorderLayout.CENTER);
        }

        if(isMine){
            bubble.setAlignmentX(RIGHT_ALIGNMENT);
            stack.add(bubble);
            row.add(stack,BorderLayout.EAST);
        }else{
            bubble.setAlignmentX(LEFT_ALIGNMENT);
            stack.add(bubble);
            row.add(stack,BorderLayout.WEST);
        }

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,row.getPreferredSize().height));
        msgBox.add(row);
    }

    JPanel makeCqBubble(String body){
        String[] lines=body.split("\n",2);
        String title=lines[0].substring(4).trim();
        final String url;
        if(lines.length>1){
            url=lines[1].trim();
        }else{
            url="";
        }

        UI.Bubble b=new UI.Bubble(new Color(45,65,95));
        JPanel inner=new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner,BoxLayout.Y_AXIS));

        inner.add(UI.label("CF Problem "+title,13,true,Color.WHITE));
        if(!url.isEmpty()){
            JButton openBtn=UI.button("Open "+title,UI.BLUE);
            openBtn.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){
                    openUrl(url);
                }
            });
            inner.add(UI.label(url,11,false,new Color(170,210,255)));
            inner.add(Box.createVerticalStrut(4));
            inner.add(openBtn);
        }
        b.add(inner,BorderLayout.CENTER);
        return b;
    }

    JPanel makeCodeBubble(final String code){
        UI.Bubble b=new UI.Bubble(new Color(22,24,28));
        JPanel top=new JPanel(new BorderLayout(8,0));
        top.setOpaque(false);
        top.add(UI.label("CODE",11,true,new Color(130,180,255)),BorderLayout.WEST);

        JButton copyBtn=UI.button("Copy",new Color(55,60,70));
        copyBtn.setBorder(new EmptyBorder(2,8,2,8));
        copyBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                StringSelection sel=new StringSelection(code);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel,null);
                UI.info(ChatView.this,"Code copied");
            }
        });
        top.add(copyBtn,BorderLayout.EAST);

        JTextArea area=new JTextArea(code);
        area.setEditable(false);
        area.setOpaque(false);
        area.setForeground(new Color(220,230,240));
        area.setFont(new Font("Monospaced",Font.PLAIN,12));
        area.setTabSize(4);

        JPanel inner=new JPanel(new BorderLayout(0,6));
        inner.setOpaque(false);
        inner.add(top,BorderLayout.NORTH);
        inner.add(area,BorderLayout.CENTER);
        b.add(inner,BorderLayout.CENTER);
        return b;
    }
}