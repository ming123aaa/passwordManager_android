package com.example.passwordmanager.db;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "user")
public class UserBean {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;

    private String username;

    private String password;

    private String content;

    public UserBean() {

    }

    @Ignore
    public UserBean(int id) {
        this.id = id;
    }

    @Ignore
    public UserBean(int id, String name, String username, String password, String content) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
        this.content = content;
    }

    @Ignore
    public UserBean(String name, String username, String password, String content) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "UserBean{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}
