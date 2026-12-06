package android.security.trickystore;

import static org.junit.Assert.assertThrows;

import androidx.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;

@RunWith(AndroidJUnit4.class)
public class TrickyStoreSignerTest {
    private static KeyPair makeKey(String algorithm) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(algorithm);
        if (algorithm.equals("EC")) {
            generator.initialize(new ECGenParameterSpec("secp256r1"));
        } else {
            generator.initialize(2048);
        }
        return generator.generateKeyPair();
    }

    private static void verify(KeyPair signing, KeyPair certificate, String algorithm)
            throws Exception {
        Method method = KeyBoxManager.class.getDeclaredMethod("verifyPrivateKey",
                PrivateKey.class, PublicKey.class, String.class);
        method.setAccessible(true);
        method.invoke(null, signing.getPrivate(), certificate.getPublic(), algorithm);
    }

    @Test
    public void matchingEcKeyIsAcceptedAndMismatchRejected() throws Exception {
        KeyPair first = makeKey("EC");
        verify(first, first, "EC");
        KeyPair second = makeKey("EC");
        assertThrows(InvocationTargetException.class, () -> verify(first, second, "EC"));
    }

    @Test
    public void importedEcPrivateKeyCanSign() throws Exception {
        KeyPair original = makeKey("EC");
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[] {'\n'})
                        .encodeToString(original.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";
        Method parser = KeyBoxManager.class.getDeclaredMethod("parsePrivateKey",
                String.class, String.class);
        parser.setAccessible(true);
        PrivateKey imported = (PrivateKey) parser.invoke(new KeyBoxManager(), pem, "EC");
        verify(new KeyPair(original.getPublic(), imported), original, "EC");
    }

    @Test
    public void matchingRsaKeyIsAcceptedAndMismatchRejected() throws Exception {
        KeyPair first = makeKey("RSA");
        verify(first, first, "RSA");
        KeyPair second = makeKey("RSA");
        assertThrows(InvocationTargetException.class, () -> verify(first, second, "RSA"));
    }
}
