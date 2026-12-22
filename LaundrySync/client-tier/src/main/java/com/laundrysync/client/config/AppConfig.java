package com.laundrysync.client.config;
public final class AppConfig {
    private AppConfig(){}
    public static final String API_BASE = System.getenv().getOrDefault("LAUNDRYSYNC_API","http://localhost:8080/api");
}
