package bus.reservation;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Random;

public class PasswordUtils {
    
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final Random RANDOM = new SecureRandom();
    
    public static String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            md.update(salt);
            
            byte[] hashedPassword = md.digest(password.getBytes());
            
            byte[] combined = new byte[salt.length + hashedPassword.length];
            System.arraycopy(salt, 0, combined, 0, salt.length);
            System.arraycopy(hashedPassword, 0, combined, salt.length, hashedPassword.length);
            
            return Base64.getEncoder().encodeToString(combined);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
    
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            byte[] combined = Base64.getDecoder().decode(storedHash);
            
            byte[] salt = new byte[16];
            byte[] hash = new byte[combined.length - 16];
            
            System.arraycopy(combined, 0, salt, 0, 16);
            System.arraycopy(combined, 16, hash, 0, combined.length - 16);
            
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            md.update(salt);
            byte[] computedHash = md.digest(password.getBytes());
            
            return MessageDigest.isEqual(hash, computedHash);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error verifying password", e);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    public static String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder sb = new StringBuilder(10);
        
        for (int i = 0; i < 10; i++) {
            int index = RANDOM.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }
        
        return sb.toString();
    }
    
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        
        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (specialChars.indexOf(c) >= 0) {
                hasSpecial = true;
            }
        }
        
        return hasUppercase && hasLowercase && hasDigit && hasSpecial;
    }
    
    public static int getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        
        int score = 0;
        
        if (password.length() >= 8) {
            score += 20;
        }
        if (password.length() >= 12) {
            score += 10;
        }
        
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        
        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (specialChars.indexOf(c) >= 0) {
                hasSpecial = true;
            }
        }
        
        if (hasUppercase) {
            score += 15;
        }
        if (hasLowercase) {
            score += 15;
        }
        if (hasDigit) {
            score += 15;
        }
        if (hasSpecial) {
            score += 25;
        }
        
        return Math.min(score, 100);
    }
    
    public static String getPasswordStrengthText(String password) {
        int strength = getPasswordStrength(password);
        
        if (strength < 30) {
            return "Weak";
        } else if (strength < 60) {
            return "Medium";
        } else if (strength < 80) {
            return "Good";
        } else {
            return "Strong";
        }
    }
    
    public static String getPasswordStrengthColor(String password) {
        int strength = getPasswordStrength(password);
        
        if (strength < 30) {
            return "#e74c3c";
        } else if (strength < 60) {
            return "#f39c12";
        } else if (strength < 80) {
            return "#3498db";
        } else {
            return "#27ae60";
        }
    }
    
    public static String simpleHash(String password) {
        return Integer.toHexString(password.hashCode());
    }
    
    public static String hexHash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    
    public static boolean verifyHexPassword(String password, String storedHexHash) {
        String computedHash = hexHash(password);
        return computedHash.equalsIgnoreCase(storedHexHash);
    }
}