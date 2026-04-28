package com.knowquest.config;

import com.knowquest.controller.*;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

/**
 * Knowquest 应用主类
 */
public class KnowquestApplication extends ResourceConfig {
    
    private static final Logger LOGGER = Logger.getLogger(KnowquestApplication.class.getName());
    private static final String BASE_URI = "http://localhost:8080/";
    
    public KnowquestApplication() {
        // 注册资源类
        packages("com.knowquest.controller");
        
        // 注册 Jackson 用于 JSON 处理
        register(JacksonFeature.class);
        
        // 启用 CORS
        register(CorsFilter.class);
        
        LOGGER.info("Knowquest Application initialized");
    }
    
    public static HttpServer startServer() {
        return GrizzlyHttpServerFactory.createHttpServer(
            URI.create(BASE_URI), 
            new KnowquestApplication()
        );
    }
    
    public static void main(String[] args) throws IOException {
        final HttpServer server = startServer();
        LOGGER.info("Knowquest Server started at " + BASE_URI);
        LOGGER.info("API endpoints available:");
        LOGGER.info("  - GET/POST /api/questions");
        LOGGER.info("  - GET/POST /api/answers");
        LOGGER.info("  - GET/POST /api/users");
        LOGGER.info("  - GET/POST /api/tags");
        LOGGER.info("\nPress Enter to stop the server...");
        
        System.in.read();
        server.shutdownNow();
    }
}
