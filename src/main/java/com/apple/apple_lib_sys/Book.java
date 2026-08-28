package com.apple.apple_lib_sys;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.InputStream;

public class Book {
    private final ImageView images;
    private final SimpleStringProperty ISBN;
    private final SimpleStringProperty book_title;
    private final SimpleStringProperty author;
    private final SimpleStringProperty genre;
    private final SimpleIntegerProperty available_copies;
    private final SimpleStringProperty librarianName;

    public Book(String imageFileName, String ISBN, String book_title, String author, String genre, int available_copies, String librarianName) {
        this.images = buildImageView(imageFileName);
        this.images.setFitWidth(60);
        this.images.setFitHeight(80);
        this.images.setPreserveRatio(true);


        this.ISBN = new SimpleStringProperty(ISBN);
        this.book_title = new SimpleStringProperty(book_title);
        this.author = new SimpleStringProperty(author);
        this.genre = new SimpleStringProperty(genre);
        this.available_copies = new SimpleIntegerProperty(available_copies);
        this.librarianName = new SimpleStringProperty(librarianName);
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


    //normal getters
    public ImageView getImages() {
        return images;
    }
    public String getISBN() {
        return ISBN.get();
    }
    public String getBook_title() {
        return book_title.get();
    }
    public String getAuthor() {
        return author.get();
    }
    public String getGenre() {
        return genre.get();
    }
    public int getAvailable_copies() {
        return available_copies.get();
    }
    public String getLibrarianName() {
        return librarianName.get();
    }

    //property getters (for binding,listening to changes)
    public ImageView getImagesProperty() {
        return images;
    }
    public SimpleStringProperty ISBNProperty() {

        return ISBN;
    }

    public SimpleStringProperty book_titleProperty() {

        return book_title;
    }

    public SimpleStringProperty authorProperty() {

        return author;
    }

    public SimpleStringProperty genreProperty() {

        return genre;
    }

    public SimpleIntegerProperty getAvailable_copiesProperty() {
        return available_copies;
    }


    //setters
    public void setISBN(String ISBN) {

        this.ISBN.set(ISBN);
    }

    public void setBook_title(String book_title) {
        this.book_title.set(book_title);
    }

    public void setAuthor(String author) {

        this.author.set(author);
    }
    public void setGenre(String genre) {
        this.genre.set(genre);
    }

    public void setAvailable_copies(int available_copies) {

        this.available_copies.set(available_copies);
    }
    public void setImages(ImageView images) {

        this.images.setImage(images.getImage());
    }
}
