package com.laundrysync.client.view;
import com.laundrysync.client.model.User;
import com.laundrysync.client.network.ApiClient;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final JPanel content=new JPanel(new CardLayout());
    private final CardLayout cards=(CardLayout)content.getLayout();
    public MainFrame(ApiClient api,User user){
        super("LaundrySync - Sistem Manajemen Laundry");
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1280,760);setMinimumSize(new Dimension(1000,650));setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout());root.setBackground(Theme.BG);
        JPanel side=new JPanel();side.setBackground(Theme.NAVY);side.setPreferredSize(new Dimension(260,0));side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));
        JLabel brand=new JLabel("LaundrySync");brand.setForeground(Color.WHITE);brand.setFont(new Font("SansSerif",Font.BOLD,24));brand.setBorder(BorderFactory.createEmptyBorder(28,20,2,0));
        JLabel sub=new JLabel("MANAGEMENT SYSTEM");sub.setForeground(new Color(170,190,215));sub.setBorder(BorderFactory.createEmptyBorder(0,21,38,10));
        side.add(brand);side.add(sub);
        JButton dash=nav("Dashboard"), users=nav("Manajemen Pengguna"), customers=nav("Manajemen Pelanggan");
        side.add(dash);side.add(Box.createVerticalStrut(9));side.add(users);side.add(Box.createVerticalStrut(9));side.add(customers);
        side.add(Box.createVerticalGlue());
        JButton logout=nav("Logout");side.add(logout);side.add(Box.createVerticalStrut(18));
        JPanel header=new JPanel(new BorderLayout());header.setBackground(Color.WHITE);header.setBorder(BorderFactory.createEmptyBorder(18,28,18,28));
        JLabel page=new JLabel("Dashboard");page.setFont(new Font("SansSerif",Font.BOLD,28));page.setForeground(Theme.NAVY);
        JLabel who=new JLabel(user.nama+"  |  "+user.role);who.setFont(new Font("SansSerif",Font.BOLD,13));
        header.add(page,BorderLayout.WEST);header.add(who,BorderLayout.EAST);
        JLabel pageRef=page;
        DashboardPanel dashboard=new DashboardPanel(api,user,
                ()->{cards.show(content,"Users");pageRef.setText("Manajemen Pengguna");},
                ()->{cards.show(content,"Customers");pageRef.setText("Manajemen Pelanggan");});
        content.add(dashboard,"Dashboard");
        content.add(new UserPanel(api,user), "Users");
        content.add(new CustomerPanel(api), "Customers");
        dash.addActionListener(e->{cards.show(content,"Dashboard");page.setText("Dashboard");dashboard.load();});
        users.addActionListener(e->{cards.show(content,"Users");page.setText("Manajemen Pengguna");});
        customers.addActionListener(e->{cards.show(content,"Customers");page.setText("Manajemen Pelanggan");});
        logout.addActionListener(e->{dispose();new LoginFrame(api).setVisible(true);});
        root.add(side,BorderLayout.WEST);root.add(header,BorderLayout.NORTH);root.add(content,BorderLayout.CENTER);
        setContentPane(root);
    }
    private JButton nav(String s){JButton b=Theme.button(s,Theme.BLUE);b.setMaximumSize(new Dimension(215,42));b.setAlignmentX(Component.CENTER_ALIGNMENT);return b;}
}
