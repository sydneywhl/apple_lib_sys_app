package com.apple.apple_lib_sys;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.concurrent.ExecutionException;

public class mainLayoutController {
    @FXML
    private AnchorPane sidebar;
    @FXML
    private AnchorPane contentArea;
    @FXML
    private Button bookCatalogueButton;
    @FXML
    private Button booksBorrowedButton;
    @FXML
    private Button memberListButton;
    @FXML
    private Button librarianListButton;
    @FXML
    private Button accountDetailsButton;
    @FXML
    private Button logOutButton;

    public void initialize() {
        String role = UserSession.getRole();

        if (role.equals("MEMBER")) {
            memberListButton.setVisible(false);
            librarianListButton.setVisible(false);
        }
        if (role.equals("STAFF")) {
            librarianListButton.setVisible(false);
        }
        // admin sees everything (no need to hide)
    }
    private void loadCenterContent(String fxmlFile){
        try{
            AnchorPane pane = FXMLLoader.load(getClass().getResource(fxmlFile));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(pane);

            AnchorPane.setBottomAnchor(pane,0.0);
            AnchorPane.setRightAnchor(pane,0.0);
            AnchorPane.setTopAnchor(pane,0.0);
            AnchorPane.setLeftAnchor(pane,0.0);
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    public void bookCatalogueButtonOnAction(ActionEvent e) {
        loadCenterContent("bookCatalogue.fxml");
    }
    public void booksBorrowedButtonOnAction(ActionEvent e) {
        loadCenterContent("booksBorrowed.fxml");
    }
    public void memberListButtonOnAction(ActionEvent e) {
        loadCenterContent("memberList.fxml");
    }
    public void librarianListButtonOnAction(ActionEvent e) {
        loadCenterContent("librarianList.fxml");
    }
    public void accountDetailsButtonOnAction(ActionEvent e) {
        loadCenterContent("accountDetails.fxml");
    }
    public void logOutButtonOnAction(ActionEvent e) {

        //unsets the user session with null
        UserSession.set(null,null);

        //closes current 'page' (mainLayout + whatever is in the contentArea)
        Stage currentStage = (Stage) logOutButton.getScene().getWindow();
        currentStage.close();

        try{
            //reopen login page
            Parent root = FXMLLoader.load(getClass().getResource("logIn.fxml"));
            Stage logInStage = new Stage();
            logInStage.initStyle(StageStyle.UNDECORATED);
            //primaryStage.setTitle("Hello!");
            logInStage.setScene(new Scene(root, 520, 400));
            logInStage.show();
        }
        catch(Exception ex){
            ex.printStackTrace();
        }
    }








}
