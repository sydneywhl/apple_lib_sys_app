package com.apple.apple_lib_sys;

import javafx.beans.property.SimpleStringProperty;

public class Member {
    private final SimpleStringProperty member_id;
    private final SimpleStringProperty member_name;
    private final SimpleStringProperty member_phone_number;
    private final SimpleStringProperty password;

    public Member(String member_id, String member_name, String member_phone_number, String password) {
        this.member_id = new SimpleStringProperty(member_id);
        this.member_name = new SimpleStringProperty(member_name);
        this.member_phone_number = new SimpleStringProperty(member_phone_number);
        this.password = new SimpleStringProperty(password);
    }


    //normal getters
    public String getMember_id() {
        return member_id.get();
    }
    public String getMember_name(){
        return member_name.get();
    }
    public String getMember_phone_number(){
        return member_phone_number.get();
    }
    public String getPassword(){
        return password.get();
    }

    //property getters (for binding,listening to changes)
    public SimpleStringProperty member_idProperty() {
        return member_id;
    }

    public SimpleStringProperty member_nameProperty() {
        return member_name;
    }

    public SimpleStringProperty member_phone_numberProperty() {
        return member_phone_number;
    }

    public SimpleStringProperty passwordProperty() {
        return password;
    }

    //setters
    public void setMember_id(String id) {
        this.member_id.set(id);
    }

    public void setMember_name(String name) {
        this.member_name.set(name);
    }

    public void setMember_phone_number(String phone) {
        this.member_phone_number.set(phone);
    }

    public void setPassword(String password) {
        this.password.set(password);
    }
}
