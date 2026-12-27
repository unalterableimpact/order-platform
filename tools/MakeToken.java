import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class MakeToken {
    public static void main(String[] args) throws Exception {
        String secret = System.getenv("JWT_SECRET");
        String user = args.length > 0 ? args[0] : "cust-1";
        long expires = System.currentTimeMillis() / 1000 + 8 * 3600;

        String body = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8))
                + "." + encode(("{\"sub\":\"" + user + "\",\"exp\":" + expires + "}")
                        .getBytes(StandardCharsets.UTF_8));

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        System.out.println(body + "." + encode(mac.doFinal(body.getBytes(StandardCharsets.UTF_8))));
    }

    static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}