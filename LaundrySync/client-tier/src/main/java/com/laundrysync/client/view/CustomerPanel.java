package com.laundrysync.client.view;
import com.laundrysync.client.model.Customer;
import com.laundrysync.client.network.ApiClient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class CustomerPanel extends JPanel {
    private final ApiClient api;
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Nama Pelanggan","No. Telepon","Alamat"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);private final JTextField search=new JTextField(22);
    public CustomerPanel(ApiClient api){
        this.api=api;setLayout(new BorderLayout(0,15));setBackground(Theme.BG);setBorder(BorderFactory.createEmptyBorder(25,28,22,28));
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);JLabel desc=new JLabel("Kelola data pelanggan laundry.");desc.setFont(new Font("SansSerif",Font.PLAIN,15));top.add(desc,BorderLayout.NORTH);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,10,16));actions.setOpaque(false);
        JButton add=Theme.button("Tambah Pelanggan",Theme.BLUE),edit=Theme.button("Edit Pelanggan",new Color(230,155,20)),del=Theme.button("Hapus",new Color(205,45,52)),refresh=Theme.button("Refresh",new Color(25,155,80));
        actions.add(add);actions.add(edit);actions.add(del);actions.add(refresh);top.add(actions,BorderLayout.CENTER);
        JPanel find=new JPanel(new FlowLayout(FlowLayout.LEFT));find.setOpaque(false);find.add(new JLabel("Cari Pelanggan:"));find.add(search);JButton go=Theme.button("Cari",Theme.NAVY);find.add(go);top.add(find,BorderLayout.SOUTH);
        Theme.styleTable(table);add(top,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        add.addActionListener(e->form(null));edit.addActionListener(e->{int r=table.getSelectedRow();if(r<0){info("Pilih pelanggan terlebih dahulu.");return;}form((int)model.getValueAt(r,0));});
        del.addActionListener(e->deleteSelected());refresh.addActionListener(e->load());go.addActionListener(e->load());search.addActionListener(e->load());load();
    }
    private void load(){setBusy(true);new SwingWorker<java.util.List<Customer>,Void>(){
        protected java.util.List<Customer> doInBackground()throws Exception{return api.customers(search.getText().trim());}
        protected void done(){try{model.setRowCount(0);for(Customer c:get())model.addRow(new Object[]{c.idPelanggan,c.nama,c.noTelepon,c.alamat});}
            catch(Exception e){error(e);}setBusy(false);}
    }.execute();}
    private void form(Integer id){
        boolean editing=id!=null;JTextField nama=new JTextField(),phone=new JTextField();JTextArea address=new JTextArea(3,20);
        if(editing){int r=table.getSelectedRow();nama.setText(String.valueOf(model.getValueAt(r,1)));phone.setText(String.valueOf(model.getValueAt(r,2)));address.setText(String.valueOf(model.getValueAt(r,3)));}
        JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Nama"));p.add(nama);p.add(new JLabel("No. Telepon"));p.add(phone);p.add(new JLabel("Alamat"));p.add(new JScrollPane(address));
        if(JOptionPane.showConfirmDialog(this,p,editing?"Edit Pelanggan":"Tambah Pelanggan",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            Map<String,String>d=new HashMap<>();d.put("nama",nama.getText().trim());d.put("noTelepon",phone.getText().trim());d.put("alamat",address.getText().trim());
            runTask(()->{if(editing)api.updateCustomer(id,d);else api.createCustomer(d);},"Data pelanggan berhasil disimpan.");
        }
    }
    private void deleteSelected(){int r=table.getSelectedRow();if(r<0){info("Pilih pelanggan terlebih dahulu.");return;}int id=(int)model.getValueAt(r,0);
        if(JOptionPane.showConfirmDialog(this,"Hapus pelanggan terpilih?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            runTask(()->api.deleteCustomer(id),"Pelanggan berhasil dihapus.");}
    private void runTask(Throwing task,String msg){setBusy(true);new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{task.run();return null;}
        protected void done(){try{get();info(msg);load();}catch(Exception e){error(e);}setBusy(false);}}.execute();}
    private void setBusy(boolean b){setCursor(Cursor.getPredefinedCursor(b?Cursor.WAIT_CURSOR:Cursor.DEFAULT_CURSOR));}
    private void info(String s){JOptionPane.showMessageDialog(this,s);}
    private void error(Exception e){Throwable c=e.getCause();JOptionPane.showMessageDialog(this,c!=null?c.getMessage():e.getMessage(),"Kesalahan",JOptionPane.ERROR_MESSAGE);}
    @FunctionalInterface private interface Throwing{void run()throws Exception;}
}
