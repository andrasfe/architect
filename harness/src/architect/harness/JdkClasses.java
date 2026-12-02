package architect.harness;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Prints those class names (one per line on stdin) that the JDK's own class loaders define. */
public final class JdkClasses {
    public static void main(String[] a) throws Exception {
        ClassLoader platform = ClassLoader.getPlatformClassLoader();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            try {
                Class<?> c = Class.forName(line, false, platform);
                ClassLoader l = c.getClassLoader();
                if (l == null || l == platform) System.out.println(line);
            } catch (ClassNotFoundException | LinkageError e) {
                // not a JDK class
            }
        }
    }
}
