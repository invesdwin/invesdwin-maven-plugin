package de.invesdwin.maven.plugin.shade;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.regex.Pattern;

import javax.annotation.concurrent.NotThreadSafe;

import org.apache.maven.plugins.shade.relocation.Relocator;
import org.apache.maven.plugins.shade.resource.ResourceTransformer;
import org.codehaus.plexus.util.IOUtil;

import it.unimi.dsi.fastutil.io.FastByteArrayInputStream;
import it.unimi.dsi.fastutil.io.FastByteArrayOutputStream;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

/**
 * A resource processor that appends content for a resource, separated by a
 * newline.
 */
@NotThreadSafe
public class RegexAppendingTransformer implements ResourceTransformer {
    private String resource;
    private Pattern resourcePattern;

    private final Map<String, FastByteArrayOutputStream> resource_data = new Object2ObjectOpenHashMap<String, FastByteArrayOutputStream>();
    
    public RegexAppendingTransformer() {}
    
    public RegexAppendingTransformer(final String resource) {
        this.resource = resource;
    }
    
    public boolean canTransformResource(final String r) {
        if(resource == null) {
            return false;
        }
        if(resourcePattern == null) {
            resourcePattern = Pattern.compile(resource);
        }
        if (resourcePattern.matcher(r).matches()) {
            return true;
        }

        return false;
    }

    public void processResource(final String resource, final InputStream is, final List<Relocator> relocators) throws IOException {
        final FastByteArrayOutputStream data = resource_data.computeIfAbsent(resource,
                (key) -> new FastByteArrayOutputStream());
        IOUtil.copy(is, data);
        data.write('\n');
    }

    public boolean hasTransformedResource() {
        return !resource_data.isEmpty();
    }

    public void modifyOutputStream(final JarOutputStream jos) throws IOException {
        for (Entry<String, FastByteArrayOutputStream> e : resource_data.entrySet()) {
            final String resource = e.getKey();
            jos.putNextEntry(new JarEntry(resource));

            final FastByteArrayOutputStream data = e.getValue();
            IOUtil.copy(new FastByteArrayInputStream(data.toByteArray()), jos);
            data.reset();
        }
    }
}
