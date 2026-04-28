package com.knowquest.database;

import com.knowquest.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 数据库管理器 - 使用内存存储模拟数据库操作
 */
public class DatabaseManager {
    
    private static DatabaseManager instance;
    
    // 内存数据存储
    private final ConcurrentMap<String, User> users = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Question> questions = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Answer> answers = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Tag> tags = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Vote> votes = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Comment> comments = new ConcurrentHashMap<>();
    
    private DatabaseManager() {
        initializeDatabase();
    }
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        // 初始化一些示例数据
        initSampleData();
    }
    
    private void initSampleData() {
        // 创建示例用户
        User user1 = new User("u001", "java_learner", "learner@example.com");
        user1.setReputation(150);
        users.put("u001", user1);
        
        User user2 = new User("u002", "java_expert", "expert@example.com");
        user2.setReputation(2500);
        users.put("u002", user2);
        
        // 创建示例标签
        Tag tag1 = new Tag("t001", "java", "Java 编程语言相关");
        tag1.setQuestionCount(10);
        tags.put("t001", tag1);
        
        Tag tag2 = new Tag("t002", "multithreading", "多线程编程");
        tag2.setQuestionCount(5);
        tags.put("t002", tag2);
        
        Tag tag3 = new Tag("t003", "rest-api", "RESTful API 设计");
        tag3.setQuestionCount(8);
        tags.put("t003", tag3);
        
        // 创建示例问题
        Question q1 = new Question("q001", "如何在 Java 中实现多线程？", 
                "我想了解 Java 中实现多线程的几种方式及其区别，请详细解答。", user1);
        q1.setTags(List.of(tag1, tag2));
        questions.put("q001", q1);
        
        Question q2 = new Question("q002", "RESTful API 最佳实践是什么？",
                "在设计 RESTful API 时，有哪些最佳实践需要遵循？", user1);
        q2.setTags(List.of(tag3));
        questions.put("q002", q2);
        
        // 创建示例答案
        Answer a1 = new Answer("a001", "q001", 
                "在 Java 中实现多线程主要有以下几种方式：\n" +
                "1. 继承 Thread 类\n" +
                "2. 实现 Runnable 接口\n" +
                "3. 使用 Executor 框架\n" +
                "4. 实现 Callable 接口\n\n" +
                "推荐使用 Executor 框架，因为它提供了更好的线程管理和资源控制。", user2);
        a1.setVotes(15);
        a1.setAccepted(true);
        answers.put("a001", a1);
        
        Answer a2 = new Answer("a002", "q002",
                "RESTful API 设计的最佳实践包括：\n" +
                "1. 使用正确的 HTTP 方法（GET, POST, PUT, DELETE）\n" +
                "2. 使用名词复数形式表示资源\n" +
                "3. 使用适当的 HTTP 状态码\n" +
                "4. 提供版本控制\n" +
                "5. 使用 HATEOAS 原则", user2);
        a2.setVotes(8);
        answers.put("a002", a2);
    }
    
    // ==================== User 操作 ====================
    
    public List<User> getAllUsers(int page, int size) {
        return new ArrayList<>(users.values());
    }
    
    public User getUserById(String id) {
        return users.get(id);
    }
    
    public User createUser(User user) {
        if (user.getId() == null || user.getId().isEmpty()) {
            user.setId("u" + UUID.randomUUID().toString().substring(0, 8));
        }
        users.put(user.getId(), user);
        return user;
    }
    
    public User updateUser(String id, User user) {
        if (!users.containsKey(id)) {
            return null;
        }
        user.setId(id);
        users.put(id, user);
        return user;
    }
    
    public void deleteUser(String id) {
        users.remove(id);
    }
    
    // ==================== Question 操作 ====================
    
    public List<Question> getAllQuestions(int page, int size) {
        return new ArrayList<>(questions.values());
    }
    
    public Question getQuestionById(String id) {
        Question question = questions.get(id);
        if (question != null) {
            question.setViewCount(question.getViewCount() + 1);
        }
        return question;
    }
    
    public Question createQuestion(Question question) {
        if (question.getId() == null || question.getId().isEmpty()) {
            question.setId("q" + UUID.randomUUID().toString().substring(0, 8));
        }
        questions.put(question.getId(), question);
        
        // 更新标签的问题计数
        if (question.getTags() != null) {
            for (Tag tag : question.getTags()) {
                Tag existingTag = tags.get(tag.getId());
                if (existingTag != null) {
                    existingTag.setQuestionCount(existingTag.getQuestionCount() + 1);
                }
            }
        }
        
        return question;
    }
    
    public Question updateQuestion(String id, Question question) {
        if (!questions.containsKey(id)) {
            return null;
        }
        question.setId(id);
        questions.put(id, question);
        return question;
    }
    
    public void deleteQuestion(String id) {
        questions.remove(id);
    }
    
    public List<Answer> getAnswersByQuestionId(String questionId) {
        List<Answer> result = new ArrayList<>();
        for (Answer answer : answers.values()) {
            if (answer.getQuestionId().equals(questionId)) {
                result.add(answer);
            }
        }
        return result;
    }
    
    // ==================== Answer 操作 ====================
    
    public List<Answer> getAllAnswers(int page, int size) {
        return new ArrayList<>(answers.values());
    }
    
    public Answer getAnswerById(String id) {
        return answers.get(id);
    }
    
    public Answer createAnswer(Answer answer) {
        if (answer.getId() == null || answer.getId().isEmpty()) {
            answer.setId("a" + UUID.randomUUID().toString().substring(0, 8));
        }
        answers.put(answer.getId(), answer);
        
        // 更新问题的答案计数
        Question question = questions.get(answer.getQuestionId());
        if (question != null) {
            question.setAnswerCount(question.getAnswerCount() + 1);
        }
        
        return answer;
    }
    
    public Answer updateAnswer(String id, Answer answer) {
        if (!answers.containsKey(id)) {
            return null;
        }
        answer.setId(id);
        answers.put(id, answer);
        return answer;
    }
    
    public void deleteAnswer(String id) {
        Answer answer = answers.remove(id);
        if (answer != null) {
            // 更新问题的答案计数
            Question question = questions.get(answer.getQuestionId());
            if (question != null) {
                question.setAnswerCount(Math.max(0, question.getAnswerCount() - 1));
            }
        }
    }
    
    public void acceptAnswer(String id) {
        Answer answer = answers.get(id);
        if (answer != null) {
            answer.setAccepted(true);
        }
    }
    
    // ==================== Tag 操作 ====================
    
    public List<Tag> getAllTags() {
        return new ArrayList<>(tags.values());
    }
    
    public Tag getTagById(String id) {
        return tags.get(id);
    }
    
    public Tag getTagByName(String name) {
        for (Tag tag : tags.values()) {
            if (tag.getName().equalsIgnoreCase(name)) {
                return tag;
            }
        }
        return null;
    }
    
    public Tag createTag(Tag tag) {
        if (tag.getId() == null || tag.getId().isEmpty()) {
            tag.setId("t" + UUID.randomUUID().toString().substring(0, 8));
        }
        tags.put(tag.getId(), tag);
        return tag;
    }
    
    public List<Question> getQuestionsByTag(String tagName) {
        List<Question> result = new ArrayList<>();
        for (Question question : questions.values()) {
            if (question.getTags() != null) {
                for (Tag tag : question.getTags()) {
                    if (tag.getName().equalsIgnoreCase(tagName)) {
                        result.add(question);
                        break;
                    }
                }
            }
        }
        return result;
    }
    
    // ==================== Vote 操作 ====================
    
    public Vote createVote(Vote vote) {
        if (vote.getId() == null || vote.getId().isEmpty()) {
            vote.setId("v" + UUID.randomUUID().toString().substring(0, 8));
        }
        votes.put(vote.getId(), vote);
        
        // 更新目标的投票数
        if ("answer".equalsIgnoreCase(vote.getTargetType())) {
            Answer answer = answers.get(vote.getTargetId());
            if (answer != null) {
                answer.setVotes(answer.getVotes() + vote.getValue());
            }
        }
        
        return vote;
    }
    
    // ==================== Comment 操作 ====================
    
    public Comment createComment(Comment comment) {
        if (comment.getId() == null || comment.getId().isEmpty()) {
            comment.setId("c" + UUID.randomUUID().toString().substring(0, 8));
        }
        comments.put(comment.getId(), comment);
        return comment;
    }
    
    public List<Comment> getCommentsByTarget(String targetType, String targetId) {
        List<Comment> result = new ArrayList<>();
        for (Comment comment : comments.values()) {
            if (comment.getTargetType().equalsIgnoreCase(targetType) && 
                comment.getTargetId().equals(targetId)) {
                result.add(comment);
            }
        }
        return result;
    }
}
