package com.laundrysync.client.controller;
import com.laundrysync.client.model.User;
import com.laundrysync.client.network.ApiClient;
import com.laundrysync.client.view.LoginFrame;
import com.laundrysync.client.view.MainFrame;
import javax.swing.*;

public class LoginController {
    private final ApiClient api;
    public LoginController(ApiClient api){this.api=api;}
    public void login(LoginFrame view,String username,String password){
        if(username.isBlank()||password.isBlank()){view.showError("Username dan password wajib diisi.");return;}
        view.setBusy(true);
        new SwingWorker<User,Void>(){
            protected User doInBackground()throws Exception{return api.login(username,password);}
            protected void done(){
                view.setBusy(false);
                try{User u=get();view.dispose();new MainFrame(api,u).setVisible(true);}
                catch(Exception e){view.showError(rootMessage(e));}
            }
        }.execute();
    }
    private String rootMessage(Exception e){
        Throwable c=e.getCause();return c!=null&&c.getMessage()!=null?c.getMessage():e.getMessage();
    }
}
