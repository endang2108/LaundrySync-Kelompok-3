package com.laundrysync.client.network;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.laundrysync.client.config.AppConfig;
import com.laundrysync.client.model.Customer;
import com.laundrysync.client.model.DashboardSummary;
import com.laundrysync.client.model.User;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

public class ApiClient {
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final Gson gson=new Gson();
    private String request(String method,String path,Object data)throws Exception{
        HttpRequest.Builder b=HttpRequest.newBuilder().uri(URI.create(AppConfig.API_BASE+path))
                .timeout(Duration.ofSeconds(20)).header("Content-Type","application/json");
        String json=data==null?"":gson.toJson(data);
        switch(method){
            case "GET" -> b.GET();
            case "DELETE" -> b.DELETE();
            case "POST" -> b.POST(HttpRequest.BodyPublishers.ofString(json));
            case "PUT" -> b.PUT(HttpRequest.BodyPublishers.ofString(json));
            default -> throw new IllegalArgumentException("Method tidak didukung");
        }
        HttpResponse<String> r=http.send(b.build(),HttpResponse.BodyHandlers.ofString());
        if(r.statusCode()<200||r.statusCode()>=300){
            try{var obj=gson.fromJson(r.body(),Map.class);throw new RuntimeException(String.valueOf(obj.get("message")));}
            catch(RuntimeException e){throw e;}catch(Exception e){throw new RuntimeException("HTTP "+r.statusCode());}
        }
        return r.body();
    }
    public User login(String username,String password)throws Exception{
        String s=request("POST","/auth/login",Map.of("username",username,"password",password));
        return gson.fromJson(com.google.gson.JsonParser.parseString(s).getAsJsonObject().getAsJsonObject("user"),User.class);
    }
    public DashboardSummary dashboardSummary()throws Exception{
        return gson.fromJson(request("GET","/dashboard/summary",null),DashboardSummary.class);
    }
    public List<User> users(String q)throws Exception{
        String s=request("GET","/users?q="+URLEncoder.encode(q,StandardCharsets.UTF_8),null);
        return gson.fromJson(s,new TypeToken<List<User>>(){}.getType());
    }
    public void createUser(Map<String,String> d)throws Exception{request("POST","/users",d);}
    public void updateUser(int id,Map<String,String>d)throws Exception{request("PUT","/users/"+id,d);}
    public void deleteUser(int id)throws Exception{request("DELETE","/users/"+id,null);}
    public List<Customer> customers(String q)throws Exception{
        String s=request("GET","/customers?q="+URLEncoder.encode(q,StandardCharsets.UTF_8),null);
        return gson.fromJson(s,new TypeToken<List<Customer>>(){}.getType());
    }
    public void createCustomer(Map<String,String>d)throws Exception{request("POST","/customers",d);}
    public void updateCustomer(int id,Map<String,String>d)throws Exception{request("PUT","/customers/"+id,d);}
    public void deleteCustomer(int id)throws Exception{request("DELETE","/customers/"+id,null);}
}
