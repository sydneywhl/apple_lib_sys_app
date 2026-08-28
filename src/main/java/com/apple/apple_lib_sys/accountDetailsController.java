package com.apple.apple_lib_sys;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

import java.util.Optional;

public class accountDetailsController {


    @FXML
    private Label libraryIdLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label phoneNumberLabel;
    @FXML
    private Label passwordPasswordLabel;
    @FXML
    private Button editDetailsForm;

    public void initialize() {
        displayInfo();
    }

    public void displayInfo(){
        String libraryId = UserSession.getUserId();
        String role = UserSession.getRole();
        loadUserInfo(libraryId, role);
    }

    public void loadUserInfo(String libraryId, String role) {
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        try{
            Statement stmt = connectDB.createStatement();
            ResultSet rs;

            if (role.equalsIgnoreCase("MEMBER")){
                rs = stmt.executeQuery("SELECT * FROM members WHERE member_id = '" + libraryId + "'");
                if (rs.next()) {
                    libraryIdLabel.setText(rs.getString("member_id"));
                    nameLabel.setText(rs.getString("member_name"));
                    phoneNumberLabel.setText(rs.getString("member_phone_number"));
                    passwordPasswordLabel.setText(rs.getString("password"));
                }
            }
            else if (role.equalsIgnoreCase("ADMIN") ||  role.equalsIgnoreCase("STAFF")){
                rs = stmt.executeQuery("SELECT librarian_id, librarian_name, librarian_phone_number, password FROM librarian WHERE librarian_id = '" + libraryId + "'");
                if (rs.next()) {
                    libraryIdLabel.setText(rs.getString("librarian_id"));
                    nameLabel.setText(rs.getString("librarian_name"));
                    phoneNumberLabel.setText(rs.getString("librarian_phone_number"));
                    passwordPasswordLabel.setText(rs.getString("password"));
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    public void editDetailsFormOnAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("editDetails.fxml"));
            Stage registerStage = new Stage();
            registerStage.initStyle(StageStyle.UNDECORATED);
            //primaryStage.setTitle("Hello!");
            registerStage.setScene(new Scene(root, 520, 400));
            registerStage.show();

            Stage stage = (Stage) editDetailsForm.getScene().getWindow();
        }
        catch (Exception ex) {
            ex.printStackTrace();
            ex.getCause();
        }
    }

    public void editDetailsForm(){
        editDetailsFormOnAction(null);
    }

}
