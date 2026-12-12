import com.sun.source.tree.*;
import com.sun.source.util.*;

import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * The methods of a Java file that contain given lines (architect's treecheck.py, DESIGN.md
 * §17.21): parses the file with the JDK's own compiler API (no attribution) and prints, for
 * every method of a top-level class whose span holds one of the lines, its name and the
 * character offsets of its declaration (Javadoc and annotations included): name TAB start TAB end.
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
                            System.out.println(((MethodTree) m).getName() + "\t" + s + "\t" + e);
                            break;
                        }
                    }
                }
            }
        }
    }
}
