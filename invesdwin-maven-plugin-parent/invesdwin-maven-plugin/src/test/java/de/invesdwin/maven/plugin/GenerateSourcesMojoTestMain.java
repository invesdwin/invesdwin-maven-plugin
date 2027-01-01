package de.invesdwin.maven.plugin;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.concurrent.NotThreadSafe;

import org.zeroturnaround.exec.ProcessExecutor;

import com.sun.tools.xjc.XJCFacade;

@NotThreadSafe
public final class GenerateSourcesMojoTestMain {

    private GenerateSourcesMojoTestMain() {
    }
    
    public static void main(final String[] args) throws Exception {
        
        final List<String> xjcArgs = new ArrayList<String>();
        xjcArgs.add("--help");
        callXjcFacade(xjcArgs);
    }
    
    private static void callXjcFacade(final List<String> args) throws Exception {
        final String javaExecutable = "java";
        final URLClassLoader classLoader = (URLClassLoader) Thread.currentThread().getContextClassLoader();
        final StringBuilder classpath = new StringBuilder();
        for (final URL url : classLoader.getURLs()) {
//          if (url.toString().toUpperCase().contains("XJC") || url.toString().toUpperCase().contains("JAXB")) {
            if (classpath.length() > 0) {
                classpath.append(File.pathSeparator);
            }
            classpath.append(new File(url.getFile()).getAbsolutePath());
//          }
        }
        final List<String> command = new ArrayList<String>();
        command.add(javaExecutable);
        command.add("-classpath");
        command.add(classpath.toString());
        command.add(XJCFacade.class.getName());
        command.addAll(args);
        new ProcessExecutor().command(command).destroyOnExit().exitValueNormal()
                .redirectOutput(System.out)
                .redirectError(System.err).execute();
    }

}
