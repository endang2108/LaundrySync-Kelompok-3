package com.laundrysync.server.service;

import com.laundrysync.server.dao.CustomerDAO;
import com.laundrysync.server.model.Customer;
import java.sql.SQLException;
import java.util.List;

public class CustomerService {
    private final CustomerDAO dao=new CustomerDAO();
    public List<Customer> getAll(String q)throws SQLException{return dao.findAll(q);}
    public int create(String nama,String phone,String address)throws SQLException{
        validate(nama,phone);return dao.insert(nama.trim(),phone.trim(),address==null?"":address.trim());
    }
    public boolean update(int id,String nama,String phone,String address)throws SQLException{
        validate(nama,phone);if(id<=0)throw new IllegalArgumentException("ID pelanggan tidak valid.");
        return dao.update(id,nama.trim(),phone.trim(),address==null?"":address.trim());
    }
    public boolean delete(int id)throws SQLException{
        if(id<=0)throw new IllegalArgumentException("ID pelanggan tidak valid.");
        return dao.delete(id);
    }
    private void validate(String n,String p){
        if(n==null||n.trim().isEmpty())throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        if(p==null||p.trim().isEmpty())throw new IllegalArgumentException("Nomor telepon wajib diisi.");
    }
}
