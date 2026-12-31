package org.apache.commons.cli;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.MalformedURLException;

import org.junit.Test;

public class ConversionCauseTest {

    private static final String UNKNOWN_CLASS = "no.such.pkg.NoSuchClass";

    private interface Conversion {
        Object run() throws ParseException;
    }

    private static void assertCause(Class<? extends Throwable> expected, Conversion conversion) {
        Object result;
        try {
            result = conversion.run();
        } catch (ParseException e) {
            assertTrue("cause is " + e.getCause(), expected.isInstance(e.getCause()));
            return;
        }
        fail("no ParseException, but the result " + result);
    }

    @Test
    public void malformedNumber() {
        assertCause(NumberFormatException.class, () -> TypeHandler.createNumber("12x"));
    }

    @Test
    public void unknownClass() {
        assertCause(ClassNotFoundException.class, () -> TypeHandler.createClass(UNKNOWN_CLASS));
    }

    @Test
    public void objectOfUnknownClass() {
        assertCause(ClassNotFoundException.class, () -> TypeHandler.createObject(UNKNOWN_CLASS));
    }

    @Test
    public void objectOfAbstractClass() {
        assertCause(InstantiationException.class, () -> TypeHandler.createObject("java.lang.Number"));
    }

    @Test
    public void malformedUrl() {
        assertCause(MalformedURLException.class, () -> TypeHandler.createURL("no-protocol"));
    }

    @Test
    public void valueFromCommandLine() throws Exception {
        Options options = new Options();
        options.addOption(Option.builder("n").hasArg().type(Number.class).build());
        CommandLine line = new DefaultParser().parse(options, new String[] {"-n", "12x"});

        assertCause(NumberFormatException.class, () -> line.getParsedOptionValue("n"));
    }
}
