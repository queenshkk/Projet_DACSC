package hepl.faad.server.reponses;

public class ReponseSEL implements Reponse{
    private byte[] sel;

    public ReponseSEL(byte[] sel) {
        this.sel = sel;
    }

    public byte[] getSel() {
        return sel;
    }
}
