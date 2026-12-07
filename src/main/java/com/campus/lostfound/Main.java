package com.campus.lostfound;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.sql.*;
import java.util.function.Consumer;

public class Main {
    private JFrame frame;
    private User currentUser;
    private JPanel content;
    private CardLayout pageLayout;
    private JTable browseTable, claimsTable, adminTable;
    private DefaultTableModel browseModel, claimsModel, adminModel;
    private JTextField searchField;
    private JComboBox<String> filterBox;

    private static final Color NAVY = new Color(20,36,58), NAVY2 = new Color(29,49,75);
    private static final Color GOLD = new Color(213,179,107), BG = new Color(244,246,249);
    private static final Color WHITE = Color.WHITE, INK = new Color(35,48,65), MUTED = new Color(116,128,144);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { setLook(); new Main().showLogin(); });
    }
    private static void setLook() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        UIManager.put("OptionPane.messageFont", BODY); UIManager.put("OptionPane.buttonFont", BOLD);
    }
    private JPanel panel(Color c) { JPanel p = new JPanel(); p.setBackground(c); return p; }
    private JLabel label(String s, int size, boolean bold, Color color) {
        JLabel l = new JLabel(s); l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size)); l.setForeground(color); return l;
    }
    private JButton button(String text, boolean primary) {
        JButton b = new JButton(text); b.setUI(new BasicButtonUI()); b.setFont(BOLD); b.setForeground(primary ? WHITE : NAVY);
        b.setBackground(primary ? NAVY : WHITE); b.setFocusPainted(false); b.setOpaque(true); b.setContentAreaFilled(true); b.setBorderPainted(true);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? NAVY : new Color(218,222,228)), new EmptyBorder(10,17,10,17)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    private void field(JComponent c) {
        c.setFont(BODY); c.setForeground(INK); c.setBackground(WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(218,223,230)), new EmptyBorder(9,11,9,11)));
    }
    private JPanel card() {
        JPanel p = new JPanel(); p.setBackground(WHITE); p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230,233,238)), new EmptyBorder(20,20,20,20))); return p;
    }
    private void showLogin() {
        frame = new JFrame("Campus Lost & Found | Campus Connect"); frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000,650); frame.setMinimumSize(new Dimension(850,570)); frame.setLocationRelativeTo(null);
        JPanel root = new JPanel(new GridLayout(1,2)); root.setBackground(BG);
        JPanel hero = new JPanel(); hero.setBackground(NAVY); hero.setLayout(new BoxLayout(hero,BoxLayout.Y_AXIS)); hero.setBorder(new EmptyBorder(65,55,50,45));
        hero.add(label("CAMPUS / CONNECT",16,true,GOLD)); hero.add(Box.createVerticalStrut(105));
        hero.add(label("Lost something?",32,true,WHITE)); hero.add(Box.createVerticalStrut(5)); hero.add(label("Found something?",32,true,WHITE));
        hero.add(Box.createVerticalStrut(22)); hero.add(label("A smarter campus community to report,",16,false,new Color(215,222,232)));
        hero.add(Box.createVerticalStrut(5)); hero.add(label("discover and reunite people with their",16,false,new Color(215,222,232)));
        hero.add(Box.createVerticalStrut(5)); hero.add(label("belongings.",16,false,new Color(215,222,232)));
        hero.add(Box.createVerticalGlue()); hero.add(label("✦   REPORT   •   DISCOVER   •   REUNITE",12,true,GOLD));
        JPanel right = new JPanel(new GridBagLayout()); right.setBackground(BG);
        JPanel form = card(); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS)); form.setPreferredSize(new Dimension(390,440));
        JLabel title = label("Welcome back",28,true,NAVY), sub = label("Sign in to your campus account",14,false,MUTED);
        JTextField email = new JTextField(); JPasswordField pass = new JPasswordField(); field(email); field(pass);
        email.setMaximumSize(new Dimension(Integer.MAX_VALUE,44)); pass.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        JButton login = button("Sign in",true), register = button("Create student account",false);
        login.setAlignmentX(Component.LEFT_ALIGNMENT); register.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title); form.add(Box.createVerticalStrut(7)); form.add(sub); form.add(Box.createVerticalStrut(30));
        form.add(label("EMAIL ADDRESS",11,true,MUTED)); form.add(Box.createVerticalStrut(8)); form.add(email);
        form.add(Box.createVerticalStrut(19)); form.add(label("PASSWORD",11,true,MUTED)); form.add(Box.createVerticalStrut(8)); form.add(pass);
        form.add(Box.createVerticalStrut(25)); form.add(login); form.add(Box.createVerticalStrut(12)); form.add(register);
        right.add(form); root.add(hero); root.add(right); frame.setContentPane(root);
        login.addActionListener(e -> authenticate(email.getText().trim(),new String(pass.getPassword())));
        pass.addActionListener(e -> login.doClick()); register.addActionListener(e -> registerDialog());
        frame.setVisible(true);
    }
    private void authenticate(String email, String password) {
        try (Connection c=DB.getConnection(); PreparedStatement p=c.prepareStatement("SELECT id,full_name,email,role FROM users WHERE email=? AND password=?")) {
            p.setString(1,email); p.setString(2,password); try(ResultSet r=p.executeQuery()) {
                if(r.next()){ currentUser=new User(r.getInt("id"),r.getString("full_name"),r.getString("email"),r.getString("role")); showDashboard(); }
                else error("Invalid email or password.");
            }
        } catch(SQLException ex){ error("Database connection failed: "+ex.getMessage()); }
    }
    private void registerDialog() {
        JTextField name=new JTextField(), email=new JTextField(); JPasswordField pass=new JPasswordField();
        Object[] fields={"Full name",name,"Email address",email,"Password",pass};
        if(JOptionPane.showConfirmDialog(frame,fields,"Create student account",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(name.getText().isBlank()||email.getText().isBlank()||pass.getPassword().length==0){error("Please complete all fields.");return;}
        try(Connection c=DB.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO users(full_name,email,password,role) VALUES(?,?,?,'STUDENT')")){
            p.setString(1,name.getText().trim());p.setString(2,email.getText().trim());p.setString(3,new String(pass.getPassword()));p.executeUpdate();
            JOptionPane.showMessageDialog(frame,"Your account has been created. Please sign in.");
        }catch(SQLException ex){error("Could not create account. The email may already be registered.\n"+ex.getMessage());}
    }
    private void showDashboard() {
        frame.setTitle("Campus / Connect | Dashboard"); frame.setSize(1200,780); frame.setMinimumSize(new Dimension(980,650)); frame.setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout());root.setBackground(BG);
        JPanel sidebar=new JPanel();sidebar.setBackground(NAVY);sidebar.setPreferredSize(new Dimension(235,0));sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));sidebar.setBorder(new EmptyBorder(28,18,22,18));
        sidebar.add(label("CAMPUS /",14,true,GOLD));sidebar.add(label("CONNECT",22,true,WHITE));sidebar.add(Box.createVerticalStrut(45));
        sidebar.add(nav("▦   Overview","home")); sidebar.add(Box.createVerticalStrut(8)); sidebar.add(nav("⌕   Discover items","browse"));
        sidebar.add(Box.createVerticalStrut(8));sidebar.add(nav("＋   Report an item","report"));sidebar.add(Box.createVerticalStrut(8));sidebar.add(nav("◇   My claims","claims"));
        if(currentUser.isAdmin()){sidebar.add(Box.createVerticalStrut(8));sidebar.add(nav("⚙   Administration","admin"));}
        sidebar.add(Box.createVerticalGlue());sidebar.add(label(currentUser.getName(),14,true,WHITE));sidebar.add(Box.createVerticalStrut(4));sidebar.add(label(currentUser.getRole(),11,false,GOLD));sidebar.add(Box.createVerticalStrut(20));
        JButton logout=button("Log out",false);logout.setAlignmentX(Component.LEFT_ALIGNMENT);sidebar.add(logout);logout.addActionListener(e->{currentUser=null;showLogin();});
        JPanel main=new JPanel(new BorderLayout());main.setBackground(BG);
        JPanel top=new JPanel(new BorderLayout());top.setBackground(WHITE);top.setBorder(new EmptyBorder(20,30,20,30));
        top.add(label("Campus Lost & Found",20,true,NAVY),BorderLayout.WEST);top.add(label("Welcome, "+currentUser.getName(),13,false,MUTED),BorderLayout.EAST);
        pageLayout=new CardLayout();content=new JPanel(pageLayout);content.setBackground(BG);
        content.add(homePage(),"home");content.add(browsePage(),"browse");content.add(reportPage(),"report");content.add(claimsPage(),"claims");if(currentUser.isAdmin())content.add(adminPage(),"admin");
        main.add(top,BorderLayout.NORTH);main.add(content,BorderLayout.CENTER);root.add(sidebar,BorderLayout.WEST);root.add(main,BorderLayout.CENTER);
        frame.setContentPane(root);frame.setVisible(true);pageLayout.show(content,"home");
    }
    private JButton nav(String text,String page){JButton b=new JButton(text);b.setUI(new BasicButtonUI());b.setHorizontalAlignment(SwingConstants.LEFT);b.setFont(BOLD);b.setForeground(WHITE);b.setBackground(NAVY);b.setOpaque(true);b.setContentAreaFilled(true);b.setBorderPainted(false);b.setFocusPainted(false);b.setBorder(new EmptyBorder(13,12,13,8));b.setMaximumSize(new Dimension(210,46));b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->{if(page.equals("browse"))loadBrowse();if(page.equals("claims"))loadClaims();if(page.equals("admin"))loadAdmin();pageLayout.show(content,page);});return b;}
    private JPanel pageBase(){JPanel p=new JPanel(new BorderLayout(0,20));p.setBackground(BG);p.setBorder(new EmptyBorder(28,30,28,30));return p;}
    private JPanel titleBlock(String title,String subtitle){JPanel p=panel(BG);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.add(label(title,25,true,NAVY));p.add(Box.createVerticalStrut(5));p.add(label(subtitle,13,false,MUTED));return p;}
    private JPanel homePage(){JPanel p=pageBase();p.add(titleBlock("Your campus, connected.","A simple place to report, discover and reunite lost belongings."),BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(1,3,16,0));grid.setBackground(BG);grid.add(statCard("01","Discover items","Browse reports from your campus",GOLD));grid.add(statCard("02","Report an item","Share a lost or found belonging",NAVY2));grid.add(statCard("03","Track claims","Follow your submitted requests",new Color(79,126,116)));
        JPanel center=new JPanel(new BorderLayout(0,18));center.setBackground(BG);center.add(grid,BorderLayout.NORTH);JPanel welcome=card();welcome.setLayout(new BoxLayout(welcome,BoxLayout.Y_AXIS));welcome.add(label("Make a little difference today.",21,true,NAVY));welcome.add(Box.createVerticalStrut(12));welcome.add(label("If you have found something, report it so its owner can find it.",14,false,MUTED));welcome.add(Box.createVerticalStrut(6));welcome.add(label("If you have lost something, browse recent reports or submit a claim.",14,false,MUTED));center.add(welcome,BorderLayout.CENTER);p.add(center,BorderLayout.CENTER);return p;}
    private JPanel statCard(String n,String title,String desc,Color accent){JPanel p=card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.add(label(n,12,true,accent));p.add(Box.createVerticalStrut(18));p.add(label(title,19,true,NAVY));p.add(Box.createVerticalStrut(8));p.add(label(desc,12,false,MUTED));return p;}
    private DefaultTableModel model(String... cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private JTable table(DefaultTableModel m){JTable t=new JTable(m);t.setFont(BODY);t.setRowHeight(38);t.setForeground(INK);t.setGridColor(new Color(235,238,242));t.setSelectionBackground(new Color(235,229,215));t.setSelectionForeground(NAVY);t.getTableHeader().setFont(BOLD);t.getTableHeader().setForeground(NAVY);t.getTableHeader().setBackground(new Color(246,247,249));t.setFillsViewportHeight(true);return t;}
    private JPanel browsePage(){JPanel p=pageBase();p.add(titleBlock("Discover items","Search items reported by students across campus."),BorderLayout.NORTH);
        JPanel wrap=card();wrap.setLayout(new BorderLayout(12,14));JPanel filters=panel(WHITE);filters.setLayout(new BorderLayout(10,0));searchField=new JTextField();field(searchField);filterBox=new JComboBox<>(new String[]{"ALL","LOST","FOUND"});field(filterBox);JButton search=button("Search",true);filters.add(filterBox,BorderLayout.WEST);filters.add(searchField,BorderLayout.CENTER);filters.add(search,BorderLayout.EAST);
        browseModel=model("ID","ITEM","CATEGORY","LOCATION","TYPE","STATUS","REPORTED BY");browseTable=table(browseModel);JButton claim=button("Request claim",true);JPanel bottom=panel(WHITE);bottom.setLayout(new FlowLayout(FlowLayout.RIGHT));bottom.add(claim);wrap.add(filters,BorderLayout.NORTH);wrap.add(new JScrollPane(browseTable),BorderLayout.CENTER);wrap.add(bottom,BorderLayout.SOUTH);p.add(wrap,BorderLayout.CENTER);
        search.addActionListener(e->loadBrowse());searchField.addActionListener(e->loadBrowse());claim.addActionListener(e->submitClaim());loadBrowse();return p;}
    private void loadBrowse(){if(browseModel==null)return;browseModel.setRowCount(0);String keyword=searchField==null?"":searchField.getText().trim();String type=filterBox==null?"ALL":filterBox.getSelectedItem().toString();
        String sql="SELECT i.id,i.title,i.category,i.location,i.item_type,i.status,u.full_name FROM items i JOIN users u ON i.reported_by=u.id WHERE i.status IN ('OPEN','CLAIM_PENDING') AND (i.title LIKE ? OR i.category LIKE ? OR i.location LIKE ?) "+(type.equals("ALL")?"":"AND i.item_type=? ")+"ORDER BY i.created_at DESC";
        try(Connection c=DB.getConnection();PreparedStatement q=c.prepareStatement(sql)){String k="%"+keyword+"%";q.setString(1,k);q.setString(2,k);q.setString(3,k);if(!type.equals("ALL"))q.setString(4,type);try(ResultSet r=q.executeQuery()){while(r.next())browseModel.addRow(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7)});}}catch(SQLException ex){error(ex.getMessage());}}
    private void submitClaim(){int row=browseTable.getSelectedRow();if(row<0){error("Select an item first.");return;}int id=(int)browseModel.getValueAt(row,0);String status=browseModel.getValueAt(row,5).toString();if(status.equals("CLAIMED")||status.equals("CLOSED")){error("This item is no longer available.");return;}String msg=JOptionPane.showInputDialog(frame,"Describe why this item belongs to you:");if(msg==null||msg.isBlank())return;
        try(Connection c=DB.getConnection();PreparedStatement q=c.prepareStatement("INSERT INTO claims(item_id,claimant_id,message) VALUES(?,?,?)")){q.setInt(1,id);q.setInt(2,currentUser.getId());q.setString(3,msg.trim());q.executeUpdate();try(PreparedStatement u=c.prepareStatement("UPDATE items SET status='CLAIM_PENDING' WHERE id=? AND status='OPEN'")){u.setInt(1,id);u.executeUpdate();}JOptionPane.showMessageDialog(frame,"Your claim request has been submitted.");loadBrowse();}catch(SQLException ex){error(ex.getMessage());}}
    private JPanel reportPage(){JPanel p=pageBase();p.add(titleBlock("Report an item","Give the campus community enough detail to identify it."),BorderLayout.NORTH);JPanel form=card();form.setLayout(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(9,10,9,10);g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;
        JTextField name=new JTextField(),category=new JTextField(),location=new JTextField();JComboBox<String> type=new JComboBox<>(new String[]{"LOST","FOUND"});JTextArea desc=new JTextArea(5,25);desc.setLineWrap(true);desc.setWrapStyleWord(true);field(name);field(category);field(location);field(type);field(desc);
        addFormRow(form,g,0,"Item name",name);addFormRow(form,g,1,"Category",category);addFormRow(form,g,2,"Location",location);addFormRow(form,g,3,"Report type",type);addFormRow(form,g,4,"Description",new JScrollPane(desc));
        JButton submit=button("Submit report",true);g.gridx=1;g.gridy=5;g.anchor=GridBagConstraints.EAST;form.add(submit,g);submit.addActionListener(e->{if(name.getText().isBlank()||category.getText().isBlank()||location.getText().isBlank()){error("Item name, category and location are required.");return;}try(Connection c=DB.getConnection();PreparedStatement q=c.prepareStatement("INSERT INTO items(title,category,description,location,item_type,reported_by) VALUES(?,?,?,?,?,?)")){q.setString(1,name.getText().trim());q.setString(2,category.getText().trim());q.setString(3,desc.getText().trim());q.setString(4,location.getText().trim());q.setString(5,type.getSelectedItem().toString());q.setInt(6,currentUser.getId());q.executeUpdate();JOptionPane.showMessageDialog(frame,"Your report has been submitted.");name.setText("");category.setText("");location.setText("");desc.setText("");}catch(SQLException ex){error(ex.getMessage());}});
        JPanel holder=panel(BG);holder.setLayout(new GridBagLayout());holder.add(form);p.add(holder,BorderLayout.CENTER);return p;}
    private void addFormRow(JPanel p,GridBagConstraints g,int row,String text,JComponent c){g.gridx=0;g.gridy=row;g.weightx=0;g.gridwidth=1;p.add(label(text.toUpperCase(),11,true,MUTED),g);g.gridx=1;g.weightx=1;c.setPreferredSize(new Dimension(420,row==4?115:42));p.add(c,g);}
    private JPanel claimsPage(){JPanel p=pageBase();p.add(titleBlock("My claims","Keep track of the claim requests you have submitted."),BorderLayout.NORTH);JPanel wrap=card();wrap.setLayout(new BorderLayout());claimsModel=model("CLAIM ID","ITEM","MESSAGE","STATUS","SUBMITTED");claimsTable=table(claimsModel);wrap.add(new JScrollPane(claimsTable));p.add(wrap,BorderLayout.CENTER);loadClaims();return p;}
    private void loadClaims(){if(claimsModel==null)return;claimsModel.setRowCount(0);try(Connection c=DB.getConnection();PreparedStatement q=c.prepareStatement("SELECT c.id,i.title,c.message,c.status,c.created_at FROM claims c JOIN items i ON c.item_id=i.id WHERE c.claimant_id=? ORDER BY c.created_at DESC")){q.setInt(1,currentUser.getId());try(ResultSet r=q.executeQuery()){while(r.next())claimsModel.addRow(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getTimestamp(5)});}}catch(SQLException ex){error(ex.getMessage());}}
    private JPanel adminPage(){JPanel p=pageBase();p.add(titleBlock("Claim management","Review requests and update their status."),BorderLayout.NORTH);JPanel wrap=card();wrap.setLayout(new BorderLayout(0,12));adminModel=model("CLAIM ID","ITEM","CLAIMANT","MESSAGE");adminTable=table(adminModel);JPanel actions=panel(WHITE);actions.setLayout(new FlowLayout(FlowLayout.RIGHT));JButton refresh=button("Refresh",false),approve=button("Approve claim",true),reject=button("Reject",false);actions.add(refresh);actions.add(reject);actions.add(approve);wrap.add(new JScrollPane(adminTable),BorderLayout.CENTER);wrap.add(actions,BorderLayout.SOUTH);p.add(wrap,BorderLayout.CENTER);refresh.addActionListener(e->loadAdmin());approve.addActionListener(e->updateClaim("APPROVED"));reject.addActionListener(e->updateClaim("REJECTED"));loadAdmin();return p;}
    private void loadAdmin(){if(adminModel==null)return;adminModel.setRowCount(0);try(Connection c=DB.getConnection();PreparedStatement q=c.prepareStatement("SELECT c.id,i.title,u.full_name,c.message FROM claims c JOIN items i ON c.item_id=i.id JOIN users u ON c.claimant_id=u.id WHERE c.status='PENDING' ORDER BY c.created_at")){try(ResultSet r=q.executeQuery()){while(r.next())adminModel.addRow(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4)});}}catch(SQLException ex){error(ex.getMessage());}}
    private void updateClaim(String status){int row=adminTable.getSelectedRow();if(row<0){error("Select a pending claim first.");return;}int id=(int)adminModel.getValueAt(row,0);try(Connection c=DB.getConnection()){c.setAutoCommit(false);try(PreparedStatement q=c.prepareStatement("UPDATE claims SET status=? WHERE id=?")){q.setString(1,status);q.setInt(2,id);q.executeUpdate();}try(PreparedStatement q=c.prepareStatement("UPDATE items SET status=? WHERE id=(SELECT item_id FROM claims WHERE id=?)")){q.setString(1,status.equals("APPROVED")?"CLAIMED":"OPEN");q.setInt(2,id);q.executeUpdate();}c.commit();loadAdmin();JOptionPane.showMessageDialog(frame,"Claim marked "+status.toLowerCase()+".");}catch(SQLException ex){error(ex.getMessage());}}
    private void error(String message){JOptionPane.showMessageDialog(frame,message,"Campus / Connect",JOptionPane.ERROR_MESSAGE);}
}
