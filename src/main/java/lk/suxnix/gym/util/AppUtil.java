package lk.suxnix.gym.util;

import com.google.gson.Gson;

import java.security.SecureRandom;

public class AppUtil {
    public static final Gson GSON = new Gson();
    private static final SecureRandom SECURE_SecureRandom = new SecureRandom();
    public static final int DEFAULT_SELECTOR_VALUE = 0;
    public static final String MAIN_APP_CURRENCY = "LKR";
    public static final String APP_COUNTRY = "Sri Lanka";

    public static String generateCode() {
        int randomNumber = SECURE_SecureRandom.nextInt(1_000_000);
        return String.format("%4d", randomNumber);
    }
}
