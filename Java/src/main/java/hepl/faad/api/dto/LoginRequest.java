package hepl.faad.api.dto;

public class LoginRequest {
    private String lastName;
    private String firstName;
    private Integer clientNumber;

    public String getLastName()
    {
        return lastName;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public Integer getClientNumber()
    {
        return clientNumber;
    }
}
