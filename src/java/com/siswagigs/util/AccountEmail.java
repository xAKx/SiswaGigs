package com.siswagigs.util;

import java.util.Locale;
import java.util.regex.Pattern;

public final class AccountEmail {
    private static final Pattern UITM_EMAIL = Pattern.compile(
            "[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
            + "@(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)*uitm\\.edu\\.my");

    private AccountEmail() {
    }

    public static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValid(String email) {
        return email.length() <= 100 && UITM_EMAIL.matcher(email).matches();
    }
}
