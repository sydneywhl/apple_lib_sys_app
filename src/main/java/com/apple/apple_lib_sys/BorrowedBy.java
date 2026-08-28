package com.apple.apple_lib_sys;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDate;

public class BorrowedBy {

    private String ISBN;
    private String memberId;
    private LocalDate borrowDate;
    private LocalDate returnDate;

    // extra fields from books/author table
    private final ImageView images;
    private final String title;
    private final String author;


    public BorrowedBy (String imageFileName,String ISBN, String title, String author, String memberId,
                        LocalDate borrowDate, LocalDate returnDate) {

        this.images = buildImageView(imageFileName);
        this.images.setFitWidth(60);
        this.images.setFitHeight(80);
        this.images.setPreserveRatio(true);

        this.ISBN = ISBN;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;

        this.title = title;
        this.author = author;
    }

    private ImageView buildImageView(String fileName) {
        try {
            String resourcePath = "/com/apple/apple_lib_sys/images/" + fileName;
            InputStream is = getClass().getResourceAsStream(resourcePath);
            Image img;
            if (is != null) {
                img = new Image(is, 70, 90, true, true);
            } else {
                java.io.File f = new File(fileName);
                if (f.exists()) img = new Image(f.toURI().toString(), 70, 90, true, true);
                else return placeholderImageView();
            }
            ImageView iv = new ImageView(img);
            iv.setFitWidth(60);
            iv.setFitHeight(80);
            iv.setPreserveRatio(true);
            return iv;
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


    // Getters (TableView requires them)
    public String getISBN() { return ISBN; }
    public String getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public ImageView getImageFileName() { return images; }
}
