package com.knowquest.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.jackson.JacksonFeature;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Knowquest REST API 客户端示例
 */
public class KnowquestClient {
    
    private static final String BASE_URL = "http://localhost:8080/api";
    private final Client client;
    private final ObjectMapper objectMapper;
    
    public KnowquestClient() {
        ClientConfig config = new ClientConfig();
        client = ClientBuilder.newClient(config);
        client.register(JacksonFeature.class);
        objectMapper = new ObjectMapper();
    }
    
    public void runDemo() {
        System.out.println("=== Knowquest API 客户端演示 ===\n");
        
        try {
            // 1. 获取所有问题
            System.out.println("1. 获取所有问题:");
            String questionsJson = getQuestions();
            printJson(questionsJson);
            
            // 2. 获取特定问题
            System.out.println("\n2. 获取问题 q001:");
            String questionJson = getQuestionById("q001");
            printJson(questionJson);
            
            // 3. 获取问题的答案
            System.out.println("\n3. 获取问题 q001 的答案:");
            String answersJson = getAnswersByQuestionId("q001");
            printJson(answersJson);
            
            // 4. 获取所有用户
            System.out.println("\n4. 获取所有用户:");
            String usersJson = getUsers();
            printJson(usersJson);
            
            // 5. 获取所有标签
            System.out.println("\n5. 获取所有标签:");
            String tagsJson = getTags();
            printJson(tagsJson);
            
            // 6. 创建新问题
            System.out.println("\n6. 创建新问题:");
            String newQuestion = "{\"title\": \"Spring Boot 如何配置数据库？\", \"content\": \"我想了解 Spring Boot 中配置数据库连接的方法\"}";
            String createdQuestionJson = createQuestion(newQuestion);
            printJson(createdQuestionJson);
            
            // 7. 创建新答案
            System.out.println("\n7. 为问题 q001 创建答案:");
            String newAnswer = "{\"questionId\": \"q001\", \"content\": \"除了上述方法，还可以使用 CompletableFuture 进行异步编程。\"}";
            String createdAnswerJson = createAnswer(newAnswer);
            printJson(createdAnswerJson);
            
            System.out.println("\n=== 演示完成 ===");
            
        } catch (Exception e) {
            System.err.println("API 调用失败：" + e.getMessage());
            System.err.println("请确保服务器正在运行：http://localhost:8080");
        } finally {
            client.close();
        }
    }
    
    // ==================== API 调用方法 ====================
    
    public String getQuestions() {
        WebTarget target = client.target(BASE_URL).path("/questions");
        Response response = target.request(MediaType.APPLICATION_JSON).get();
        return response.readEntity(String.class);
    }
    
    public String getQuestionById(String id) {
        WebTarget target = client.target(BASE_URL).path("/questions").path(id);
        Response response = target.request(MediaType.APPLICATION_JSON).get();
        return response.readEntity(String.class);
    }
    
    public String getAnswersByQuestionId(String questionId) {
        WebTarget target = client.target(BASE_URL)
                .path("/questions").path(questionId).path("/answers");
        Response response = target.request(MediaType.APPLICATION_JSON).get();
        return response.readEntity(String.class);
    }
    
    public String getUsers() {
        WebTarget target = client.target(BASE_URL).path("/users");
        Response response = target.request(MediaType.APPLICATION_JSON).get();
        return response.readEntity(String.class);
    }
    
    public String getTags() {
        WebTarget target = client.target(BASE_URL).path("/tags");
        Response response = target.request(MediaType.APPLICATION_JSON).get();
        return response.readEntity(String.class);
    }
    
    public String createQuestion(String json) {
        WebTarget target = client.target(BASE_URL).path("/questions");
        Response response = target.request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(json, MediaType.APPLICATION_JSON));
        return response.readEntity(String.class);
    }
    
    public String createAnswer(String json) {
        WebTarget target = client.target(BASE_URL).path("/answers");
        Response response = target.request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(json, MediaType.APPLICATION_JSON));
        return response.readEntity(String.class);
    }
    
    // ==================== 辅助方法 ====================
    
    private void printJson(String json) {
        try {
            Object obj = objectMapper.readValue(json, Object.class);
            String prettyJson = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(obj);
            System.out.println(prettyJson);
        } catch (Exception e) {
            System.out.println(json);
        }
    }
    
    public static void main(String[] args) {
        KnowquestClient client = new KnowquestClient();
        client.runDemo();
    }
}
