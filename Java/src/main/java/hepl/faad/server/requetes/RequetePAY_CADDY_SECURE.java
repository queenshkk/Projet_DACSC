package hepl.faad.server.requetes;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class RequetePAY_CADDY_SECURE implements Requete {
    private final Integer clientId;
    private final byte[] donneesCryptees;
    private final byte[] iv;
    private final byte[] signature;

    public RequetePAY_CADDY_SECURE(Integer clientId, byte[] donneesCryptees, byte[] iv, PrivateKey clePriveeClient) throws Exception {
        this.clientId = clientId;
        this.donneesCryptees = donneesCryptees;
        this.iv = iv;

        Signature s = Signature.getInstance("SHA256withRSA", "BC");
        s.initSign(clePriveeClient);

        s.update(clientId.toString().getBytes(StandardCharsets.UTF_8));
        s.update(donneesCryptees);
        s.update(iv);

        signature = s.sign();
    }

    public Integer getClientId() {
        return clientId;
    }

    public byte[] getDonneesCryptees() {
        return donneesCryptees;
    }

    public byte[] getIv() {
        return iv;
    }

    public boolean verifierSignature(PublicKey clePubliqueClient) throws Exception {

        Signature s = Signature.getInstance("SHA256withRSA", "BC");
        s.initVerify(clePubliqueClient);

        s.update(clientId.toString().getBytes(StandardCharsets.UTF_8));
        s.update(donneesCryptees);
        s.update(iv);

        return s.verify(signature);
    }
}
