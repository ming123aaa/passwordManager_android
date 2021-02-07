package com.example.passwordmanager.db;

public class UserBean2 {


    private String name;

    private String username;

    private byte[] password;

    private String content;


    public UserBean2(){

    }

    public UserBean2( String name, String username, byte[] password, String content) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.content = content;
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

    public byte[] getPassword() {
        return password;
    }

    public void setPassword(byte[] password) {
        this.password = password;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
