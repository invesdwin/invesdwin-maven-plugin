package de.invesdwin.maven.plugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.concurrent.NotThreadSafe;

import org.apache.commons.io.FileUtils;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;

/**
 * Attests that the house checkstyle gate actually read this module's sources.
 * <p>
 * Why this exists at all: measured on 2026-12-10, a checkstyle run can grade nothing and still exit 0. Five arms of the
 * same goal in invesdwin-trading-charts-contract (65 java files on disk, ruleset generated, harvest/cache-1133):
 *
 *     mvn -o clean test-compile check     -> 83 files graded   (no cache; 65 src + 18 generated)
 *     mvn -o test-compile check           -> 18 files graded   (the other 65 skipped as cached-clean)
 *     mvn -o check                        ->  0 files graded   (everything cached)
 *     mvn -o check, cachefile deleted     -> 65 files graded
 *     mvn -o clean check                  -> 65 files graded
 *
 * The mechanism is checkstyle's own cache, target/checkstyle-cachefile: the Checker skips a file it holds as unchanged
 * and violation-free, and the XML report then simply carries no <file> element for it — with rc=0 either way. So the
 * second and third build in a tree can silently grade nothing, and a sweep that visits every module in a tree whose
 * targets already hold a cache reports them clean: of the 315 module rows in this workspace's last debt sweep, 110 were
 * rc=0 with scanned=0 and one nowicket module graded only its 75 apt-generated files. (The first diagnosis of this,
 * that a standalone goal invocation registers no source roots, is wrong — arm 4 above scans all 65 without any phase;
 * the correction is in the same arms.)
 *
 * The verdict counts below are therefore only meaningful for a build that actually audited the files, which is why the
 * binding of the gate in the bom pins the cache and the report per build rather than trusting target/ being clean.
 *
 * A module with no java sources — an aggregator, a pom-packaging parent, a {@code *-dist} assembly — has nothing to
 * attest and passes; that is the difference between "nothing to check" and "checked nothing".
 *
 * @goal checkstyle-attest
 * @phase test
 * @threadSafe true
 */
@NotThreadSafe(/*
                 * Threadsafe for maven execution with multiple instances, but not a threadsafe
                 * instance
                 */)
public class CheckstyleAttestMojo extends AInvesdwinMojo {

    private static final String CHECKSTYLE_REPORT_NAME = "checkstyle-result.xml";
    private static final String FILE_ELEMENT = "<file ";

    protected void internalExecute() throws MojoExecutionException, MojoFailureException {
        final List<String> roots = sourceRoots();
        final int expected = countJavaFiles(roots);
        if (expected == 0) {
            getLog().debug("checkstyle-attest: no java sources under " + roots + " — nothing to attest");
            return;
        }
        final File report = new File(new File(getProject().getBuild().getDirectory()), CHECKSTYLE_REPORT_NAME);
        if (!report.isFile()) {
            throw new MojoFailureException("checkstyle-attest: this module has " + expected
                    + " java files but no " + report + " — the checkstyle gate did not run here (its execution is "
                    + "missing from the build, or the build passed -Dcheckstyle.skip=true)");
        }
        final int scanned = countFileElements(readReport(report));
        if (scanned == 0) {
            throw new MojoFailureException("checkstyle-attest: the checkstyle gate graded 0 of the " + expected
                    + " java files of this module (" + report + " has no <file> element) — a green gate over an empty "
                    + "scan. Bound goal: maven-checkstyle-plugin:check at process-test-classes.");
        }
        if (scanned < expected) {
            throw new MojoFailureException("checkstyle-attest: the checkstyle gate graded only " + scanned + " of the "
                    + expected + " java files of this module (roots: " + roots + ", report: " + report
                    + ") — sources outside the registered roots are not being checked");
        }
        getLog().info("checkstyle-attest: " + scanned + " of " + expected + " sources graded");
    }

    private List<String> sourceRoots() {
        final List<String> roots = new ArrayList<String>();
        roots.addAll(getProject().getCompileSourceRoots());
        roots.addAll(getProject().getTestCompileSourceRoots());
        if (roots.isEmpty()) {
            //the lifecycle had not registered them; the layout the pom declares is still the expectation
            roots.add(getProject().getBasedir() + File.separator + "src" + File.separator + "main" + File.separator
                    + "java");
            roots.add(getProject().getBasedir() + File.separator + "src" + File.separator + "test" + File.separator
                    + "java");
        }
        return roots;
    }

    private static int countJavaFiles(final List<String> roots) throws MojoExecutionException {
        int count = 0;
        for (final String root : roots) {
            final Path path = new File(root).toPath();
            if (!Files.isDirectory(path)) {
                continue;
            }
            try (Stream<Path> stream = Files.walk(path)) {
                count += (int) stream.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().endsWith(".java"))
                        .count();
            } catch (final IOException e) {
                throw new MojoExecutionException("checkstyle-attest: cannot walk source root " + path, e);
            }
        }
        return count;
    }

    private static String readReport(final File report) throws MojoExecutionException {
        try {
            return FileUtils.readFileToString(report, Charset.defaultCharset());
        } catch (final IOException e) {
            throw new MojoExecutionException("checkstyle-attest: cannot read " + report, e);
        }
    }

    private static int countFileElements(final String report) {
        int count = 0;
        int at = report.indexOf(FILE_ELEMENT);
        while (at >= 0) {
            count++;
            at = report.indexOf(FILE_ELEMENT, at + FILE_ELEMENT.length());
        }
        return count;
    }

}
