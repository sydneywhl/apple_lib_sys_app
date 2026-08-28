package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class editMemberController {
    @FXML private TextField nameTextField;
    @FXML private TextField phoneNumTextField;
    @FXML private TextField passwordPasswordField;
    @FXML private Button saveEditButton;
    @FXML private Label editMemberMessageLabel;

    private Member member;
    private Connection connectDB;

    public void setMember(Member m, Connection conn) {
        this.member = m;
        this.connectDB = conn;
        // populate fields
        nameTextField.setText(m.getMember_name());
        phoneNumTextField.setText(m.getMember_phone_number());
        passwordPasswordField.setText(m.getPassword());
    }

    @FXML
    private void saveEditButtonOnAction(ActionEvent event) {
        if (nameTextField.getText().isBlank() == false && phoneNumTextField.getText().isBlank() == false && passwordPasswordField.getText().isBlank() == false) {
            if (passwordPasswordField.getText().length()<8 || passwordPasswordField.getText().length() >20) {
                editMemberMessageLabel.setText("Password must be 8-20 characters");
                return;
            }
            if(phoneNumTextField.getText().length()<10 && phoneNumTextField.getText().length()<11) {
                editMemberMessageLabel.setText("Phone number must be 10-11 characters");
                return;
            }

            editMember();
            //registerMessageLabel.setText("Registration Successful");

        }
        else {
            editMemberMessageLabel.setText("Please fill in all details");
        }
    }

    public void editMember(){
        member.setMember_name(nameTextField.getText());
        member.setMember_phone_number(phoneNumTextField.getText());
        member.setPassword(passwordPasswordField.getText());

        try {
            String query = "UPDATE members SET member_name=?, member_phone_number=?, password=? WHERE member_id=?";
            PreparedStatement stmt = connectDB.prepareStatement(query);
            stmt.setString(1, member.getMember_name());
            stmt.setString(2, member.getMember_phone_number());
            stmt.setString(3, member.getPassword());
            stmt.setString(4, member.getMember_id());
            stmt.executeUpdate();

            editMemberMessageLabel.setText("Edit Successful!");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(e -> closeWindow());
            delay.play();

        }
        catch (Exception e) {
            e.printStackTrace();
        }

        // close window
        ((Stage) saveEditButton.getScene().getWindow()).close();

    }

    public void closeWindow(){
        Stage stage = (Stage) saveEditButton.getScene().getWindow();
        stage.close();
    }
}
