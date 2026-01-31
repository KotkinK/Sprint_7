package dto;

public class CourierCreateDTO {

    private String login;
    private String password;
    private String firstName;

    public CourierCreateDTO(String firstName, String password, String login) {
        this.firstName = firstName;
        this.password = password;
        this.login = login;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
}
