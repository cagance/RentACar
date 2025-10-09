package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordHashing {
    private PasswordHashing() {
    }

    public static String hash(String password)  {
        MessageDigest digest = null;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            System.out.println("Şifre hashlenemedi!");
        }

        byte[] encodedPass = digest.digest(password.getBytes());

        StringBuilder newPassword = new StringBuilder();

        for (byte b : encodedPass){
            String hex = Integer.toHexString(0xff & b);
            if (hex.length()==1){
                newPassword.append('0');
            }
            newPassword.append(hex);
        }
        return newPassword.toString();
    }
}
