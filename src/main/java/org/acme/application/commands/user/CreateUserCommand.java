package org.acme.application.commands.user;

public class CreateUserCommand {
    private String name;
    private String country;
    private String username;

    public CreateUserCommand(String name, String country, String username) {
        this.name = name;
        this.country = country;
        this.username = username;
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
