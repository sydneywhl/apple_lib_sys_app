package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class editDetailsController {
    @FXML
    private TextField nameTextField;
    @FXML
    private TextField phoneNumberTextField;
    @FXML
    private PasswordField passwordPasswordField;
    @FXML
    private Button saveEditButton;
    @FXML
    private Label editDetailsMessageLabel;

    String id = UserSession.getUserId();
    String role = UserSession.getRole();

    public void initialize() {
        loadCurrentUser();
    }

    public void loadCurrentUser() {


        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        String query;

        if (role.equalsIgnoreCase("MEMBER")) {
            query = "SELECT * FROM members WHERE member_id = ?";
        } else {
            query = "SELECT * FROM librarian WHERE librarian_id = ?";
        }

        try {
            PreparedStatement stmt = connectDB.prepareStatement(query);
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                nameTextField.setText(
                        role.equalsIgnoreCase("MEMBER") ?
                                rs.getString("member_name") :
                                rs.getString("librarian_name")
                );

                phoneNumberTextField.setText(
                        role.equalsIgnoreCase("MEMBER") ?
                                rs.getString("member_phone_number") :
                                rs.getString("librarian_phone_number")
                );

                passwordPasswordField.setText(rs.getString("password"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveEditButtonOnAction(ActionEvent event){
        if (nameTextField.getText().isBlank() == false && phoneNumberTextField.getText().isBlank() == false && passwordPasswordField.getText().isBlank() == false) {
            if (passwordPasswordField.getText().length()<8 || passwordPasswordField.getText().length() >20) {
                editDetailsMessageLabel.setText("Password must be 8-20 characters");
                return;
            }
            if(phoneNumberTextField.getText().length()<10 && phoneNumberTextField.getText().length()<11) {
                editDetailsMessageLabel.setText("Phone number must be 10-11 characters");
                return;
            }

            editDetails();
            //registerMessageLabel.setText("Registration Successful");

        }
        else {
            editDetailsMessageLabel.setText("Please fill in all details");
        }
    }
    public void editDetails(){
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        try {
            if (role.equalsIgnoreCase("MEMBER")) {
                String query = "UPDATE members SET member_name=?, member_phone_number=?, password=? WHERE member_id=?";
                PreparedStatement stmt = connectDB.prepareStatement(query);
                stmt.setString(1, nameTextField.getText());
                stmt.setString(2, phoneNumberTextField.getText());
                stmt.setString(3, passwordPasswordField.getText());
                stmt.setString(4, id);
                stmt.executeUpdate();

                editDetailsMessageLabel.setText("Edit Successful!");

                PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                delay.setOnFinished(e -> closeWindow());
                delay.play();
            }
            else if (role.equalsIgnoreCase("STAFF") || (role.equalsIgnoreCase("ADMIN"))) {
                String query = "UPDATE librarian SET librarian_name=?, librarian_phone_number=?, password=? WHERE librarian_id=?";
                PreparedStatement stmt = connectDB.prepareStatement(query);
                stmt.setString(1, nameTextField.getText());
                stmt.setString(2, phoneNumberTextField.getText());
                stmt.setString(3, passwordPasswordField.getText());
                stmt.setString(4, id);
                stmt.executeUpdate();

                editDetailsMessageLabel.setText("Edit Successful!");

                PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                delay.setOnFinished(e -> closeWindow());
                delay.play();
            }


        }
        catch (Exception e) {
            e.printStackTrace();
        }

        // close window
        ((Stage) saveEditButton.getScene().getWindow()).close();
    }

    private void closeWindow() {
        Stage stage = (Stage) saveEditButton.getScene().getWindow();
        stage.close();
    }


}
