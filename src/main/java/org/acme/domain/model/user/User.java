package org.acme.domain.model.user;

public class User {
    private Long id;
    private String name;
    private String country;
    private String username;

    public User(Long id, String name, String country, String username) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getUsername() {
        return username;
    }
}
