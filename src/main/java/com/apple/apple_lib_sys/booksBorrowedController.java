package com.apple.apple_lib_sys;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javafx.scene.image.ImageView;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;


public class booksBorrowedController {

    @FXML private TableView<BorrowedBy> bookTable;
    @FXML private TableColumn<BorrowedBy, ImageView> coverPageColumn;
    @FXML private TableColumn<BorrowedBy, String> ISBNColumn;
    @FXML private TableColumn<BorrowedBy, String> titleColumn;
    @FXML private TableColumn<BorrowedBy, String> authorColumn;
    @FXML private TableColumn<BorrowedBy, String> memberIdColumn;
    @FXML private TableColumn<BorrowedBy, String> borrowDateColumn;
    @FXML private TableColumn<BorrowedBy, String> returnDateColumn;
    @FXML private TableColumn<BorrowedBy, Void> actionsColumn;
    @FXML private TextField bookSearchBar;

    databaseConnection connectNow = new databaseConnection();
    Connection connectDB = connectNow.getConnection();
    ObservableList<BorrowedBy>  borrow = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        coverPageColumn.setCellValueFactory(new PropertyValueFactory<>("imageFileName"));
        ISBNColumn.setCellValueFactory(new PropertyValueFactory<>("ISBN"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        memberIdColumn.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        borrowDateColumn.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        returnDateColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        setupActionsColumn();
        displayBorrow();
        setupSearchBar();

    }

    //display books borrowed in the table
    public void displayBorrow() {
        borrow.clear(); // clear previous data

        String bookBorrowedQuery;

        if (UserSession.getRole().equals("MEMBER")) {
            // Only show books borrowed by the logged-in member
            memberIdColumn.setVisible(false);
            actionsColumn.setVisible(false);

            bookBorrowedQuery = "SELECT books.images, books.isbn, books.book_title, " +
                    "author.author_name, borrowed_by.member_id, borrowed_by.borrow_date, borrowed_by.return_date " +
                    "FROM borrowed_by " +
                    "JOIN books ON borrowed_by.isbn = books.isbn " +
                    "JOIN author ON books.author_ID = author.author_ID " +
                    "WHERE borrowed_by.member_id = ? " +    // <-- filter by logged-in member
                    "ORDER BY borrowed_by.borrow_date";
        } else {
            // Admin/librarian sees all records
            bookBorrowedQuery = "SELECT books.images, books.isbn, books.book_title, " +
                    "author.author_name, borrowed_by.member_id, borrowed_by.borrow_date, borrowed_by.return_date " +
                    "FROM borrowed_by " +
                    "JOIN books ON borrowed_by.isbn = books.isbn " +
                    "JOIN author ON books.author_ID = author.author_ID " +
                    "ORDER BY borrowed_by.member_id";
        }

        try {
            PreparedStatement stmt = connectDB.prepareStatement(bookBorrowedQuery);

            // If it's a member, bind their ID
            if (UserSession.getRole().equals("MEMBER")) {
                stmt.setString(1, UserSession.getUserId());  // Assuming you store logged-in member ID
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                borrow.add(new BorrowedBy(
                        rs.getString("images"),
                        rs.getString("isbn"),
                        rs.getString("book_title"),
                        rs.getString("author_name"),
                        rs.getString("member_id"),
                        rs.getDate("borrow_date").toLocalDate(),
                        rs.getDate("return_date").toLocalDate()
                ));
            }

            bookTable.setItems(borrow);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // searchbar requirements
    public void setupSearchBar() {
        FilteredList<BorrowedBy> filtered = new FilteredList<>(borrow, b -> true);

        bookSearchBar.textProperty().addListener((obs, oldVal, newVal) -> {
            filtered.setPredicate(item -> {
                if (newVal == null || newVal.isEmpty())
                    return true;

                String filter = newVal.toLowerCase();

                return item.getTitle().toLowerCase().contains(filter)
                        || item.getAuthor().toLowerCase().contains(filter)
                        || item.getISBN().toLowerCase().contains(filter)
                        || item.getMemberId().toLowerCase().contains(filter);
            });
        });

        SortedList<BorrowedBy> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(bookTable.comparatorProperty());
        bookTable.setItems(sorted);
    }

    //photo for cover page
    private ImageView loadImage(String fileName) {
        try {
            //the images are stored here
            String resourcePath = "/com/apple/apple_lib_sys/images/" + fileName;
            InputStream is = getClass().getResourceAsStream(resourcePath);

            if (is != null) {
                Image img = new Image(is, 60, 80, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(60);
                iv.setFitHeight(80);
                iv.setPreserveRatio(true);
                return iv;
            }
            String[] fallbacks ={
                    "images/" + fileName,
                    "./images/" + fileName,
                    fileName
            };

            for (String p : fallbacks) {
                try {
                    java.io.File f = new java.io.File(p);
                    if (f.exists() && f.isFile()) {
                        Image img = new Image(f.toURI().toString(), 70, 90, true, true);
                        ImageView iv = new ImageView(img);
                        iv.setFitWidth(70);
                        iv.setFitHeight(90);
                        iv.setPreserveRatio(true);
                        return iv;
                    }
                } catch (Exception ex) {
                    // try next fallback
                }
            }



            // Not found: print debug and return placeholder
            System.err.println("loadImage: image not found for filename='" + fileName + "'. " +
                    "Tried resource: " + resourcePath + " and fallback paths.");
            return placeholderImageView();

        } catch (Exception e) {
            e.printStackTrace();
            return placeholderImageView();
        }
    }

    private ImageView placeholderImageView() {
        ImageView iv = new ImageView();
        iv.setFitWidth(60);
        iv.setFitHeight(80);
        iv.setPreserveRatio(true);
        return iv;
    }

    //for the return button
    public void setupActionsColumn(){
        actionsColumn.setCellFactory(col -> new TableCell<BorrowedBy, Void>() {

            //buttons for delete and edit
            private final Button returnBookButton = new Button("Return");
            private final VBox container = new VBox(5, returnBookButton); // 5 = spacing

            {
                returnBookButton.setOnAction(event -> {
                    BorrowedBy bb = getTableView().getItems().get(getIndex());
                    // Confirmation alert
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirm Return");
                    alert.setHeaderText("Return Book?");
                    alert.setContentText("Are you sure you want to return book ?");

                    // Show and wait for response
                    Optional<ButtonType> result = alert.showAndWait();

                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        // User confirmed
                        returnBook(bb);
                        displayBorrow();
                    }
                });
            }


            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                }
                else{
                    setGraphic(container);
                }
            }


        });
    }

    //return function
    public void returnBook(BorrowedBy bb){
        String deleteQuery = "delete from borrowed_by where ISBN = ? and member_id = ?";
        try{
            PreparedStatement stmt = connectDB.prepareStatement(deleteQuery);
            stmt.setString(1, bb.getISBN());
            stmt.setString(2, bb.getMemberId());
            stmt.executeUpdate();
            refreshBookList();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    public void refreshBookList() {
        displayBorrow();
    }
}