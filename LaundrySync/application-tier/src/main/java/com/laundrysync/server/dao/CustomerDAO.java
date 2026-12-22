package com.laundrysync.server.dao;

import com.laundrysync.server.config.Database;
import com.laundrysync.server.model.Customer;
import java.sql.*;
import java.util.*;

public class CustomerDAO {
    private Customer map(ResultSet r)throws SQLException{
        return new Customer(r.getInt("id_pelanggan"),r.getString("nama"),r.getString("no_telepon"),r.getString("alamat"));
    }
    public List<Customer> findAll(String keyword)throws SQLException{
        List<Customer> out=new ArrayList<>();
        String sql="SELECT * FROM pelanggan WHERE nama LIKE ? OR no_telepon LIKE ? ORDER BY id_pelanggan DESC";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            String k="%"+(keyword==null?"":keyword)+"%";p.setString(1,k);p.setString(2,k);
            try(ResultSet r=p.executeQuery()){while(r.next())out.add(map(r));}
        }return out;
    }
    public int insert(String nama,String phone,String address)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(
                "INSERT INTO pelanggan(nama,no_telepon,alamat) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            p.setString(1,nama);p.setString(2,phone);p.setString(3,address);p.executeUpdate();
            try(ResultSet r=p.getGeneratedKeys()){return r.next()?r.getInt(1):0;}
        }
    }
    public boolean update(int id,String nama,String phone,String address)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(
                "UPDATE pelanggan SET nama=?,no_telepon=?,alamat=? WHERE id_pelanggan=?")){
            p.setString(1,nama);p.setString(2,phone);p.setString(3,address);p.setInt(4,id);return p.executeUpdate()>0;
        }
    }
    public boolean delete(int id)throws SQLException{
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(
                "DELETE FROM pelanggan WHERE id_pelanggan=?")){
            p.setInt(1,id);return p.executeUpdate()>0;
        }
    }
}
