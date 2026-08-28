package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class editLibrarianController {
    @FXML private TextField nameTextField;
    //librarianTypeTextField;
    @FXML private TextField phoneNumberTextField;
    @FXML private TextField passwordPasswordField;
    @FXML private Button saveEditButton;
    @FXML private Label editLibrarianMessageLabel;
    @FXML private RadioButton staffRadioButton;
    @FXML private RadioButton adminRadioButton;

    private Librarian librarian;
    private Connection connectDB;

    @FXML
    public void initialize() {
        adminRadioButton.setOnAction(e -> {
            if (adminRadioButton.isSelected()) staffRadioButton.setSelected(false);
        });

        staffRadioButton.setOnAction(e -> {
            if (staffRadioButton.isSelected()) adminRadioButton.setSelected(false);
        });
    }

    public void setLibrarian(Librarian l , Connection conn) {
        this.librarian = l;
        this.connectDB = conn;
        // populate fields
        nameTextField.setText(l.getLibrarian_name());
        phoneNumberTextField.setText(l.getLibrarian_phone_number());
        passwordPasswordField.setText(l.getPassword());
    }

    @FXML
    private void saveEditButtonOnAction(ActionEvent event) {
        if (nameTextField.getText().isBlank() == false && phoneNumberTextField.getText().isBlank() == false && passwordPasswordField.getText().isBlank() == false) {
            if (passwordPasswordField.getText().length()<8 || passwordPasswordField.getText().length() >20) {
                editLibrarianMessageLabel.setText("Password must be 8-20 characters");
                return;
            }
            if(phoneNumberTextField.getText().length()<10 && phoneNumberTextField.getText().length()<11) {
                editLibrarianMessageLabel.setText("Phone number must be 10-11 characters");
                return;
            }

            editLibrarian();
            //registerMessageLabel.setText("Registration Successful");

        }
        else {
            editLibrarianMessageLabel.setText("Please fill in all details");
        }
    }

    public void editLibrarian(){
        librarian.setLibrarian_name(nameTextField.getText());
        //librarian.setLibrarian_type(librarianTypeTextField.getText());
        librarian.setLibrarian_phone_number(phoneNumberTextField.getText());
        librarian.setPassword(passwordPasswordField.getText());

        try {
            String librarianType;
            if (adminRadioButton.isSelected()) {
                librarianType = "ADMIN";
            }
            else if(staffRadioButton.isSelected()) {
                librarianType = "STAFF";
            }
            else{
                editLibrarianMessageLabel.setText("You need to choose a type of librarian");
                return;
            }

            String query = "UPDATE librarian SET librarian_type=?, librarian_name=?, librarian_phone_number=?, password=? WHERE librarian_id=?";
            PreparedStatement stmt = connectDB.prepareStatement(query);
            stmt.setString(1, librarianType);
            stmt.setString(2, librarian.getLibrarian_name());
            stmt.setString(3, librarian.getLibrarian_phone_number());
            stmt.setString(4, librarian.getPassword());
            stmt.setString(5, librarian.getLibrarian_id());
            stmt.executeUpdate();

            editLibrarianMessageLabel.setText("Edit Successful!");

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
