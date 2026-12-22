package com.laundrysync.client.view;
import com.laundrysync.client.model.User;
import com.laundrysync.client.network.ApiClient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class UserPanel extends JPanel {
    private final ApiClient api; private final User logged;
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Nama","Username","Role","No. Telepon"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model); private final JTextField search=new JTextField(22);
    public UserPanel(ApiClient api,User logged){
        this.api=api;this.logged=logged;setLayout(new BorderLayout(0,15));setBackground(Theme.BG);setBorder(BorderFactory.createEmptyBorder(25,28,22,28));
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        JLabel desc=new JLabel("Kelola akun Admin dan Petugas LaundrySync.");desc.setFont(new Font("SansSerif",Font.PLAIN,15));top.add(desc,BorderLayout.NORTH);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,10,16));actions.setOpaque(false);
        JButton add=Theme.button("Tambah Pengguna",Theme.BLUE),edit=Theme.button("Edit Pengguna",new Color(230,155,20)),del=Theme.button("Hapus",new Color(205,45,52)),refresh=Theme.button("Refresh",new Color(25,155,80));
        actions.add(add);actions.add(edit);actions.add(del);actions.add(refresh);top.add(actions,BorderLayout.CENTER);
        JPanel find=new JPanel(new FlowLayout(FlowLayout.LEFT));find.setOpaque(false);find.add(new JLabel("Cari Pengguna:"));find.add(search);JButton go=Theme.button("Cari",Theme.NAVY);find.add(go);top.add(find,BorderLayout.SOUTH);
        Theme.styleTable(table);JScrollPane scroll=new JScrollPane(table);scroll.getViewport().setBackground(Color.WHITE);
        add(top,BorderLayout.NORTH);add(scroll,BorderLayout.CENTER);
        add.addActionListener(e->form(null));edit.addActionListener(e->{int r=table.getSelectedRow();if(r>=0)form((int)model.getValueAt(r,0));else info("Pilih pengguna terlebih dahulu.");});
        del.addActionListener(e->deleteSelected());refresh.addActionListener(e->load());go.addActionListener(e->load());search.addActionListener(e->load());
        load();
    }
    private void load(){
        setBusy(true);new SwingWorker<java.util.List<User>,Void>(){
            protected java.util.List<User> doInBackground()throws Exception{return api.users(search.getText().trim());}
            protected void done(){try{model.setRowCount(0);for(User u:get())model.addRow(new Object[]{u.idUser,u.nama,u.username,u.role,u.noTelepon});}
                catch(Exception e){error(e);}setBusy(false);}
        }.execute();
    }
    private void form(Integer id){
        boolean editing=id!=null;JTextField nama=new JTextField(),username=new JTextField(),phone=new JTextField();JPasswordField pass=new JPasswordField();
        JComboBox<String> role=new JComboBox<>(new String[]{"PETUGAS","ADMIN"});
        if(editing){int r=table.getSelectedRow();nama.setText(String.valueOf(model.getValueAt(r,1)));username.setText(String.valueOf(model.getValueAt(r,2)));role.setSelectedItem(model.getValueAt(r,3));phone.setText(String.valueOf(model.getValueAt(r,4)));}
        JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Nama"));p.add(nama);p.add(new JLabel("Username"));p.add(username);p.add(new JLabel(editing?"Password baru (kosong = tetap)":"Password"));p.add(pass);p.add(new JLabel("Role"));p.add(role);p.add(new JLabel("No. Telepon"));p.add(phone);
        if(JOptionPane.showConfirmDialog(this,p,editing?"Edit Pengguna":"Tambah Pengguna",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            Map<String,String>d=new HashMap<>();d.put("nama",nama.getText().trim());d.put("username",username.getText().trim());d.put("password",new String(pass.getPassword()));d.put("role",String.valueOf(role.getSelectedItem()));d.put("noTelepon",phone.getText().trim());
            runTask(()->{if(editing)api.updateUser(id,d);else api.createUser(d);},"Data pengguna berhasil disimpan.");
        }
    }
    private void deleteSelected(){
        int r=table.getSelectedRow();if(r<0){info("Pilih pengguna terlebih dahulu.");return;}
        int id=(int)model.getValueAt(r,0);
        if(id==logged.idUser){info("Akun yang sedang digunakan tidak dapat dihapus.");return;}
        if(JOptionPane.showConfirmDialog(this,"Hapus pengguna terpilih?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            runTask(()->api.deleteUser(id),"Pengguna berhasil dihapus.");
    }
    private void runTask(Throwing task,String msg){setBusy(true);new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{task.run();return null;}
        protected void done(){try{get();info(msg);load();}catch(Exception e){error(e);}setBusy(false);}}.execute();}
    private void setBusy(boolean b){setCursor(Cursor.getPredefinedCursor(b?Cursor.WAIT_CURSOR:Cursor.DEFAULT_CURSOR));}
    private void info(String s){JOptionPane.showMessageDialog(this,s);}
    private void error(Exception e){Throwable c=e.getCause();JOptionPane.showMessageDialog(this,c!=null?c.getMessage():e.getMessage(),"Kesalahan",JOptionPane.ERROR_MESSAGE);}
    @FunctionalInterface private interface Throwing{void run()throws Exception;}
}
