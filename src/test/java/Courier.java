public class Courier {
    private String login;
    private String password;
    private String firstName;

    public Courier(String loginNew, String passwordNew, String firstNameNew){
        this.login=loginNew;
        this.password=passwordNew;
        this.firstName=firstNameNew;
    }

    public Courier(){

    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPassword() {
        return password;
    }

    public String getLogin() {
        return login;
    }

    public String getFirstName() {
        return firstName;
    }
}
