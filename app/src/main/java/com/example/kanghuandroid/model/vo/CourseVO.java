package com.example.kanghuandroid.model.vo;

import com.example.kanghuandroid.model.Chapter;
import com.example.kanghuandroid.model.Comment;

import java.io.Serializable;
import java.util.List;

public class CourseVO implements Serializable {
    private Long id;
    private Long score;
    private String name;
    private String description;
    private String coverUrl;
    private String teacher;
    private Integer sales;
    private List<Comment> comments;
    private List<Chapter> chapters;

    public CourseVO() {
    }

    public CourseVO(Long id, Long score, String name, String description, String coverUrl, String teacher, Integer sales, List<Comment> comments, List<Chapter> chapters) {
        this.id = id;
        this.score = score;
        this.name = name;
        this.description = description;
        this.coverUrl = coverUrl;
        this.teacher = teacher;
        this.sales = sales;
        this.comments = comments;
        this.chapters = chapters;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getScore() {
        return score;
    }

    public void setScore(Long score) {
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public Integer getSales() {
        return sales;
    }

    public void setSales(Integer sales) {
        this.sales = sales;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public List<Chapter> getChapters() {
        return chapters;
    }

    public void setChapters(List<Chapter> chapters) {
        this.chapters = chapters;
    }
}
