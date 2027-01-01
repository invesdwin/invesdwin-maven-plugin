package de.invesdwin.maven.plugin.util;

import javax.annotation.concurrent.Immutable;

@Immutable
public final class Strings {

    private Strings() {}

    public static boolean isBlank(final CharSequence cs) {
        final int length = cs == null ? 0 : cs.length();
        if (length == 0) {
            return true;
        }
        for (int i = 0; i < length; i++) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

}
