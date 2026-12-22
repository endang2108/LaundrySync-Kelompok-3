package com.laundrysync.server.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.laundrysync.server.model.User;
import com.laundrysync.server.service.CustomerService;
import com.laundrysync.server.service.DashboardService;
import com.laundrysync.server.service.UserService;
import com.sun.net.httpserver.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.Executors;

public class ApiServer {
    private final Gson gson=new Gson();
    private final UserService users=new UserService();
    private final CustomerService customers=new CustomerService();
    private final DashboardService dashboard=new DashboardService();
    private HttpServer server;

    public void start(int port)throws IOException{
        server=HttpServer.create(new InetSocketAddress(port),0);
        server.createContext("/api/",this::handle);
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();
        System.out.println("Application Tier aktif di http://localhost:"+port);
    }
    private void handle(HttpExchange ex)throws IOException{
        addCors(ex);
        if("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())){ex.sendResponseHeaders(204,-1);return;}
        String path=ex.getRequestURI().getPath();
        String method=ex.getRequestMethod();
        try{
            if(path.equals("/api/auth/login")&&method.equals("POST")){
                JsonObject b=body(ex);User u=users.login(str(b,"username"),str(b,"password"));
                if(u==null){send(ex,401,Map.of("message","Username atau password salah."));return;}
                send(ex,200,Map.of("user",u));return;
            }
            if(path.equals("/api/dashboard/summary")&&method.equals("GET")){send(ex,200,dashboard.summary());return;}
            if(path.equals("/api/users")&&method.equals("GET")){
                String q=query(ex,"q");send(ex,200,users.getAll(q));return;
            }
            if(path.equals("/api/users")&&method.equals("POST")){
                JsonObject b=body(ex);int id=users.create(str(b,"nama"),str(b,"username"),str(b,"password"),str(b,"role"),str(b,"noTelepon"));
                send(ex,201,Map.of("id",id,"message","Pengguna berhasil ditambahkan."));return;
            }
            if(path.startsWith("/api/users/")){
                int id=Integer.parseInt(path.substring("/api/users/".length()));
                if(method.equals("PUT")){
                    JsonObject b=body(ex);boolean ok=users.update(id,str(b,"nama"),str(b,"username"),str(b,"password"),str(b,"role"),str(b,"noTelepon"));
                    send(ex,ok?200:404,Map.of("message",ok?"Data pengguna diperbarui.":"Pengguna tidak ditemukan."));return;
                }
                if(method.equals("DELETE")){boolean ok=users.delete(id);send(ex,ok?200:404,Map.of("message",ok?"Pengguna dihapus.":"Pengguna tidak ditemukan."));return;}
            }
            if(path.equals("/api/customers")&&method.equals("GET")){send(ex,200,customers.getAll(query(ex,"q")));return;}
            if(path.equals("/api/customers")&&method.equals("POST")){
                JsonObject b=body(ex);int id=customers.create(str(b,"nama"),str(b,"noTelepon"),str(b,"alamat"));
                send(ex,201,Map.of("id",id,"message","Pelanggan berhasil ditambahkan."));return;
            }
            if(path.startsWith("/api/customers/")){
                int id=Integer.parseInt(path.substring("/api/customers/".length()));
                if(method.equals("PUT")){
                    JsonObject b=body(ex);boolean ok=customers.update(id,str(b,"nama"),str(b,"noTelepon"),str(b,"alamat"));
                    send(ex,ok?200:404,Map.of("message",ok?"Data pelanggan diperbarui.":"Pelanggan tidak ditemukan."));return;
                }
                if(method.equals("DELETE")){boolean ok=customers.delete(id);send(ex,ok?200:404,Map.of("message",ok?"Pelanggan dihapus.":"Pelanggan tidak ditemukan."));return;}
            }
            send(ex,404,Map.of("message","Endpoint tidak ditemukan."));
        }catch(IllegalArgumentException e){send(ex,400,Map.of("message",safe(e.getMessage())));}
         catch(SQLException e){
            String msg=e.getMessage()!=null&&e.getMessage().contains("Duplicate")?"Username atau data duplikat.":"Kesalahan database: "+safe(e.getMessage());
            send(ex,400,Map.of("message",msg));
         }catch(Exception e){send(ex,500,Map.of("message","Kesalahan server: "+safe(e.getMessage())));}
    }
    private JsonObject body(HttpExchange ex)throws IOException{
        try( InputStream in=ex.getRequestBody();
             InputStreamReader r=new InputStreamReader(in,StandardCharsets.UTF_8)){
            return JsonParser.parseReader(r).getAsJsonObject();
        }
    }
    private String str(JsonObject b,String key){return b.has(key)&&!b.get(key).isJsonNull()?b.get(key).getAsString():"";}
    private String query(HttpExchange ex,String key){
        String q=ex.getRequestURI().getRawQuery();if(q==null)return "";
        for(String part:q.split("&")){String[] kv=part.split("=",2);if(kv[0].equals(key)&&kv.length>1)return java.net.URLDecoder.decode(kv[1],StandardCharsets.UTF_8);}
        return "";
    }
    private void send(HttpExchange ex,int status,Object data)throws IOException{
        byte[] bytes=gson.toJson(data).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");
        ex.sendResponseHeaders(status,bytes.length);
        try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
    }
    private void addCors(HttpExchange ex){
        ex.getResponseHeaders().set("Access-Control-Allow-Origin","*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers","Content-Type, Authorization");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods","GET, POST, PUT, DELETE, OPTIONS");
    }
    private String safe(String s){return s==null?"Tidak ada detail":s;}
}
