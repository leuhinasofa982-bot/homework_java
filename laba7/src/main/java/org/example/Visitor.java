package org.example;

import java.util.List;

public class Visitor {
    private String name;
    private String surname;
    private String phone;
    private Boolean subscribed;
    private List<Book> favoriteBooks;

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getPhone() {
        return phone;
    }

    public Boolean getSubscribed() {
        return subscribed;
    }

    public List<Book> getFavoriteBooks() {
        return favoriteBooks;
    }
}
