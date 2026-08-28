    package com.apple.apple_lib_sys;

    import javafx.collections.FXCollections;
    import javafx.collections.ObservableList;
    import javafx.event.ActionEvent;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.control.*;
    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.control.cell.PropertyValueFactory;
    import javafx.scene.layout.HBox;
    import javafx.stage.Stage;
    import javafx.stage.StageStyle;

    import java.sql.Connection;
    import java.sql.PreparedStatement;
    import java.sql.ResultSet;
    import java.sql.Statement;
    import java.util.Optional;


    public class librarianListController {
        @FXML private TableView<Librarian> librarianTable;
        @FXML private TableColumn<Librarian, String> librarianIdColumn;
        @FXML private TableColumn<Librarian, String> librarianTypeColumn;
        @FXML private TableColumn<Librarian, String> librarianNameColumn;
        @FXML private TableColumn<Librarian, String> librarianPhoneNumberColumn;
        @FXML private TableColumn<Librarian, String> passwordColumn;
        @FXML private TableColumn<Librarian, Void> actionsLibrarianColumn;
        @FXML private Button registerLibrarianForm;
        databaseConnection connectNow = new databaseConnection();
        Connection connectDB = connectNow.getConnection();

        @FXML
        public void initialize() {
            librarianIdColumn.setCellValueFactory(new PropertyValueFactory<>("librarian_id"));
            librarianTypeColumn.setCellValueFactory(new PropertyValueFactory<>("librarian_type"));
            librarianNameColumn.setCellValueFactory(new PropertyValueFactory<>("librarian_name"));
            librarianPhoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("librarian_phone_number"));
            passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));
            setupActionsColumn();
            displayLibrarian();

        }

        //display librarian in the table
        public void displayLibrarian(){
            ObservableList<Librarian> librarian = FXCollections.observableArrayList();


            //sql select query
            String librarianListQuery =  "select librarian_id, librarian_type, librarian_name, librarian_phone_number, password from librarian";

            try {
                Statement statementLibrarian = connectDB.createStatement();
                ResultSet rs = statementLibrarian.executeQuery(librarianListQuery);
                while (rs.next()) {
                    librarian.add(new Librarian(
                            rs.getString("librarian_id"),
                            rs.getString("librarian_type"),
                            rs.getString("librarian_name"),
                            rs.getString("librarian_phone_number"),
                            rs.getString("password")
                    ));
                }
                librarianTable.setItems(librarian);

            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
        public void setupActionsColumn(){
            actionsLibrarianColumn.setCellFactory(col -> new TableCell<Librarian, Void>() {

                //buttons for delete and edit
                private final Button deleteLibrarianButton = new Button("Delete");
                private final Button editLibrarianButton = new Button("Edit");
                private final HBox container = new HBox(5, editLibrarianButton, deleteLibrarianButton); // 5 = spacing

                {
                    deleteLibrarianButton.setOnAction(event -> {
                        Librarian l = getTableView().getItems().get(getIndex());
                        // Confirmation alert
                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                        alert.setTitle("Confirm Deletion");
                        alert.setHeaderText("Delete Librarian?");
                        alert.setContentText("Are you sure you want to delete librarian \"" + l.getLibrarian_id() + "\" ?");

                        // Show and wait for response
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            // User confirmed
                            deleteLibrarian(l);
                            displayLibrarian();
                        }
                    });
                }
                {
                    editLibrarianButton.setOnAction(event -> {
                        try {
                            Librarian l = getTableView().getItems().get(getIndex());
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("editLibrarian.fxml"));
                            Parent root = loader.load();

                            editLibrarianController controller = loader.getController();
                            controller.setLibrarian(l, connectDB); // pass member object and DB connection

                            Stage stage = new Stage();
                            stage.setScene(new Scene(root));
                            stage.initStyle(StageStyle.UNDECORATED);
                            stage.showAndWait(); // wait until user closes

                            // refresh table after editing
                            displayLibrarian();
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

        public void deleteLibrarian(Librarian l){
            String deleteQuery = "delete from librarian where librarian_id = ?";
            try{
                PreparedStatement stmt = connectDB.prepareStatement(deleteQuery);
                stmt.setString(1, l.getLibrarian_id());
                stmt.executeUpdate();
            }
            catch(Exception e){
                e.printStackTrace();
            }
        }

        //update librarian list
        public void updateLibrarian(Librarian l) {
            String librarianUpdateQuery = "UPDATE librarian SET librarian_type=?, librarian_name=?, librarian_phone_number=?, password=? WHERE librarian_id=?";

            try{
                PreparedStatement stmt = connectDB.prepareStatement(librarianUpdateQuery);
                stmt.setString(1, l.getLibrarian_type());
                stmt.setString(2, l.getLibrarian_name());
                stmt.setString(3, l.getLibrarian_phone_number());
                stmt.setString(4, l.getPassword());
                stmt.setString(5, l.getLibrarian_id());
                stmt.executeUpdate();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        public void refreshLibrarianList(){
            displayLibrarian();
        }
        public void registerLibrarianFormOnAction(ActionEvent e) {
            try{
                Parent root = FXMLLoader.load(getClass().getResource("registerLibrarian.fxml"));
                Stage registerStage = new Stage();
                registerStage.initStyle(StageStyle.UNDECORATED);
                //primaryStage.setTitle("Hello!");
                registerStage.setScene(new Scene(root, 520, 400));
                registerStage.show();

                Stage stage = (Stage) registerLibrarianForm.getScene().getWindow();
            }
            catch (Exception ex) {
                ex.printStackTrace();
                ex.getCause();
            }
        }


    }

