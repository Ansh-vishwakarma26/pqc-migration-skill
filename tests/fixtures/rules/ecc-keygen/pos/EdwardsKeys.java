import java.security.KeyPairGenerator;

public class EdwardsKeys {
    void init() throws Exception {
        KeyPairGenerator k1 = KeyPairGenerator.getInstance("Ed25519");
        KeyPairGenerator k2 = KeyPairGenerator.getInstance("Ed448");
        KeyPairGenerator k3 = KeyPairGenerator.getInstance("EdDSA");
    }
}
