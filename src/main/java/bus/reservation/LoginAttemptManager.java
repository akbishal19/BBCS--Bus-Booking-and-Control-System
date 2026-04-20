package bus.reservation;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class LoginAttemptManager {
    
    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 15;
    private Map<String, LoginAttempt> attemptMap = new HashMap<>();
    
    private static class LoginAttempt {
        int attempts;
        LocalDateTime lockUntil;
        
        LoginAttempt() {
            this.attempts = 1;
            this.lockUntil = null;
        }
        
        void incrementAttempts() { this.attempts++; }
        
        void lock() { this.lockUntil = LocalDateTime.now().plusMinutes(LOCK_TIME_MINUTES); }
        
        boolean isLocked() {
            if (lockUntil != null) {
                if (LocalDateTime.now().isBefore(lockUntil)) return true;
                else { this.attempts = 0; this.lockUntil = null; }
            }
            return false;
        }
        
        int getRemainingAttempts() { return Math.max(0, MAX_ATTEMPTS - attempts); }
        
        long getRemainingLockMinutes() {
            if (lockUntil == null || LocalDateTime.now().isAfter(lockUntil)) return 0;
            return java.time.Duration.between(LocalDateTime.now(), lockUntil).toMinutes();
        }
    }
    
    public boolean isLocked(String username) {
        LoginAttempt attempt = attemptMap.get(username);
        return attempt != null && attempt.isLocked();
    }
    
    public void recordFailedAttempt(String username) {
        LoginAttempt attempt = attemptMap.get(username);
        if (attempt == null) {
            attempt = new LoginAttempt();
            attemptMap.put(username, attempt);
        } else {
            attempt.incrementAttempts();
            if (attempt.attempts >= MAX_ATTEMPTS) attempt.lock();
        }
    }
    
    public void resetAttempts(String username) { attemptMap.remove(username); }
    
    public int getRemainingAttempts(String username) {
        LoginAttempt attempt = attemptMap.get(username);
        return (attempt == null) ? MAX_ATTEMPTS : attempt.getRemainingAttempts();
    }
    
    public long getRemainingLockMinutes(String username) {
        LoginAttempt attempt = attemptMap.get(username);
        return (attempt == null) ? 0 : attempt.getRemainingLockMinutes();
    }
}
