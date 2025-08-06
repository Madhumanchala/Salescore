package com.comunus.salesCore.utility;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESUtility {

    private static final String key = "MHKbcsdhI8098KjslMi01osPmjKnULkI"; // 32 bytes for AES-256

    private static final String initVector = "RandomInitVector"; // 16 bytes IV for AES

    public static String encrypt(String plainText) throws Exception {
        IvParameterSpec iv = new IvParameterSpec(initVector.getBytes("UTF-8"));
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
        byte[] encryptedTextBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encryptedTextBytes);
    }

    public static String decrypt(String encryptedText) throws Exception {
        IvParameterSpec iv = new IvParameterSpec(initVector.getBytes("UTF-8"));
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
        byte[] decryptedTextBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
        return new String(decryptedTextBytes, "UTF-8");
    }

    // Example usage
    public static void main(String[] args) {
        try {
            String plainText = "comunus@123";
            String encryptedText = AESUtility.encrypt(plainText);
            System.out.println("Encrypted Text: " + encryptedText);

           // String encryptedText = "NA0JSKFS+QM8bZ5mEAfdCg==";
            String decryptedText = AESUtility.decrypt(encryptedText);
            System.out.println("Decrypted:: Text: " + decryptedText);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
