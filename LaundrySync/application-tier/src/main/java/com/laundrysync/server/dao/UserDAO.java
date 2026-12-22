package com.laundrysync.server.dao;

import com.laundrysync.server.config.Database;
import com.laundrysync.server.model.User;
import java.sql.*;
import java.util.*;

public class UserDAO {
    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id_user"), rs.getString("nama"), rs.getString("username"),
                rs.getString("role"), rs.getString("no_telepon"));
    }
    public String findPasswordHash(String username) throws SQLException {
        String sql="SELECT password_hash FROM users WHERE username=?";
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1, username); try(ResultSet r=p.executeQuery()) { return r.next()?r.getString(1):null; }
        }
    }
    public User findByUsername(String username) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(
                "SELECT id_user,nama,username,role,no_telepon FROM users WHERE username=?")) {
            p.setString(1,username); try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}
        }
    }
    public List<User> findAll(String keyword) throws SQLException {
        List<User> out=new ArrayList<>();
        String sql="SELECT id_user,nama,username,role,no_telepon FROM users WHERE nama LIKE ? OR username LIKE ? ORDER BY id_user DESC";
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            String k="%"+(keyword==null?"":keyword)+"%"; p.setString(1,k); p.setString(2,k);
            try(ResultSet r=p.executeQuery()){while(r.next())out.add(map(r));}
        } return out;
    }
    public int insert(String nama,String username,String passwordHash,String role,String phone) throws SQLException {
        String sql="INSERT INTO users(nama,username,password_hash,role,no_telepon) VALUES(?,?,?,?,?)";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            p.setString(1,nama);p.setString(2,username);p.setString(3,passwordHash);p.setString(4,role);p.setString(5,phone);
            p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){return r.next()?r.getInt(1):0;}
        }
    }
    public boolean update(int id,String nama,String username,String role,String phone,String passwordHash) throws SQLException {
        String sql=passwordHash==null
          ?"UPDATE users SET nama=?,username=?,role=?,no_telepon=? WHERE id_user=?"
          :"UPDATE users SET nama=?,username=?,role=?,no_telepon=?,password_hash=? WHERE id_user=?";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,nama);p.setString(2,username);p.setString(3,role);p.setString(4,phone);
            if(passwordHash==null)p.setInt(5,id);else{p.setString(5,passwordHash);p.setInt(6,id);}
            return p.executeUpdate()>0;
        }
    }
    public boolean delete(int id) throws SQLException {
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM users WHERE id_user=?")){
            p.setInt(1,id);return p.executeUpdate()>0;
        }
    }
    public int countAdmins() throws SQLException {
        try(Connection c=Database.getConnection();Statement s=c.createStatement();
            ResultSet r=s.executeQuery("SELECT COUNT(*) FROM users WHERE role='ADMIN'")){r.next();return r.getInt(1);}
    }
}
