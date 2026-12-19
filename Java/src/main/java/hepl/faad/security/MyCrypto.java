package hepl.faad.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.PrivateKey;
import java.security.PublicKey;

public class MyCrypto {
    public static byte[] CryptAsymRSA(PublicKey cle, byte[] data) throws Exception {
        Cipher chiffrement = Cipher.getInstance("RSA/ECB/PKCS1Padding", "BC");

        chiffrement.init(Cipher.ENCRYPT_MODE, cle);

        return chiffrement.doFinal(data);
    }

    public static byte[] DecryptAsymRSA(PrivateKey cle, byte[] data) throws Exception {
        Cipher dechiffrement = Cipher.getInstance("RSA/ECB/PKCS1Padding", "BC");

        dechiffrement.init(Cipher.DECRYPT_MODE, cle);

        return dechiffrement.doFinal(data);
    }


    public static byte[] CryptSymAES(SecretKey cle, byte[] data, byte[] iv) throws Exception {
        Cipher chiffrement = Cipher.getInstance("AES/CBC/PKCS5Padding", "BC");

        chiffrement.init(Cipher.ENCRYPT_MODE, cle, new IvParameterSpec(iv));

        return chiffrement.doFinal(data);
    }

    public static byte[] DecryptSymAES(SecretKey cle, byte[] data, byte[] iv) throws Exception {

        Cipher dechiffrement = Cipher.getInstance("AES/CBC/PKCS5Padding", "BC");

        dechiffrement.init(Cipher.DECRYPT_MODE, cle, new IvParameterSpec(iv));

        return dechiffrement.doFinal(data);
    }

}
