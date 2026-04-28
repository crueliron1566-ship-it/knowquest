package com.knowquest.controller;

import com.knowquest.database.DatabaseManager;
import com.knowquest.model.Answer;
import com.knowquest.model.Question;
import com.knowquest.model.ApiResponse;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 问题资源 REST API
 */
@Path("/api/questions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class QuestionResource {
    
    private final DatabaseManager db = DatabaseManager.getInstance();
    
    /**
     * 获取所有问题
     */
    @GET
    public Response getAllQuestions(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        List<Question> questions = db.getAllQuestions(page, size);
        return Response.ok(createSuccessResponse(questions)).build();
    }
    
    /**
     * 根据 ID 获取问题
     */
    @GET
    @Path("/{id}")
    public Response getQuestionById(@PathParam("id") String id) {
        Question question = db.getQuestionById(id);
        if (question == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("问题不存在")).build();
        }
        return Response.ok(createSuccessResponse(question)).build();
    }
    
    /**
     * 创建新问题
     */
    @POST
    public Response createQuestion(Question question) {
        if (question.getTitle() == null || question.getTitle().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(createErrorResponse("问题标题不能为空")).build();
        }
        Question created = db.createQuestion(question);
        return Response.status(Response.Status.CREATED)
                .entity(createSuccessResponse(created, "问题创建成功")).build();
    }
    
    /**
     * 更新问题
     */
    @PUT
    @Path("/{id}")
    public Response updateQuestion(@PathParam("id") String id, Question question) {
        Question updated = db.updateQuestion(id, question);
        if (updated == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("问题不存在")).build();
        }
        return Response.ok(createSuccessResponse(updated, "问题更新成功")).build();
    }
    
    /**
     * 删除问题
     */
    @DELETE
    @Path("/{id}")
    public Response deleteQuestion(@PathParam("id") String id) {
        Question question = db.getQuestionById(id);
        if (question == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("问题不存在")).build();
        }
        db.deleteQuestion(id);
        return Response.noContent().build();
    }
    
    /**
     * 获取问题的所有答案
     */
    @GET
    @Path("/{id}/answers")
    public Response getAnswersByQuestionId(@PathParam("id") String questionId) {
        Question question = db.getQuestionById(questionId);
        if (question == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("问题不存在")).build();
        }
        List<Answer> answers = db.getAnswersByQuestionId(questionId);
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
