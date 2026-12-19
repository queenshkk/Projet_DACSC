package hepl.faad.server.reponses;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class ReponseCANCEL_CADDY_SECURE implements Reponse{
    private final boolean valide;
    private final byte[] hmac;

    public ReponseCANCEL_CADDY_SECURE(boolean valide, SecretKey cleSession) throws Exception {
        this.valide = valide;

        Mac mac = Mac.getInstance("HmacSHA256", "BC");
        mac.init(cleSession);
        hmac = mac.doFinal(Boolean.toString(valide).getBytes(StandardCharsets.UTF_8));
    }

    public boolean isValide() {
        return valide;
    }

    public boolean verifierHMAC(SecretKey cleSession) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256", "BC");
        mac.init(cleSession);

        byte[] hmacCalcule = mac.doFinal(Boolean.toString(valide).getBytes(StandardCharsets.UTF_8));

        return MessageDigest.isEqual(hmac, hmacCalcule);
    }
}
