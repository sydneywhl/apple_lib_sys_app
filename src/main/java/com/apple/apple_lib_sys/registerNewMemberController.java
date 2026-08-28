package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;


public class registerNewMemberController {

    @FXML
    private Button registerNewMemberButton;
    @FXML
    private TextField nameTextField;
    @FXML
    private TextField phoneNumTextField;
    @FXML
    private PasswordField passwordPasswordField;
    @FXML
    private Label registerMemberMessageLabel;

    public void registerNewMemberButtonOnAction(ActionEvent actionEvent){
        if (nameTextField.getText().isBlank() == false && phoneNumTextField.getText().isBlank() == false && passwordPasswordField.getText().isBlank() == false) {
            if (passwordPasswordField.getText().length()<8 || passwordPasswordField.getText().length() >20) {
                registerMemberMessageLabel.setText("Password must be 8-20 characters");
                return;
            }
            if(phoneNumTextField.getText().length()<10 && phoneNumTextField.getText().length()<11) {
                registerMemberMessageLabel.setText("Phone number must be 10-11 characters");
                return;
            }

            registerUser();
            //registerMessageLabel.setText("Registration Successful");

        }
        else {
            registerMemberMessageLabel.setText("Please fill in all details");
        }
    }



    public void registerUser(){
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        //auto generate ID
        String member_id = generateMemberID(connectDB);

        //get form data
        String name = nameTextField.getText();
        String phone = phoneNumTextField.getText();
        String password = passwordPasswordField.getText();

        //create a sql insert
        String registerMember = "INSERT INTO members (member_id, member_name, member_phone_number, password) VALUES ('"
                + member_id + "', '" + name + "', '" + phone + "', '" + password + "')";

        //put in db
        try{
            Statement statement = connectDB.createStatement();
            statement.executeUpdate(registerMember);
            registerMemberMessageLabel.setText("Registration Successful!");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(event -> closeWindow());
            delay.play();
        }
        catch(Exception e){
            e.printStackTrace();
            registerMemberMessageLabel.setText("Registration Failed");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(event -> closeWindow());
            delay.play();
        }
    }
    public void closeWindow(){

        Stage stage = (Stage) registerNewMemberButton.getScene().getWindow();
        stage.close();
    }
    public String generateMemberID(Connection conn) {
        String newId = "M001";
        String query = "SELECT member_id FROM members WHERE member_id LIKE 'M%' ORDER BY member_id DESC LIMIT 1";

        try {
            Statement statement = conn.createStatement();
            ResultSet rs = statement.executeQuery(query);

            if (rs.next()) {
                String lastId = rs.getString("member_id");  // eg: M014
                int number = Integer.parseInt(lastId.substring(1));  // -> 14
                newId = "M" + String.format("%03d", number + 1);  // -> M015
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return newId;
    }
}
