package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;


public class registerLibrarianController {

    @FXML
    private Button registerLibrarianButton;
    @FXML
    private TextField nameTextField;
    @FXML
    private TextField phoneNumberTextField;
    @FXML
    private PasswordField passwordPasswordField;
    @FXML
    private Label registerLibrarianMessageLabel;
    @FXML
    private RadioButton staffRadioButton;
    @FXML
    private RadioButton adminRadioButton;

    @FXML
    public void initialize() {
        adminRadioButton.setOnAction(e -> {
            if (adminRadioButton.isSelected()) staffRadioButton.setSelected(false);
        });

        staffRadioButton.setOnAction(e -> {
            if (staffRadioButton.isSelected()) adminRadioButton.setSelected(false);
        });
    }

    public void registerLibrarianButtonOnAction(ActionEvent actionEvent){
        if (nameTextField.getText().isBlank() == false && phoneNumberTextField.getText().isBlank() == false && passwordPasswordField.getText().isBlank() == false) {
            if (passwordPasswordField.getText().length()<8 || passwordPasswordField.getText().length() >20) {
                registerLibrarianMessageLabel.setText("Password must be 8-20 characters");
                return;
            }
            if(phoneNumberTextField.getText().length()<10 && phoneNumberTextField.getText().length()<11) {
                registerLibrarianMessageLabel.setText("Phone number must be 10-11 characters");
                return;
            }

            registerLibrarian();
            //registerMessageLabel.setText("Registration Successful");

        }
        else {
            registerLibrarianMessageLabel.setText("Please fill in all details");
        }
    }



    public void registerLibrarian(){
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        //auto generate ID
        String librarian_id = generateLibrarianID(connectDB);

        //get form data
        String name = nameTextField.getText();
        String phone = phoneNumberTextField.getText();
        String password = passwordPasswordField.getText();

        String librarianType;
        if (adminRadioButton.isSelected()) {
            librarianType = "ADMIN";
        }
        else if(staffRadioButton.isSelected()) {
            librarianType = "STAFF";
        }
        else{
            registerLibrarianMessageLabel.setText("You need to choose a type of librarian");
            return;
        }


        try{
            //create a sql insert
            String registerLibrarian = "INSERT INTO librarian (librarian_id, librarian_type, librarian_name, librarian_phone_number, password) VALUES (" +
                    "'" + librarian_id + "', '" + librarianType +"', '" + name + "', '" + phone + "', '" + password + "')";

            //put in db

            Statement statement = connectDB.createStatement();
            statement.executeUpdate(registerLibrarian);
            registerLibrarianMessageLabel.setText("Registration Successful!");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(event -> closeWindow());
            delay.play();
        }
        catch(Exception e){
            e.printStackTrace();
            registerLibrarianMessageLabel.setText("Registration Failed");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(event -> closeWindow());
            delay.play();
        }
    }
    public void closeWindow(){

        Stage stage = (Stage) registerLibrarianButton.getScene().getWindow();
        stage.close();
    }
    public String generateLibrarianID(Connection conn) {
        String newId = "S001";
        String query = "SELECT librarian_id FROM librarian WHERE librarian_id LIKE 'S%' ORDER BY librarian_id DESC LIMIT 1";

        try {
            Statement statement = conn.createStatement();
            ResultSet rs = statement.executeQuery(query);

            if (rs.next()) {
                String lastId = rs.getString("librarian_id");  // eg: M014
                int number = Integer.parseInt(lastId.substring(1));  // -> 14
                newId = "S" + String.format("%03d", number + 1);  // -> M015
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return newId;
    }
}
