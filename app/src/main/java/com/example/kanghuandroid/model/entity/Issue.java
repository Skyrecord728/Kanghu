package com.example.kanghuandroid.model.entity;

import com.example.kanghuandroid.model.Comment;

import java.util.ArrayList;
import java.util.List;

public class Issue {
    private Long id;
    private Long userId;
    private String issue;


    private List<Comment> comments;

    public Issue(Long id, Long userId, String issue, List<Comment> comments) {
        this.id = id;
        this.userId = userId;
        this.issue = issue;
        this.comments = comments;
    }

    public Issue() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getIssue() {
        return issue;
    }

    public void setIssue(String issue) {

        this.issue = issue;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }
}
