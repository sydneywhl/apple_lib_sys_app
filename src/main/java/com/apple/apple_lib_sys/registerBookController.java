package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;


public class registerBookController {
    @FXML
    private TextField ISBNTextField;
    @FXML
    private TextField titleTextField;
    @FXML
    private ComboBox<Author> authorDropdown;
    @FXML
    private ComboBox<Genre> genreDropdown;
    @FXML
    private TextField copiesTextField;
    @FXML
    private Button registerBookButton;
    @FXML
    private Label registerBookMessageLabel;
    @FXML
    private Button coverPageButton;

    private String savedImagePath = null;

    public void initialize(){
        loadAuthors();
        loadGenre();
    }

    public void coverPageButtonOnAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Book Image");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile == null) {
            return;
        }

        try {
            // Create folder if not exist
            File folder = new File("images");
            if (!folder.exists()) {
                folder.mkdirs();
            }

            // Copy the image into your project folder
            String destPath = System.currentTimeMillis() + "_" + selectedFile.getName();
            Files.copy(selectedFile.toPath(), Paths.get(destPath), StandardCopyOption.REPLACE_EXISTING);

            savedImagePath = destPath; // Save path for DB

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void loadAuthors(){
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        try {
            String query = "SELECT author_id, author_name FROM author";
            PreparedStatement stmt = connectDB.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("author_id");
                String name = rs.getString("author_name");

                authorDropdown.getItems().add(new Author(id, name));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        Author selectedAuthor = authorDropdown.getValue();
        if (selectedAuthor != null){
            String author_id = selectedAuthor.getId();
            String author_name = selectedAuthor.getName();

        }
    }

    public void loadGenre(){
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        try {
            String query = "SELECT genre_id,genre_name FROM genre";
            PreparedStatement stmt = connectDB.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("genre_id");
                String name = rs.getString("genre_name");

                genreDropdown.getItems().add(new Genre(id, name));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        Genre selectedGenre = genreDropdown.getValue();
        if (selectedGenre != null){
            String genre_id = selectedGenre.getId();
            String genre_name = selectedGenre.getName();

        }
    }



    public void registerBookButtonOnAction(ActionEvent e) {
        Author selectedAuthor = authorDropdown.getValue();
        if (selectedAuthor == null){
            registerBookMessageLabel.setText("Please Select Author");
            return;
        }
        Genre selectedGenre = genreDropdown.getValue();
        if (selectedGenre == null){
            registerBookMessageLabel.setText("Please Select Genre");
            return;
        }

        if (ISBNTextField.getText().isBlank() ||
                titleTextField.getText().isBlank() ||
                copiesTextField.getText().isBlank()) {

            registerBookMessageLabel.setText("Please fill all fields");
            return;
        }

        String authorId = selectedAuthor.getId();
        String genreId = selectedGenre.getId();

        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();



        //get form data
        String ISBN = ISBNTextField.getText();
        String title = titleTextField.getText();
        String author = authorId;
        String genre = genreId;
        String librarian = UserSession.getUserId();


        //create a sql insert
        String registerBook = "INSERT INTO books (ISBN, book_title, author_id, genre_id, available_copies, images, librarian_id) VALUES (?,?,?,?,?,?,?)";

        //put in db
        try{
            PreparedStatement statement = connectDB.prepareStatement(registerBook);

            statement.setString(1, ISBN);
            statement.setString(2, title);
            statement.setString(3, author);
            statement.setString(4, genre);
            statement.setInt(5, Integer.parseInt(copiesTextField.getText()));
            statement.setString(6, savedImagePath);
            statement.setString(7, librarian);

            statement.executeUpdate();

            registerBookMessageLabel.setText("Registration Successful!");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(event -> closeWindow());
            delay.play();
        }
        catch(Exception ex){
            ex.printStackTrace();
            registerBookMessageLabel.setText("Registration Failed");

            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(event -> closeWindow());
            delay.play();
        }
    }

    public void closeWindow(){
        Stage stage = (Stage) registerBookButton.getScene().getWindow();
        stage.close();

    }

}
