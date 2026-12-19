package hepl.faad.server.requetes;

public class RequeteCLE_SESSION implements Requete {
    private byte[] cleSessionCryptee;

    public RequeteCLE_SESSION(byte[] cleSessionCryptee) {
        this.cleSessionCryptee = cleSessionCryptee;
    }

    public byte[] getCleSessionCryptee() {
        return cleSessionCryptee;
    }
}
