package com.laundrysync.server.service;

import com.laundrysync.server.dao.UserDAO;
import com.laundrysync.server.model.User;
import com.laundrysync.server.util.PasswordUtil;
import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDAO dao=new UserDAO();
    public User login(String username,String password)throws SQLException{
        if(blank(username)||blank(password))throw new IllegalArgumentException("Username dan password wajib diisi.");
        String hash=dao.findPasswordHash(username.trim());
        if(hash==null||!PasswordUtil.verify(password,hash))return null;
        return dao.findByUsername(username.trim());
    }
    public List<User> getAll(String q)throws SQLException{return dao.findAll(q);}
    public int create(String nama,String username,String password,String role,String phone)throws SQLException{
        validate(nama,username,role);
        if(blank(password))throw new IllegalArgumentException("Password wajib diisi untuk pengguna baru.");
        return dao.insert(nama.trim(),username.trim(),PasswordUtil.hash(password),role,phone);
    }
    public boolean update(int id,String nama,String username,String password,String role,String phone)throws SQLException{
        validate(nama,username,role);
        String hash=blank(password)?null:PasswordUtil.hash(password);
        return dao.update(id,nama.trim(),username.trim(),role,phone,hash);
    }
    public boolean delete(int id)throws SQLException{
        if(id<=0)throw new IllegalArgumentException("ID pengguna tidak valid.");
        if(dao.countAdmins()<=1)throw new IllegalArgumentException("Admin terakhir tidak boleh dihapus.");
        return dao.delete(id);
    }
    private void validate(String n,String u,String r){
        if(blank(n)||blank(u)||blank(r))throw new IllegalArgumentException("Nama, username, dan role wajib diisi.");
        if(!r.equals("ADMIN")&&!r.equals("PETUGAS"))throw new IllegalArgumentException("Role tidak valid.");
    }
    private boolean blank(String s){return s==null||s.trim().isEmpty();}
}
