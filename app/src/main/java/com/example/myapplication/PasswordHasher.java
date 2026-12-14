package com.example.myapplication;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class PasswordHasher {

    public static byte[] generateSalt() {
        //salting allows even the same passwords to have different hashes for added security
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt); //modifies contents of existing salt array with random bits,
                                            //instantiating SecureRandom object in same line to do so
        return salt;
    }

    public static byte[] generateHash(String password, byte[] salt) throws NoSuchAlgorithmException {
        //android studio requires exception to be thrown in case hashing algorithm not supported on device
        //in reality, will be available on most devices, but just here to avoid an error
        MessageDigest md = MessageDigest.getInstance("SHA-256"); //using SHA256, well known hash algorithm
        md.update(salt); //adds a random input along with the user input for added security
        return md.digest(password.getBytes(StandardCharsets.UTF_8)); //supplies the password to the hashing algorithm, returns the hash
    }

    public static boolean verifyPassword(String password, byte[] salt, byte[] storedHash) throws NoSuchAlgorithmException {
        byte[] calculatedHash = generateHash(password, salt);
        return MessageDigest.isEqual(calculatedHash, storedHash);
        //returns true or false if the hash stored for a user is the same as the calculated hash on login
        //uses MessageDigest rather than normal .isEqual because need to compare individual bytes
    }
}
