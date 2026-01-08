// D:/KangHuAndroid2/app/src/main/java/com/example/kanghuandroid/model/Course.java
package com.example.kanghuandroid.model;

public class Course {
    private int id;
    private String name;    private String teacher;
    private String description;
    private int duration;
    private int price;
    private int studentCount;

    // Constructor to match the usage in CourseCategoryActivity
    public Course(int id, String name, String teacher, String description, int duration, int price, int studentCount) {
        this.id = id;
        this.name = name;
        this.teacher = teacher;
        this.description = description;
        this.duration = duration;
        this.price = price;
        this.studentCount = studentCount;
    }

    // Getter methods for accessing the private fields
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTeacher() {
        return teacher;
    }

    public String getDescription() {
        return description;
    }

    public int getDuration() {
        return duration;
    }

    public int getPrice() {
        return price;
    }

    public int getStudentCount() {
        return studentCount;
    }

    // (Optional) You can also add setter methods if you need to change these values later
    public void setName(String name) {
        this.name = name;
    }
    // ... other setters
}
