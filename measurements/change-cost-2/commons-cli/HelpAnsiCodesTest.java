package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.Test;

/**
 * Every test prints an input with colour codes while the setting is on, removes the codes
 * from the output, and compares the rest with what a formatter without the setting prints
 * for the same input without codes. Wrapping is tried at several widths, so that lines end
 * before, inside and after the coloured parts.
 */
public class HelpAnsiCodesTest {

    private static final String RED = "\u001B[31m";
    private static final String BOLD_GREEN = "\u001B[1;32m";
    private static final String LONG_CODE = "\u001B[1;4;38;5;196m";
    private static final String RESET = "\u001B[0m";

    private static final String COLOURED_TEXT = "Reads the " + RED + "named" + RESET + " file and "
            + BOLD_GREEN + "writes all of its lines" + RESET + " to the " + RED + "standard" + RESET
            + " output in the " + LONG_CODE + "order" + RESET + " in which they were found";

    private interface Printing {
        void print(HelpFormatter formatter, PrintWriter out);
    }

    private static String withoutCodes(String text) {
        return text.replaceAll("\u001B\\[[0-9;]*m", "");
    }

    private static String print(boolean ignoreCodes, Printing printing) {
        HelpFormatter formatter = new HelpFormatter();
        if (ignoreCodes) {
            formatter.setIgnoreAnsiCodes(true);
        }
        StringWriter text = new StringWriter();
        PrintWriter out = new PrintWriter(text);
        printing.print(formatter, out);
        out.flush();
        return text.toString();
    }

    private static void assertSamePrint(String message, Printing plain, Printing coloured) {
        assertEquals(message, print(false, plain), withoutCodes(print(true, coloured)));
    }

    private static Options describedOption(String description) {
        return new Options().addOption(new Option("f", "file", false, description));
    }

    private static Option withArgName(String opt, String longOpt, String argName, String description) {
        return Option.builder(opt).longOpt(longOpt).hasArg().argName(argName).desc(description).build();
    }

    @Test
    public void descriptionWrap() {
        Options plain = describedOption(withoutCodes(COLOURED_TEXT));
        Options coloured = describedOption(COLOURED_TEXT);

        for (int i = 35; i <= 60; i++) {
            int width = i;
            assertSamePrint("width " + width,
                    (formatter, out) -> formatter.printOptions(out, width, plain, 1, 3),
                    (formatter, out) -> formatter.printOptions(out, width, coloured, 1, 3));
        }
    }

    @Test
    public void headerWrap() {
        String plain = withoutCodes(COLOURED_TEXT);
        Options options = describedOption("a file");

        for (int i = 30; i <= 60; i++) {
            int width = i;
            assertSamePrint("width " + width,
                    (formatter, out) -> formatter.printHelp(out, width, "app", plain, options, 1, 3, null),
                    (formatter, out) -> formatter.printHelp(out, width, "app", COLOURED_TEXT, options, 1, 3, null));
        }
    }

    @Test
    public void footerWrap() {
        String plain = withoutCodes(COLOURED_TEXT);
        Options options = describedOption("a file");

        for (int i = 30; i <= 60; i++) {
            int width = i;
            assertSamePrint("width " + width,
                    (formatter, out) -> formatter.printHelp(out, width, "app", null, options, 1, 3, plain),
                    (formatter, out) -> formatter.printHelp(out, width, "app", null, options, 1, 3, COLOURED_TEXT));
        }
    }

    @Test
    public void syntaxWrap() {
        String coloured = BOLD_GREEN + "myapp" + RESET + " [options] " + RED + "source" + RESET + " "
                + RED + "target" + RESET + " [more targets] " + LONG_CODE + "and yet more" + RESET + " targets";
        String plain = withoutCodes(coloured);

        for (int i = 30; i <= 60; i++) {
            int width = i;
            assertSamePrint("width " + width,
                    (formatter, out) -> formatter.printUsage(out, width, plain),
                    (formatter, out) -> formatter.printUsage(out, width, coloured));
        }
    }

    @Test
    public void columnAlignment() {
        // the codes are once in the shorter and once in the longer of the two names
        String[][] argNames = {
            {RED + "FILE" + RESET, "DIRECTORY"},
            {"FILE", RED + "DIRECTORY" + RESET},
        };
        for (String[] names : argNames) {
            Options plain = new Options();
            plain.addOption(withArgName("f", "from", withoutCodes(names[0]), "what to read"));
            plain.addOption(withArgName("t", "to", withoutCodes(names[1]), "where to write"));
            Options coloured = new Options();
            coloured.addOption(withArgName("f", "from", names[0], "what to read"));
            coloured.addOption(withArgName("t", "to", names[1], "where to write"));

            // wide enough for every line, so that nothing is wrapped
            assertSamePrint("codes in the " + (names[0].startsWith(RED) ? "shorter" : "longer") + " name",
                    (formatter, out) -> formatter.printOptions(out, 200, plain, 1, 3),
                    (formatter, out) -> formatter.printOptions(out, 200, coloured, 1, 3));
        }
    }

    @Test
    public void generatedUsageWrap() {
        String[][] definitions = {
            {"d", "dir", RED + "DIRECTORY" + RESET},
            {"f", "file", BOLD_GREEN + "FILE" + RESET},
            {"n", "number", LONG_CODE + "COUNT" + RESET},
            {"o", "output", RED + "TARGET" + RESET},
        };
        Options plain = new Options();
        Options coloured = new Options();
        for (String[] definition : definitions) {
            plain.addOption(withArgName(definition[0], definition[1], withoutCodes(definition[2]), "text"));
            coloured.addOption(withArgName(definition[0], definition[1], definition[2], "text"));
        }

        for (int i = 30; i <= 55; i++) {
            int width = i;
            assertSamePrint("width " + width,
                    (formatter, out) -> formatter.printUsage(out, width, "myapp", plain),
                    (formatter, out) -> formatter.printUsage(out, width, "myapp", coloured));
        }
    }

    @Test
    public void wordLongerThanLine() {
        String coloured = RED + "abcdefghijklm" + BOLD_GREEN + "nopqrstuvwxyz0123456789"
                + LONG_CODE + "ABCDEFGHIJKLMNOPQRSTUVWXYZ" + RESET;
        String plain = withoutCodes(coloured);

        for (int i = 8; i <= 40; i++) {
            int width = i;
            assertSamePrint("width " + width,
                    (formatter, out) -> formatter.printWrapped(out, width, plain),
                    (formatter, out) -> formatter.printWrapped(out, width, coloured));

            String output = print(true, (formatter, out) -> formatter.printWrapped(out, width, coloured));
            for (String code : new String[] {RED, BOLD_GREEN, LONG_CODE, RESET}) {
                assertTrue("width " + width + ", code " + code.substring(1), output.contains(code));
            }
        }
    }
}
