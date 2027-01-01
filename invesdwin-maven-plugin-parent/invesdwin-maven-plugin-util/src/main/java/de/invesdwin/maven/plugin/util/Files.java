package de.invesdwin.maven.plugin.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;

import javax.annotation.concurrent.Immutable;

@Immutable
public final class Files {

    private Files() {}

    public static String readFileToString(final File file, final Charset charset) throws IOException {
        final StringBuilder sb = new StringBuilder();
        final char[] buffer = new char[4096];
        final Reader reader = new InputStreamReader(new FileInputStream(file), charset);
        try {
            int read;
            while ((read = reader.read(buffer)) >= 0) {
                sb.append(buffer, 0, read);
            }
        } finally {
            reader.close();
        }
        return sb.toString();
    }

    public static void writeStringToFile(final File file, final String data, final Charset charset)
            throws IOException {
        final Writer writer = new OutputStreamWriter(new FileOutputStream(file), charset);
        try {
            writer.write(data);
        } finally {
            writer.close();
        }
    }

    public static void forceMkdir(final File directory) throws IOException {
        if (directory.exists()) {
            if (!directory.isDirectory()) {
                throw new IOException("Cannot create directory: " + directory);
            }
            return;
        }
        if (!directory.mkdirs()) {
            throw new IOException("Cannot create directory: " + directory);
        }
    }

}
