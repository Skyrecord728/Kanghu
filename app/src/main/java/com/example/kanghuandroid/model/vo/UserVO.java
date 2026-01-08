package com.example.kanghuandroid.model.vo;

public class UserVO {
    private Long id;
    private Long score;
    private String username;

    public UserVO() {
    }

    public UserVO(Long id, Long score, String username) {
        this.id = id;
        this.score = score;
        this.username = username;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
