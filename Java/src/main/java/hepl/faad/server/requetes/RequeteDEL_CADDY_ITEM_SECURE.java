package hepl.faad.server.requetes;

public class RequeteDEL_CADDY_ITEM_SECURE implements Requete{
    private byte[] donneesCryptees;
    private byte[] iv;

    public RequeteDEL_CADDY_ITEM_SECURE(byte[] donneesCryptees, byte[] iv) {
        this.donneesCryptees = donneesCryptees;
        this.iv = iv;
    }

    public byte[] getDonneesCryptees() {
        return donneesCryptees;
    }

    public byte[] getIv() {
        return iv;
    }
}
