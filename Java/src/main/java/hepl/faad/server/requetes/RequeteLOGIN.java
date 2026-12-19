package hepl.faad.server.requetes;

public class RequeteLOGIN implements Requete {
    private String lastName;
    private String firstName;

    public RequeteLOGIN(String lastName, String firstName) {
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }
}
