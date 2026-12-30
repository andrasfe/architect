import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import javax.lang.model.element.*;
import javax.tools.*;

/**
 * Makes Java code harder to change without changing what it does: the positive control of change-cost.
 * Every parameter, local variable, private field and private method gets a name that says nothing, and every comment after the
 * package line goes. Args: source directory (rewritten in place).
 */
public final class Scramble {
    public static void main(String[] args) throws Exception {
        List<File> files = new ArrayList<>();
        try (var s = Files.walk(Paths.get(args[0]))) { s.filter(p -> p.toString().endsWith(".java") && !p.endsWith("package-info.java")).sorted().forEach(p -> files.add(p.toFile())); }
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fm = jc.getStandardFileManager(null, null, StandardCharsets.UTF_8);
        JavacTask task = (JavacTask) jc.getTask(null, fm, null, List.of("-proc:none", "-nowarn", "-Xlint:none"), null, fm.getJavaFileObjectsFromFiles(files));
        List<CompilationUnitTree> units = new ArrayList<>();
        for (CompilationUnitTree u : task.parse()) units.add(u);
        task.analyze();
        Trees trees = Trees.instance(task);
        SourcePositions at = trees.getSourcePositions();
        Map<Element, String> names = new HashMap<>();
        for (CompilationUnitTree u : units) {
            String text = u.getSourceFile().getCharContent(true).toString();
            TreeMap<Integer, String[]> edits = new TreeMap<>();                     // position -> old and new name
            new TreePathScanner<Void, Void>() {
                String name(Element e) {
                    if (e == null) return null;
                    boolean local = switch (e.getKind()) { case PARAMETER, LOCAL_VARIABLE, EXCEPTION_PARAMETER -> true; default -> false; };
                    boolean hidden = (e.getKind() == ElementKind.FIELD || e.getKind() == ElementKind.METHOD) && e.getModifiers().contains(Modifier.PRIVATE)
                        && !Set.of("serialVersionUID", "readObject", "writeObject", "readResolve").contains(e.getSimpleName().toString());
                    return local || hidden ? names.computeIfAbsent(e, x -> "q" + (names.size() + 1)) : null;
                }
                void put(long from, Element e) {
                    String n = name(e), old = n == null ? null : e.getSimpleName().toString();
                    if (n == null) return;
                    int i = (int) from;
                    while (!(text.startsWith(old, i) && !Character.isJavaIdentifierPart(text.charAt(i + old.length())) && !Character.isJavaIdentifierPart(text.charAt(i - 1)))) i++;
                    edits.put(i, new String[] {old, n});
                }
                Element here() { return trees.getElement(getCurrentPath()); }
                @Override public Void visitVariable(VariableTree t, Void v) { put(at.getEndPosition(u, t.getType()), here()); return super.visitVariable(t, v); }
                @Override public Void visitMethod(MethodTree t, Void v) { if (t.getReturnType() != null) put(at.getEndPosition(u, t.getReturnType()), here()); return super.visitMethod(t, v); }
                @Override public Void visitIdentifier(IdentifierTree t, Void v) { put(at.getStartPosition(u, t), here()); return super.visitIdentifier(t, v); }
                @Override public Void visitMemberSelect(MemberSelectTree t, Void v) { put(at.getEndPosition(u, t.getExpression()), here()); return super.visitMemberSelect(t, v); }
            }.scan(u, null);
            StringBuilder b = new StringBuilder();
            int from = (int) at.getStartPosition(u, u.getPackage());
            b.append(text, 0, from);
            for (int i = from; i < text.length(); ) {
                char c = text.charAt(i);
                String[] e = edits.get(i);
                if (e != null) { b.append(e[1]); i += e[0].length(); }
                else if (text.startsWith("//", i)) { while (i < text.length() && text.charAt(i) != '\n') i++; }
                else if (text.startsWith("/*", i)) { i = text.indexOf("*/", i) + 2; }
                else if (c == '"' || c == '\'') { int j = i + 1; while (text.charAt(j) != c) j += text.charAt(j) == '\\' ? 2 : 1; b.append(text, i, j + 1); i = j + 1; }
                else { b.append(c); i++; }
            }
            Files.writeString(Paths.get(u.getSourceFile().toUri()), b.toString().replaceAll("[ \t]+\n", "\n").replaceAll("\n{3,}", "\n\n"));
        }
        System.out.println(names.size() + " names replaced");
    }
}
