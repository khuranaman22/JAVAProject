package ATM;

import java.util.Random;

public class OtpService {

    private static String currentOtp = "";
    private static long otpExpiry = 0;

    public static String generateOtp() {

        Random random = new Random();

        currentOtp = String.format(
                "%06d",
                100000 + random.nextInt(900000)
        );

        otpExpiry = System.currentTimeMillis() + (5 * 60 * 1000);

        return currentOtp;
    }

    public static String verifyOtp(String enteredOtp) {

        if (currentOtp.isEmpty()) {
            return "NO_OTP";
        }

        if (System.currentTimeMillis() > otpExpiry) {
            return "EXPIRED";
        }

        if (currentOtp.equals(enteredOtp)) {
            return "SUCCESS";
        }

        return "INVALID";
    }

    public static void clearOtp() {
        currentOtp = "";
        otpExpiry = 0;
    }
}