package org.delcom.ifs25021springbootlaundry.framework.auth;

import org.springframework.security.crypto.bcrypt.BCrypt;

public final class PasswordHasher {
    private PasswordHasher() { }
    public static String hash(String raw) { return BCrypt.hashpw(raw, BCrypt.gensalt()); }
    public static boolean cocok(String raw, String hash) { return BCrypt.checkpw(raw, hash); }
}
