package com.knowquest.controller;

import com.knowquest.database.DatabaseManager;
import com.knowquest.model.Answer;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 答案资源 REST API
 */
@Path("/api/answers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AnswerResource {
    
    private final DatabaseManager db = DatabaseManager.getInstance();
    
    @GET
    public Response getAllAnswers(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        List<Answer> answers = db.getAllAnswers(page, size);
        return Response.ok(createSuccessResponse(answers)).build();
    }
    
    @GET
    @Path("/{id}")
    public Response getAnswerById(@PathParam("id") String id) {
        Answer answer = db.getAnswerById(id);
        if (answer == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("答案不存在")).build();
        }
        return Response.ok(createSuccessResponse(answer)).build();
    }
    
    @POST
    public Response createAnswer(Answer answer) {
        if (answer.getQuestionId() == null || answer.getQuestionId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(createErrorResponse("问题 ID 不能为空")).build();
        }
        if (answer.getContent() == null || answer.getContent().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(createErrorResponse("答案内容不能为空")).build();
        }
        Answer created = db.createAnswer(answer);
        return Response.status(Response.Status.CREATED)
                .entity(createSuccessResponse(created, "答案创建成功")).build();
    }
    
    @PUT
    @Path("/{id}")
    public Response updateAnswer(@PathParam("id") String id, Answer answer) {
        Answer updated = db.updateAnswer(id, answer);
        if (updated == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("答案不存在")).build();
        }
        return Response.ok(createSuccessResponse(updated, "答案更新成功")).build();
    }
    
    @DELETE
    @Path("/{id}")
    public Response deleteAnswer(@PathParam("id") String id) {
        Answer answer = db.getAnswerById(id);
        if (answer == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("答案不存在")).build();
        }
        db.deleteAnswer(id);
        return Response.noContent().build();
    }
    
    @POST
    @Path("/{id}/accept")
    public Response acceptAnswer(@PathParam("id") String id) {
        Answer answer = db.getAnswerById(id);
        if (answer == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("答案不存在")).build();
        }
        db.acceptAnswer(id);
        return Response.ok(createSuccessResponse(null, "答案已采纳")).build();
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
