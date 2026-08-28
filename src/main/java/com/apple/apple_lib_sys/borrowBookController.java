package com.apple.apple_lib_sys;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.*;
import java.time.LocalDate;

public class borrowBookController {
    @FXML TextField ISBNTextField;
    @FXML TextField memberIdTextField;
    @FXML Button borrowBookButton;
    @FXML Label borrowBookMessageLabel;

    private Book book;
    private Connection connectDB;


    public void setBook(Book b, Connection conn){
        this.book=b;
        this.connectDB=conn;

        ISBNTextField.setText(b.getISBN());
    }

    public void borrowBookButtonOnAction(ActionEvent event){
        try{
            String memberId = memberIdTextField.getText();

            // Validate member exists
            String memberQuery = "SELECT * FROM members WHERE member_id = ?";
            PreparedStatement stmt = connectDB.prepareStatement(memberQuery);
            stmt.setString(1, memberId);
            ResultSet memberResult = stmt.executeQuery();

            if (!memberResult.next()) {
                borrowBookMessageLabel.setText("Member not found!");
                return;
            }

            // Prevent borrowing same book twice (if not returned)
            String duplicateQuery = "SELECT * FROM borrowed_by WHERE member_id = ? AND isbn = ?";
            PreparedStatement checkDuplicate = connectDB.prepareStatement(duplicateQuery);
            checkDuplicate.setString(1, memberId);
            checkDuplicate.setString(2, book.getISBN());
            ResultSet dup = checkDuplicate.executeQuery();

            if (dup.next()) {
                borrowBookMessageLabel.setText("Already borrowed this book!");
                return;
            }

            // Check if copies are available
            String copiesQuery = "SELECT available_copies FROM books WHERE isbn = ?";
            PreparedStatement checkCopies = connectDB.prepareStatement(copiesQuery);
            checkCopies.setString(1, book.getISBN());
            ResultSet copiesResult = checkCopies.executeQuery();

            if (!copiesResult.next() || copiesResult.getInt("available_copies") <= 0) {
                borrowBookMessageLabel.setText("No copies available!");
                return;
            }

            // Insert borrow record
            String borrowRecord = "INSERT INTO borrowed_by (isbn, member_id, borrow_date, return_date) VALUES (?, ?, ?, ?)";
            PreparedStatement borrowBook = connectDB.prepareStatement(borrowRecord);
            borrowBook.setString(1, book.getISBN());
            borrowBook.setString(2, memberId);

            LocalDate borrowDate = LocalDate.now();
            LocalDate returnDate = borrowDate.plusDays(7);

            borrowBook.setDate(3, java.sql.Date.valueOf(borrowDate));
            borrowBook.setDate(4, java.sql.Date.valueOf(returnDate));
            borrowBook.executeUpdate();

            // Update available copies
            String updateCopies = "UPDATE books SET available_copies = available_copies - 1 WHERE isbn = ?";
            PreparedStatement updateStmt = connectDB.prepareStatement(updateCopies);
            updateStmt.setString(1, book.getISBN());
            updateStmt.executeUpdate();

            // Success message
            borrowBookMessageLabel.setText("Borrowed successfully!");
            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(e -> closeWindow());
            delay.play();

        } catch (Exception e) {
            e.printStackTrace();
            borrowBookMessageLabel.setText("Error borrowing book.");
        }
    }

    public void closeWindow(){
        Stage stage = (Stage) borrowBookButton.getScene().getWindow();
        stage.close();
    }

}
