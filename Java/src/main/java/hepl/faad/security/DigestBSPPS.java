package hepl.faad.security;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

public class DigestBSPPS {
    public static byte[] calculerDigest(int numeroClient, byte[] sel) throws NoSuchAlgorithmException, NoSuchProviderException {
        MessageDigest md = MessageDigest.getInstance("SHA-256", "BC");

        byte[] numero = ByteBuffer.allocate(4).putInt(numeroClient).array();

        md.update(numero);
        md.update(sel);

        return md.digest();
    }

    public static boolean verifierDigest(byte[] digestRecu, byte[] digestLocal) {
        return MessageDigest.isEqual(digestRecu, digestLocal);
    }
}
