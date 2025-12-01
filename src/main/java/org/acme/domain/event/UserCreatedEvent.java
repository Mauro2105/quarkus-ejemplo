package org.acme.domain.event;

public class UserCreatedEvent {
    private Long id;
    private String name;
    private String country;
    private String username;

    public UserCreatedEvent() {
    }

    public UserCreatedEvent(Long id, String name, String country, String username) {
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
