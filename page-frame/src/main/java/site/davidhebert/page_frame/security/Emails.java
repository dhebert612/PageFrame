package site.davidhebert.page_frame.security;

import java.util.Locale;

/** Emails are compared case-insensitively: "David@X.com" and "david@x.com" are the same account. */
public final class Emails {
    private Emails() {}

    public static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
