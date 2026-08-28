package com.apple.apple_lib_sys;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class logInController {

    @FXML
    private Label logInMessageLabel;
    @FXML
    private TextField logInIDTextField;
    @FXML
    private PasswordField passwordPasswordField;
    @FXML
    private Button logInButton;
    @FXML
    private Button registerAsMemberFormButton;
    @FXML
    private Button exitButton;

    public void logInButtonOnAction(ActionEvent e) {

        if (logInIDTextField.getText().isBlank() == false && passwordPasswordField.getText().isBlank() == false) {
            //logInMessageLabel.setText("Successfully logged in");

            validateLogIn();
        }
        else {
            logInMessageLabel.setText("Please enter your Library ID and password");
        }
    }

    public void exitButtonOnAction(ActionEvent e) {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        Platform.exit();
    }

    public void validateLogIn(){
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        String id = logInIDTextField.getText();
        String password = passwordPasswordField.getText();

        //three queries for members, staff, admin
        String memberQuery = "select count(1) from members where member_id = '" + id + "' and password = '" + password + "'";
        String staffQuery = "select count(1) from librarian where librarian_id = '" + id + "' and password = '" + password + "' and librarian_type = 'STAFF'";
        String adminQuery = "select count(1) from librarian where librarian_id = '" + id + "' and password = '" + password + "' and librarian_type = 'ADMIN'";
        try{
            Statement statementMember = connectDB.createStatement();
            ResultSet rsMember = statementMember.executeQuery(memberQuery);
            rsMember.next();
            boolean isMember = rsMember.getInt(1) == 1;

            Statement statementStaff = connectDB.createStatement();
            ResultSet rsStaff = statementStaff.executeQuery(staffQuery);
            rsStaff.next();
            boolean isStaff = rsStaff.getInt(1) == 1;

            Statement statementAdmin = connectDB.createStatement();
            ResultSet rsAdmin = statementAdmin.executeQuery(adminQuery);
            rsAdmin.next();
            boolean isAdmin = rsAdmin.getInt(1) == 1;


            if (isMember) {
                logInMessageLabel.setText("Member logged in successfully");
                // Save session role
                UserSession.set("MEMBER", id);
                openMainLayout();
            }
            else if (isStaff) {
                logInMessageLabel.setText("Staff logged in successfully");
                // save session role
                UserSession.set("STAFF", id);
                openMainLayout();
            }
            else  if (isAdmin) {
                logInMessageLabel.setText("Admin logged in successfully");
                // save session role
                UserSession.set("ADMIN", id);
                openMainLayout();
            }
            else {
                logInMessageLabel.setText("Invalid login. Please try again");
            }
        }
        catch (Exception e){
            e.printStackTrace();
            e.getCause();
        }
    }

    private void openMainLayout() {
        try{
            Stage currentStage = (Stage) logInButton.getScene().getWindow();
            currentStage.close(); // Close login window

            Parent root = FXMLLoader.load(getClass().getResource("mainLayout.fxml"));
            Stage mainStage = new Stage();
            mainStage.initStyle(StageStyle.UNDECORATED);
            mainStage.setScene(new Scene(root));
            mainStage.setTitle("Apple Library System");
            mainStage.show();
        }
        catch(Exception e){
            e.printStackTrace();
        }

    }

    public void registerAsMemberFormOnAction(ActionEvent e) {
        try{
            Parent root = FXMLLoader.load(getClass().getResource("registerAsMember.fxml"));
            Stage registerStage = new Stage();
            registerStage.initStyle(StageStyle.UNDECORATED);
            //primaryStage.setTitle("Hello!");
            registerStage.setScene(new Scene(root, 520, 400));
            registerStage.show();

            Stage stage = (Stage) registerAsMemberFormButton.getScene().getWindow();
            stage.close();
        }
        catch (Exception ex) {
            ex.printStackTrace();
            ex.getCause();
        }
    }








}