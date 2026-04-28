package com.knowquest.controller;

import com.knowquest.database.DatabaseManager;
import com.knowquest.model.Answer;
import com.knowquest.model.Question;
import com.knowquest.model.User;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户资源 REST API
 */
@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {
    
    private final DatabaseManager db = DatabaseManager.getInstance();
    
    @GET
    public Response getAllUsers(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        List<User> users = db.getAllUsers(page, size);
        return Response.ok(createSuccessResponse(users)).build();
    }
    
    @GET
    @Path("/{id}")
    public Response getUserById(@PathParam("id") String id) {
        User user = db.getUserById(id);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("用户不存在")).build();
        }
        return Response.ok(createSuccessResponse(user)).build();
    }
    
    @POST
    public Response createUser(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(createErrorResponse("用户名不能为空")).build();
        }
        User created = db.createUser(user);
        return Response.status(Response.Status.CREATED)
                .entity(createSuccessResponse(created, "用户创建成功")).build();
    }
    
    @PUT
    @Path("/{id}")
    public Response updateUser(@PathParam("id") String id, User user) {
        User updated = db.updateUser(id, user);
        if (updated == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("用户不存在")).build();
        }
        return Response.ok(createSuccessResponse(updated, "用户更新成功")).build();
    }
    
    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") String id) {
        User user = db.getUserById(id);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("用户不存在")).build();
        }
        db.deleteUser(id);
        return Response.noContent().build();
    }
    
    @GET
    @Path("/{id}/questions")
    public Response getUserQuestions(@PathParam("id") String userId) {
        User user = db.getUserById(userId);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("用户不存在")).build();
        }
        List<Question> questions = db.getAllQuestions(1, 100);
        questions.removeIf(q -> q.getAuthor() == null || !q.getAuthor().getId().equals(userId));
        return Response.ok(createSuccessResponse(questions)).build();
    }
    
    @GET
    @Path("/{id}/answers")
    public Response getUserAnswers(@PathParam("id") String userId) {
        User user = db.getUserById(userId);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("用户不存在")).build();
        }
        List<Answer> answers = db.getAllAnswers(1, 100);
        answers.removeIf(a -> a.getAuthor() == null || !a.getAuthor().getId().equals(userId));
        return Response.ok(createSuccessResponse(answers)).build();
    }
    
    private <T> Map<String, Object> createSuccessResponse(T data) {
        return createSuccessResponse(data, "操作成功");
    }
    
    private <T> Map<String, Object> createSuccessResponse(T data, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }
    
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }
}
