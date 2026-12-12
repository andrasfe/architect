import com.sun.source.tree.*;
import com.sun.source.util.*;

import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * The methods of a Java file that contain given lines (architect's treecheck.py, DESIGN.md
 * §17.21): parses the file with the JDK's own compiler API (no attribution) and prints, for
 * every method of a top-level class whose span holds one of the lines, its name, the offsets of
 * its declaration in UTF-16 units (from its modifiers, annotations included, to its closing
 * brace) and whether it is a test (public, void, no parameters, and named test... or annotated
 * Test): name TAB start TAB end TAB test|other.
 *
 * args: the file, then the line numbers.
 */
public final class Members {
    public static void main(String[] args) throws Exception {
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fm = jc.getStandardFileManager(null, null, StandardCharsets.UTF_8);
        JavacTask task = (JavacTask) jc.getTask(null, fm, d -> { }, Arrays.asList("-proc:none"), null,
                fm.getJavaFileObjects(new File(args[0])));
        Set<Long> lines = new TreeSet<>();
        for (int i = 1; i < args.length; i++) lines.add(Long.parseLong(args[i]));
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        for (CompilationUnitTree cu : task.parse()) {
            LineMap lm = cu.getLineMap();
            for (Tree t : cu.getTypeDecls()) {
                if (!(t instanceof ClassTree)) continue;
                for (Tree m : ((ClassTree) t).getMembers()) {
                    if (!(m instanceof MethodTree)) continue;
                    long s = pos.getStartPosition(cu, m), e = pos.getEndPosition(cu, m);
                    long a = lm.getLineNumber(s), b = lm.getLineNumber(e);
                    for (long l : lines) {
                        if (l >= a && l <= b) {
                            MethodTree mt = (MethodTree) m;
                            boolean test = mt.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.PUBLIC)
                                    && mt.getParameters().isEmpty() && mt.getReturnType() != null
                                    && mt.getReturnType().toString().equals("void")
                                    && (mt.getName().toString().startsWith("test")
                                        || mt.getModifiers().getAnnotations().stream().anyMatch(an ->
                                               an.getAnnotationType().toString().matches("(org\\.junit\\.)?Test")));
                            System.out.println(mt.getName() + "\t" + s + "\t" + e + "\t" + (test ? "test" : "other"));
                            break;
                        }
                    }
                }
            }
        }
    }
}
