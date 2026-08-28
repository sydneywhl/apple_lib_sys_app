package com.apple.apple_lib_sys;

import javafx.beans.property.SimpleStringProperty;

public class Librarian {
    private final SimpleStringProperty librarian_id;
    private final SimpleStringProperty librarian_type;
    private final SimpleStringProperty librarian_name;
    private final SimpleStringProperty librarian_phone_number;
    private final SimpleStringProperty password;

    public Librarian(String librarian_id, String librarian_type, String librarian_name, String librarian_phone_number, String password) {
        this.librarian_id = new SimpleStringProperty(librarian_id);
        this.librarian_type = new SimpleStringProperty(librarian_type);
        this.librarian_name = new SimpleStringProperty(librarian_name);
        this.librarian_phone_number = new SimpleStringProperty(librarian_phone_number);
        this.password = new SimpleStringProperty(password);
    }


    //normal getters
    public String getLibrarian_id() {
        return librarian_id.get();
    }
    public String getLibrarian_type() {
        return librarian_type.get();
    }
    public String getLibrarian_name(){
        return librarian_name.get();
    }
    public String getLibrarian_phone_number(){
        return librarian_phone_number.get();
    }
    public String getPassword(){
        return password.get();
    }

    //property getters (for binding,listening to changes)
    public SimpleStringProperty librarian_idProperty() {
        return librarian_id;
    }

    public SimpleStringProperty librarian_typeProperty() {
        return librarian_type;
    }

    public SimpleStringProperty librarian_nameProperty() {
        return librarian_name;
    }

    public SimpleStringProperty librarian_phone_numberProperty() {
        return librarian_phone_number;
    }

    public SimpleStringProperty passwordProperty() {
        return password;
    }

    //setters
    public void setLibrarian_id(String id) {
        this.librarian_id.set(id);
    }

    public void setLibrarian_name(String name) {
        this.librarian_name.set(name);
    }

    public void setLibrarian_phone_number(String phone) {
        this.librarian_phone_number.set(phone);
    }

    public void setPassword(String password) {
        this.password.set(password);
    }
}
