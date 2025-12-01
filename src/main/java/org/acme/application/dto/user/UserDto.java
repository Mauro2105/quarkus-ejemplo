package org.acme.application.dto.user;

public class UserDto {
    private Long id;
    private String name;
    private String country;
    private String username;

    public UserDto() {
    }

    public UserDto(Long id, String name, String country, String username) {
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
