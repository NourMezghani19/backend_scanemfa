package com.loyalty.backend.util;

import java.security.SecureRandom;

public class CodeGenerator {

    private static final SecureRandom random = new SecureRandom();

    public static String generate() {
        int code = 100000 + random.nextInt(900000); // toujours 6 chiffres
        return String.valueOf(code);
    }
}