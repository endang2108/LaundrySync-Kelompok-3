package com.laundrysync.client;
import com.laundrysync.client.network.ApiClient;
import com.laundrysync.client.view.LoginFrame;
import javax.swing.*;
public class MainClient {
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
            new LoginFrame(new ApiClient()).setVisible(true);
        });
    }
}
