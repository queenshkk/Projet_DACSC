package hepl.faad.server.requetes;

public class RequeteDIGEST implements Requete {
    private byte[] digest;

    public RequeteDIGEST(byte[] digest) {
        this.digest = digest;
    }

    public byte[] getDigest() {
        return digest;
    }
}
