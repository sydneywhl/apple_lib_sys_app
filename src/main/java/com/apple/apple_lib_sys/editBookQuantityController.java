package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class editBookQuantityController {
    @FXML private Label ISBNLabel;
    @FXML private Label titleLabel;
    @FXML private Label authorLabel;
    @FXML private Label genreLabel;
    @FXML private TextField availableCopiesTextField;
    @FXML private Button editBookButton;
    @FXML private Label editBookMessageLabel;
    @FXML private ImageView coverPageImage;


    private Book book;
    private Connection connectDB;


    public void setBook(Book b, Connection conn) {
        this.book = b;
        this.connectDB = conn;
        // populate fields
        coverPageImage.setImage(b.getImages().getImage());
        coverPageImage.setFitWidth(70);
        coverPageImage.setFitHeight(90);
        coverPageImage.setPreserveRatio(true);
        ISBNLabel.setText(b.getISBN());
        titleLabel.setText(b.getBook_title());
        authorLabel.setText(b.getAuthor());
        genreLabel.setText(b.getGenre());
        availableCopiesTextField.setText(String.valueOf(b.getAvailable_copies()));
    }

    @FXML
    private void editBookButtonOnAction(ActionEvent event) {
        //if available copies are less than 0
        try {
            int copies = Integer.parseInt(availableCopiesTextField.getText());
            if (copies < 0) {
                editBookMessageLabel.setText("Available copies cannot be less than 0");
                return;
            }

            editBook();
        }
        catch (Exception e) {
            editBookMessageLabel.setText("Please enter a valid number");
        }
    }

    public void editBook(){

        int copies = Integer.parseInt(availableCopiesTextField.getText());

        try {
            String query = "UPDATE books SET available_copies = ? WHERE ISBN=?";
            PreparedStatement stmt = connectDB.prepareStatement(query);
            stmt.setInt(1, copies);
            stmt.setString(2, book.getISBN());
            stmt.executeUpdate();

            editBookMessageLabel.setText("Edit Successful!");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(e -> closeWindow());
            delay.play();

        }
        catch (Exception e) {
            e.printStackTrace();
        }

        // close window
        ((Stage) editBookButton.getScene().getWindow()).close();
    }

    public void closeWindow(){
        Stage stage = (Stage) editBookButton.getScene().getWindow();
        stage.close();
    }
}
