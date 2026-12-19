package hepl.faad.server.requetes;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class RequeteCANCEL_CADDY_SECURE implements Requete{
    private final Integer clientId;
    private final byte[] signature;

    public RequeteCANCEL_CADDY_SECURE(Integer clientId, PrivateKey clePriveeClient) throws Exception {
        this.clientId = clientId;

        Signature s = Signature.getInstance("SHA256withRSA", "BC");
        s.initSign(clePriveeClient);
        s.update(clientId.toString().getBytes("UTF-8"));

        signature = s.sign();
    }

    public Integer getClientId() {
        return clientId;
    }

    public boolean verifierSignature(PublicKey clePubliqueClient) throws Exception {
        Signature s = Signature.getInstance("SHA256withRSA", "BC");
        s.initVerify(clePubliqueClient);
        s.update(clientId.toString().getBytes("UTF-8"));

        return s.verify(signature);
    }
}
