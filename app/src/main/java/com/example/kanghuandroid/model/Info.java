package com.example.kanghuandroid.model;

import java.util.ArrayList;
import java.util.List;

public class Info {
    private Long id;
    private String title;
    private String content;
    private String coverUrl;
    private Long dateTime;
    private List<Comment> comments = new ArrayList<>();

    public Info(Long id, String title, String content, String coverUrl, Long dateTime, List<Comment> comments) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.coverUrl = coverUrl;
        this.dateTime = dateTime;
        this.comments = comments;
    }

    public Info() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public Long getDateTime() {
        return dateTime;
    }

    public void setDateTime(Long dateTime) {
        this.dateTime = dateTime;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public void addComment(Comment comment) {
        this.comments.add(comment);
    }
}
