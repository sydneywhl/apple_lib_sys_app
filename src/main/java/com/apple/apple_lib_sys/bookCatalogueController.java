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


public class bookCatalogueController {
    @FXML
    private Button registerBookButton;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, ImageView> coverPageColumn;
    @FXML private TableColumn<Book, String> ISBNColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, String> genreColumn;
    @FXML private TableColumn<Book, String> availableCopiesColumn;
    @FXML private TableColumn<Book, Void> actionsColumn;
    @FXML private TableColumn<Book, String> lastEditedColumn;
    @FXML private Button registerBookForm;
    @FXML private TextField bookSearchBar;

    databaseConnection connectNow = new databaseConnection();
    Connection connectDB = connectNow.getConnection();
    ObservableList<Book>  book = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        coverPageColumn.setCellValueFactory(new PropertyValueFactory<>("images"));
        ISBNColumn.setCellValueFactory(new PropertyValueFactory<>("ISBN"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("book_title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        genreColumn.setCellValueFactory(new PropertyValueFactory<>("genre"));
        availableCopiesColumn.setCellValueFactory(new PropertyValueFactory<>("available_copies"));
        lastEditedColumn.setCellValueFactory(new PropertyValueFactory<>("librarianName"));
        setupActionsColumn();
        displayBook();
        setupSearchBar();

    }

    //display books in the table
    public void displayBook(){
        if (UserSession.getRole().equals("MEMBER")){
            lastEditedColumn.setVisible(false);
            actionsColumn.setVisible(false);
            registerBookForm.setVisible(false);
        }




        //sql select query
        String bookListQuery =  "select images, books.isbn, books.book_title, author.author_name, genre.genre_name, books.available_copies, librarian.librarian_name" +
                "    from books" +
                "    join author on books.author_ID = author.author_ID " +
                "    join librarian on books.librarian_id = librarian.librarian_id" +
                "    join genre on genre.genre_ID = books.genre_ID" +
                "    order by books.isbn";

        try {
            Statement statement = connectDB.createStatement();
            ResultSet rs = statement.executeQuery(bookListQuery);
            while (rs.next()) {

                book.add(new Book(
                        rs.getString("images"),
                        rs.getString("ISBN"),
                        rs.getString("book_title"),
                        rs.getString("author_name"),
                        rs.getString("genre_name"),
                        rs.getInt("available_copies"),
                        rs.getString("librarian_name")
                ));
            }
            bookTable.setItems(book);

        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
    public void setupSearchBar() {
        FilteredList<Book> filteredData = new FilteredList<>(book, b -> true);

        bookSearchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(book -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true; // no filter
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (book.getBook_title().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // filter matches title
                } else if (book.getAuthor().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // filter matches author
                } else if (book.getISBN().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // filter matches ISBN
                }
                return false; // no match
            });
        });

        SortedList<Book> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(bookTable.comparatorProperty());
        bookTable.setItems(sortedData);
    }

    //load cover page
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

    //update, delete,edit button
    public void setupActionsColumn(){
        actionsColumn.setCellFactory(col -> new TableCell<Book, Void>() {

            //buttons for delete and edit
            private final Button deleteBookButton = new Button("Delete");
            private final Button editBookButton = new Button("Edit");
            private final Button borrowBookButton = new Button("Borrow");
            private final VBox container = new VBox(5, editBookButton, deleteBookButton, borrowBookButton); // 5 = spacing

            {
                deleteBookButton.setOnAction(event -> {
                    Book b = getTableView().getItems().get(getIndex());
                    // Confirmation alert
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirm Deletion");
                    alert.setHeaderText("Delete Book?");
                    alert.setContentText("Are you sure you want to delete book ?");

                    // Show and wait for response
                    Optional<ButtonType> result = alert.showAndWait();

                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        // User confirmed
                        deleteBook(b);
                        displayBook();
                    }
                });
            }
            {
                editBookButton.setOnAction(event -> {
                    try {
                        Book b = getTableView().getItems().get(getIndex());
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("editBookQuantity.fxml"));
                        Parent root = loader.load();

                        editBookQuantityController controller = loader.getController();
                        controller.setBook(b, connectDB); // pass member object and DB connection

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.initStyle(StageStyle.UNDECORATED);
                        stage.showAndWait(); // wait until user closes

                        // refresh table after editing
                        displayBook();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                borrowBookButton.setOnAction(event -> {
                    try {
                        Book b = getTableView().getItems().get(getIndex());
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("borrowBook.fxml"));
                        Parent root = loader.load();

                        borrowBookController controller = loader.getController();
                        controller.setBook(b, connectDB); // pass member object and DB connection

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.initStyle(StageStyle.UNDECORATED);
                        stage.showAndWait(); // wait until user closes

                        // refresh table after editing
                        displayBook();
                    } catch (Exception e) {
                        e.printStackTrace();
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

    public void deleteBook(Book b){
        String deleteQuery = "delete from books where ISBN = ?";
        try{
            PreparedStatement stmt = connectDB.prepareStatement(deleteQuery);
            stmt.setString(1, b.getISBN());
            stmt.executeUpdate();
            refreshBookList();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    public void refreshBookList(){
        displayBook();
    }
    public void registerBookFormOnAction(ActionEvent e) {
        try{
            Parent root = FXMLLoader.load(getClass().getResource("registerBook.fxml"));
            Stage registerStage = new Stage();
            registerStage.initStyle(StageStyle.UNDECORATED);
            //primaryStage.setTitle("Hello!");
            registerStage.setScene(new Scene(root, 642, 500));
            registerStage.show();

            Stage stage = (Stage) registerBookForm.getScene().getWindow();
        }
        catch (Exception ex) {
            ex.printStackTrace();
            ex.getCause();
        }
    }



}
