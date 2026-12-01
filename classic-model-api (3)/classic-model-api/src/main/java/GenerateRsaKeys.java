import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

public class GenerateRsaKeys {

    public static void main(String[] args) throws Exception {

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        String privateKey = Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPrivate().getEncoded());

        String publicKey = Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPublic().getEncoded());

        Files.writeString(
                Path.of("private.pem"),
                "-----BEGIN PRIVATE KEY-----\n" +
                        privateKey +
                        "\n-----END PRIVATE KEY-----"
        );

        Files.writeString(
                Path.of("public.pem"),
                "-----BEGIN PUBLIC KEY-----\n" +
                        publicKey +
                        "\n-----END PUBLIC KEY-----"
        );

        System.out.println("Generate RSA Keys Successfully!");
    }
}