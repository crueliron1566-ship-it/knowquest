package com.knowquest.controller;

import com.knowquest.database.DatabaseManager;
import com.knowquest.model.Question;
import com.knowquest.model.Tag;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 标签资源 REST API
 */
@Path("/api/tags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TagResource {
    
    private final DatabaseManager db = DatabaseManager.getInstance();
    
    @GET
    public Response getAllTags() {
        List<Tag> tags = db.getAllTags();
        return Response.ok(createSuccessResponse(tags)).build();
    }
    
    @GET
    @Path("/{id}")
    public Response getTagById(@PathParam("id") String id) {
        Tag tag = db.getTagById(id);
        if (tag == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(createErrorResponse("标签不存在")).build();
        }
        return Response.ok(createSuccessResponse(tag)).build();
    }
    
    @POST
    public Response createTag(Tag tag) {
        if (tag.getName() == null || tag.getName().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(createErrorResponse("标签名称不能为空")).build();
        }
        Tag created = db.createTag(tag);
        return Response.status(Response.Status.CREATED)
                .entity(createSuccessResponse(created, "标签创建成功")).build();
    }
    
    @GET
    @Path("/{name}/questions")
    public Response getQuestionsByTag(@PathParam("name") String name) {
        List<Question> questions = db.getQuestionsByTag(name);
        return Response.ok(createSuccessResponse(questions)).build();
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
