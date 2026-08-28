package com.apple.apple_lib_sys;

import javafx.beans.Observable;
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
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;


public class memberListController {
    @FXML private TableView<Member> memberTable;
    @FXML private TableColumn<Member, String> memberIdColumn;
    @FXML private TableColumn<Member, String> memberNameColumn;
    @FXML private TableColumn<Member, String> memberPhoneNumberColumn;
    @FXML private TableColumn<Member, String> passwordColumn;
    @FXML private TableColumn<Member, Void> actionsColumn;
    @FXML private Button registerNewMemberForm;
    @FXML private TextField memberSearchBar;
    databaseConnection connectNow = new databaseConnection();
    Connection connectDB = connectNow.getConnection();
    ObservableList<Member> members = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        memberIdColumn.setCellValueFactory(new PropertyValueFactory<>("member_id"));
        memberNameColumn.setCellValueFactory(new PropertyValueFactory<>("member_name"));
        memberPhoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("member_phone_number"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));
        setupActionsColumn();
        displayMember();
        setupSearchBar();

    }

    //display member in the table
    public void displayMember(){

        //sql select query
        String memberListQuery =  "select member_id, member_name, member_phone_number, password from members";

        try {
            Statement statementMember = connectDB.createStatement();
            ResultSet rs = statementMember.executeQuery(memberListQuery);
            while (rs.next()) {
                members.add(new Member(
                        rs.getString("member_id"),
                        rs.getString("member_name"),
                        rs.getString("member_phone_number"),
                        rs.getString("password")
                ));
            }
            memberTable.setItems(members);

        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
    public void setupActionsColumn(){
        actionsColumn.setCellFactory(col -> new TableCell<Member, Void>() {

            //buttons for delete and edit
            private final Button deleteMemberButton = new Button("Delete");
            private final Button editMemberButton = new Button("Edit");
            private final HBox container = new HBox(5, editMemberButton, deleteMemberButton); // 5 = spacing

            {
                deleteMemberButton.setOnAction(event -> {
                    Member m = getTableView().getItems().get(getIndex());
                    // Confirmation alert
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirm Deletion");
                    alert.setHeaderText("Delete Member?");
                    alert.setContentText("Are you sure you want to delete member \"" + m.getMember_id() + "\" ?");

                    // Show and wait for response
                    Optional<ButtonType> result = alert.showAndWait();

                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        // User confirmed
                        deleteMember(m);
                        displayMember();
                    }
                });
            }
            {
                editMemberButton.setOnAction(event -> {
                    try {
                        Member m = getTableView().getItems().get(getIndex());
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("editMember.fxml"));
                        Parent root = loader.load();

                        editMemberController controller = loader.getController();
                        controller.setMember(m, connectDB); // pass member object and DB connection

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.initStyle(StageStyle.UNDECORATED);
                        stage.showAndWait(); // wait until user closes

                        // refresh table after editing
                        displayMember();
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
    public void setupSearchBar() {
        FilteredList<Member> filteredData = new FilteredList<>(members, m -> true);

        memberSearchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(members -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true; // no filter
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (members.getMember_id().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // filter matches member_id
                } else if (members.getMember_name().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // filter matches member name
                }
                return false; // no match
            });
        });

        SortedList<Member> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(memberTable.comparatorProperty());
        memberTable.setItems(sortedData);
    }

    public void deleteMember(Member m){
        String deleteQuery = "delete from members where member_id = ?";
        try{
            PreparedStatement stmt = connectDB.prepareStatement(deleteQuery);
            stmt.setString(1, m.getMember_id());
            stmt.executeUpdate();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    //update member list
    public void updateMember(Member m) {
        String memberUpdateQuery = "UPDATE members SET member_name=?, member_phone_number=?, password=? WHERE member_id=?";

        try{
            PreparedStatement stmt = connectDB.prepareStatement(memberUpdateQuery);
            stmt.setString(1, m.getMember_name());
            stmt.setString(2, m.getMember_phone_number());
            stmt.setString(3, m.getPassword());
            stmt.setString(4, m.getMember_id());
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void refreshMemberList(){

        displayMember();
    }
    public void registerNewMemberFormOnAction(ActionEvent e) {
        try{
            Parent root = FXMLLoader.load(getClass().getResource("registerNewMember.fxml"));
            Stage registerStage = new Stage();
            registerStage.initStyle(StageStyle.UNDECORATED);
            //primaryStage.setTitle("Hello!");
            registerStage.setScene(new Scene(root, 520, 400));
            registerStage.show();

            Stage stage = (Stage) registerNewMemberForm.getScene().getWindow();
        }
        catch (Exception ex) {
            ex.printStackTrace();
            ex.getCause();
        }
    }


}

