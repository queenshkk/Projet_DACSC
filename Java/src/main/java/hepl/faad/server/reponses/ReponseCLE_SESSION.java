package hepl.faad.server.reponses;

public class ReponseCLE_SESSION implements Reponse{
    private final boolean valide;

    public ReponseCLE_SESSION(boolean valide) {
        this.valide = valide;
    }

    public boolean isValide() {
        return valide;
    }
}
