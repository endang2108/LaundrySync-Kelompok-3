package com.laundrysync.client.view;
import com.laundrysync.client.controller.LoginController;
import com.laundrysync.client.network.ApiClient;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField username=new JTextField(20);
    private final JPasswordField password=new JPasswordField(20);
    private final JButton login=Theme.button("Login",Theme.BLUE);
    public LoginFrame(ApiClient api){
        super("LaundrySync - Login");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(440,360);setLocationRelativeTo(null);
        JPanel root=new JPanel(new GridBagLayout());root.setBackground(Theme.BG);
        JPanel card=new JPanel();card.setBackground(Color.WHITE);card.setBorder(BorderFactory.createEmptyBorder(28,34,28,34));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel title=new JLabel("LaundrySync");title.setFont(new Font("SansSerif",Font.BOLD,28));title.setForeground(Theme.NAVY);
        JLabel sub=new JLabel("SISTEM MANAJEMEN LAUNDRY");sub.setForeground(Color.GRAY);
        card.add(title);card.add(Box.createVerticalStrut(5));card.add(sub);card.add(Box.createVerticalStrut(25));
        card.add(new JLabel("Username"));card.add(username);card.add(Box.createVerticalStrut(12));
        card.add(new JLabel("Password"));card.add(password);card.add(Box.createVerticalStrut(20));
        login.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(login);
        root.add(card);setContentPane(root);
        LoginController c=new LoginController(api);
        login.addActionListener(e->c.login(this,username.getText().trim(),new String(password.getPassword())));
        password.addActionListener(e->login.doClick());
    }
    public void setBusy(boolean b){login.setEnabled(!b);login.setText(b?"Memproses...":"Login");}
    public void showError(String s){JOptionPane.showMessageDialog(this,s,"Login gagal",JOptionPane.ERROR_MESSAGE);}
}
