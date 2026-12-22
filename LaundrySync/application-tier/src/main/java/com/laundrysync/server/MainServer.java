package com.laundrysync.server;

import com.laundrysync.server.config.Database;
import com.laundrysync.server.dao.UserDAO;
import com.laundrysync.server.http.ApiServer;
import com.laundrysync.server.util.PasswordUtil;

public class MainServer {
    public static void main(String[] args)throws Exception{
        // Seed admin demo jika tabel users masih kosong.
        UserDAO dao=new UserDAO();
        if(dao.findByUsername("admin")==null){
            dao.insert("Administrator","admin", PasswordUtil.hash("admin123"),"ADMIN","");
            System.out.println("Akun demo dibuat: admin / admin123");
        }
        new ApiServer().start(Database.serverPort());
    }
}
