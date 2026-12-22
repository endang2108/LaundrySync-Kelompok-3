package com.laundrysync.client.view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

public final class Theme {
    public static final Color NAVY=new Color(24,49,83), BLUE=new Color(39,101,220), BG=new Color(242,245,250), TEXT=new Color(35,48,66);
    private Theme(){}

    /**
     * Tombol berwarna. Look and Feel Windows mengabaikan setBackground(), jadi dipakai BasicButtonUI
     * agar warna latar selalu tampil di semua Look and Feel.
     */
    public static JButton button(String text,Color color){
        JButton b=new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);b.setContentAreaFilled(true);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setBackground(color);b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif",Font.BOLD,13));b.setBorder(new EmptyBorder(11,18,11,18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Efek hover dan ditekan
        Color hover=color.darker(), pressed=color.darker().darker();
        b.addMouseListener(new MouseAdapter(){
            @Override public void mouseEntered(MouseEvent e){if(b.isEnabled())b.setBackground(hover);}
            @Override public void mouseExited(MouseEvent e){b.setBackground(color);}
            @Override public void mousePressed(MouseEvent e){if(b.isEnabled())b.setBackground(pressed);}
            @Override public void mouseReleased(MouseEvent e){b.setBackground(b.contains(e.getPoint())?hover:color);}
        });
        return b;
    }

    public static void styleTable(JTable t){
        t.setRowHeight(34);t.setFont(new Font("SansSerif",Font.PLAIN,13));t.setGridColor(new Color(210,216,224));
        t.setSelectionBackground(new Color(213,229,255));t.setSelectionForeground(TEXT);
        // Renderer header sendiri, karena header bawaan Windows mengabaikan warna latar.
        DefaultTableCellRenderer header=new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean sel,boolean focus,int row,int col){
                super.getTableCellRendererComponent(table,value,false,false,row,col);
                setOpaque(true);setBackground(NAVY);setForeground(Color.WHITE);
                setFont(new Font("SansSerif",Font.BOLD,13));setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
                return this;
            }
        };
        t.getTableHeader().setDefaultRenderer(header);
        t.getTableHeader().setReorderingAllowed(false);
    }
}
