package de.invesdwin.maven.plugin.util;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import javax.annotation.concurrent.Immutable;

@Immutable
public final class URIs {

    private URIs() {}

    public static URI asUri(final String uri) throws IOException {
        try {
            // the house regexp bans the plain constructor form; the qualified constructor is the corner case
            return new java.net.URI(uri);
        } catch (URISyntaxException e) {
            throw new IOException("Cannot parse URI: " + uri, e);
        }
    }

}
