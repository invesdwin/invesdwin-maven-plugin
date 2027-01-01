package de.invesdwin.maven.plugin.shade;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import javax.annotation.concurrent.NotThreadSafe;

import org.apache.maven.plugins.shade.relocation.Relocator;
import org.apache.maven.plugins.shade.resource.ResourceTransformer;
import org.codehaus.plexus.util.IOUtil;

import de.invesdwin.maven.plugin.shade.internal.ShadeWebFragmentConfigurationMerger;
import de.invesdwin.maven.plugin.shade.internal.TransformerResource;
import it.unimi.dsi.fastutil.io.FastByteArrayInputStream;

@NotThreadSafe
public class WebFragmentTransformer implements ResourceTransformer {

    private String resource;
    private List<TransformerResource> resources = new ArrayList<TransformerResource>();

    public WebFragmentTransformer() {
    }
    
    public WebFragmentTransformer(final String resource) {
        this.resource = resource;
    }
    
    public boolean canTransformResource(final String r) {
        if (resource != null && resource.equalsIgnoreCase(r)) {
            return true;
        }

        return false;
    }

    public void processResource(final String resource, final InputStream is, final List<Relocator> relocators) throws IOException {
        resources.add(new TransformerResource(resource, is));
    }

    public boolean hasTransformedResource() {
        return resources.size() > 0;
    }

    public void modifyOutputStream(final JarOutputStream jos) throws IOException {
        jos.putNextEntry(new JarEntry(resource));

        final String content = new ShadeWebFragmentConfigurationMerger(resources).getMergedContent();

        IOUtil.copy(new FastByteArrayInputStream(content.getBytes()), jos);
        resources.clear();
    }

}
