/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.csv;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses CSV files according to the specified format.
 *
 * Because CSV appears in many different dialects, the parser supports many formats by allowing the
 * specification of a {@link CSVFormat}.
 *
 * The parser works record wise. It is not possible to go back, once a record has been parsed from the input stream.
 *
 * <h2>Creating instances</h2>
 * <p>
 * There are several static factory methods that can be used to create instances for various types of resources:
 * </p>
 * <ul>
 *     <li>{@link #parse(java.io.File, Charset, CSVFormat)}</li>
 *     <li>{@link #parse(String, CSVFormat)}</li>
 *     <li>{@link #parse(java.net.URL, java.nio.charset.Charset, CSVFormat)}</li>
 * </ul>
 * <p>
 * Alternatively parsers can also be created by passing a {@link Reader} directly to a constructor.
 *
 * For those who like fluent APIs, parsers can be created using {@link CSVFormat#parse(java.io.Reader)} as a shortcut:
 * </p>
 * <pre>
 * for(CSVRecord record : CSVFormat.EXCEL.parse(in)) {
 *     ...
 * }
 * </pre>
 *
 * <h2>Parsing record wise</h2>
 * <p>
 * To parse a CSV input from a file, you write:
 * </p>
 *
 * <pre>
 * File csvData = new File(&quot;/path/to/csv&quot;);
 * CSVParser parser = CSVParser.parse(csvData, StandardCharsets.UTF_8, CSVFormat.RFC4180);
 * for (CSVRecord csvRecord : parser) {
 *     ...
 * }
 * </pre>
 *
 * <p>
 * This will read the parse the contents of the file using the
 * <a href="http://tools.ietf.org/html/rfc4180" target="_blank">RFC 4180</a> format.
 * </p>
 *
 * <p>
 * To parse CSV input in a format like Excel, you write:
 * </p>
 *
 * <pre>
 * CSVParser parser = CSVParser.parse(csvData, StandardCharsets.UTF_8, CSVFormat.EXCEL);
 * for (CSVRecord csvRecord : parser) {
 *     ...
 * }
 * </pre>
 *
 * <p>
 * If the predefined formats don't match the format at hands, custom formats can be defined. More information about
 * customising CSVFormats is available in {@link CSVFormat CSVFormat JavaDoc}.
 * </p>
 *
 * <h2>Parsing into memory</h2>
 * <p>
 * If parsing record wise is not desired, the contents of the input can be read completely into memory.
 * </p>
 *
 * <pre>
 * Reader in = new StringReader(&quot;a;b\nc;d&quot;);
 * CSVParser parser = new CSVParser(in, CSVFormat.EXCEL);
 * List&lt;CSVRecord&gt; list = parser.getRecords();
 * </pre>
 *
 * <p>
 * There are two constraints that have to be kept in mind:
 * </p>
 *
 * <ol>
 *     <li>Parsing into memory starts at the current position of the parser. If you have already parsed records from
 *     the input, those records will not end up in the in memory representation of your CSV data.</li>
 *     <li>Parsing into memory may consume a lot of system resources depending on the input. For example if you're
 *     parsing a 150MB file of CSV data the contents will be read completely into memory.</li>
 * </ol>
 *
 * <h2>Notes</h2>
 * <p>
 * Internal parser state is completely covered by the format and the reader-state.
 * </p>
 *
 * @see <a href="package-summary.html">package documentation for more details</a>
 */
public final class CSVParser implements Iterable<CSVRecord>, Closeable {

    /** The format of the input. */
    private final CSVFormat format;

    /** Splits the input into tokens. */
    private final Lexer lexer;

    /** The token filled by the lexer, which is shared between the records to reduce garbage. */
    private final Token token = new Token();

    /** A mapping of column names to column indices, {@code null} if the columns have no names. */
    private final Map<String, Integer> headerMap;

    /** Position in the source where the input starts, if the parser does not start at the beginning of the source. */
    private final long firstCharacter;

    /** The number of the last record that has been read. */
    private long lastRecordNumber;

    /**
     * Customized CSV parser using the given {@link CSVFormat}
     *
     * <p>
     * If you do not read all records from the given {@code reader}, you should call {@link #close()} on the parser,
     * unless you close the {@code reader}.
     * </p>
     *
     * @param reader
     *            a Reader containing CSV-formatted input. Must not be null.
     * @param inputFormat
     *            the CSVFormat used for CSV parsing. Must not be null.
     * @throws IllegalArgumentException
     *             If the parameters of the format are inconsistent or if either reader or inputFormat are null.
     * @throws IOException
     *             If there is a problem reading the header or skipping the first record
     */
    public CSVParser(final Reader reader, final CSVFormat inputFormat) throws IOException {
        this(reader, inputFormat, 0, 1);
    }

    /**
     * Customized CSV parser using the given {@link CSVFormat}
     *
     * <p>
     * If you do not read all records from the given {@code reader}, you should call {@link #close()} on the parser,
     * unless you close the {@code reader}.
     * </p>
     *
     * @param reader
     *            a Reader containing CSV-formatted input. Must not be null.
     * @param inputFormat
     *            the CSVFormat used for CSV parsing. Must not be null.
     * @param characterOffset
     *            Lexer offset when the parser does not start parsing at the beginning of the source.
     * @param recordNumber
     *            The next record number to assign
     * @throws IllegalArgumentException
     *             If the parameters of the format are inconsistent or if either reader or inputFormat are null.
     * @throws IOException
     *             If there is a problem reading the header or skipping the first record
     * @since 1.1
     */
    public CSVParser(final Reader reader, final CSVFormat inputFormat, final long characterOffset,
            final long recordNumber) throws IOException {
        Assertions.notNull(reader, "reader");
        Assertions.notNull(inputFormat, "format");

        format = inputFormat;
        lexer = new Lexer(format, new ExtendedBufferedReader(reader));
        firstCharacter = characterOffset;
        lastRecordNumber = recordNumber - 1;
        headerMap = format.getHeader() == null ? null : ColumnNames.indicesOf(readHeader(),
                format.getIgnoreHeaderCase(), format.getAllowMissingColumnNames());
    }

    /**
     * Creates a parser for the given {@link File}.
     *
     * <p>
     * If you do not read all records from the given {@code file}, you should call {@link #close()} on the parser.
     * </p>
     *
     * @param file
     *            a CSV file. Must not be null.
     * @param charset
     *            the charset of the file. Must not be null.
     * @param format
     *            the CSVFormat used for CSV parsing. Must not be null.
     * @return a new parser
     * @throws IllegalArgumentException
     *             If the parameters of the format are inconsistent or if either file or format are null.
     * @throws IOException
     *             If an I/O error occurs
     */
    public static CSVParser parse(final File file, final Charset charset, final CSVFormat format) throws IOException {
        Assertions.notNull(file, "file");
        Assertions.notNull(format, "format");

        final InputStream in = new FileInputStream(file);
        try {
            return new CSVParser(new InputStreamReader(in, charset), format);
        } catch (final IOException | RuntimeException e) {
            in.close(); // nobody else can close it
            throw e;
        }
    }

    /**
     * Creates a parser for the given {@link String}.
     *
     * @param string
     *            a CSV string. Must not be null.
     * @param format
     *            the CSVFormat used for CSV parsing. Must not be null.
     * @return a new parser
     * @throws IllegalArgumentException
     *             If the parameters of the format are inconsistent or if either string or format are null.
     * @throws IOException
     *             If an I/O error occurs
     */
    public static CSVParser parse(final String string, final CSVFormat format) throws IOException {
        Assertions.notNull(string, "string");
        return new CSVParser(new StringReader(string), format);
    }

    /**
     * Creates a parser for the given URL.
     *
     * <p>
     * If you do not read all records from the given {@code url}, you should call {@link #close()} on the parser, unless
     * you close the {@code url}. The stream of the {@code url} stays open if this method throws an exception, for
     * example because of a duplicate column name; only a {@link java.net.URLStreamHandler} can close it then.
     * </p>
     *
     * @param url
     *            a URL. Must not be null.
     * @param charset
     *            the charset for the resource. Must not be null.
     * @param format
     *            the CSVFormat used for CSV parsing. Must not be null.
     * @return a new parser
     * @throws IllegalArgumentException
     *             If the parameters of the format are inconsistent or if either url, charset or format are null.
     * @throws IOException
     *             If an I/O error occurs
     */
    public static CSVParser parse(final URL url, final Charset charset, final CSVFormat format) throws IOException {
        Assertions.notNull(url, "url");
        Assertions.notNull(charset, "charset");
        Assertions.notNull(format, "format");

        return new CSVParser(new InputStreamReader(url.openStream(), charset), format);
    }

    /**
     * Closes resources.
     *
     * @throws IOException
     *             If an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        lexer.close();
    }

    /**
     * Returns the current line number in the input stream.
     *
     * <p>
     * <strong>ATTENTION:</strong> If your CSV input has multi-line values, the returned number does not correspond to
     * the record number.
     * </p>
     *
     * @return current line number
     */
    public long getCurrentLineNumber() {
        return lexer.getCurrentLineNumber();
    }

    /**
     * Returns a copy of the header map. It iterates in column order, unless the format ignores the case of column
     * names: then it iterates in alphabetical order.
     * <p>
     * The map keys are column names. The map values are 0-based indices.
     * </p>
     * @return a copy of the header map, {@code null} if the columns have no names
     */
    public Map<String, Integer> getHeaderMap() {
        return headerMap == null ? null : new LinkedHashMap<>(headerMap);
    }

    /**
     * Returns the current record number in the input stream.
     *
     * <p>
     * <strong>ATTENTION:</strong> If your CSV input has multi-line values, the returned number does not correspond to
     * the line number.
     * </p>
     *
     * @return current record number
     */
    public long getRecordNumber() {
        return lastRecordNumber;
    }

    /**
     * Gets whether this parser is closed.
     *
     * @return whether this parser is closed.
     */
    public boolean isClosed() {
        return lexer.isClosed();
    }

    /**
     * Parses the CSV input according to the given format and returns the content as a list of
     * {@link CSVRecord CSVRecords}.
     *
     * <p>
     * The returned content starts at the current parse-position in the stream.
     * </p>
     *
     * @return list of {@link CSVRecord CSVRecords}, may be empty
     * @throws IOException
     *             on parse error or input read-failure
     */
    public List<CSVRecord> getRecords() throws IOException {
        final List<CSVRecord> records = new ArrayList<>();
        for (CSVRecord next = nextRecord(); next != null; next = nextRecord()) {
            records.add(next);
        }
        return records;
    }

    /**
     * Returns an iterator on the records.
     *
     * <p>IOExceptions occurring during the iteration are wrapped in a
     * RuntimeException.
     * If the parser is closed a call to {@code next()} will throw a
     * NoSuchElementException.</p>
     *
     * @return an iterator that reads the records from the current point in the stream
     */
    @Override
    public Iterator<CSVRecord> iterator() {
        return new RecordIterator(this);
    }

    /**
     * Parses the next record from the current point in the stream.
     *
     * @return the record, or {@code null} if there are no values: at the end of the stream, or for an empty line if the
     *         format has a trailing delimiter
     * @throws IOException
     *             on parse error or input read-failure
     */
    CSVRecord nextRecord() throws IOException {
        final long startPosition = firstCharacter + lexer.getCharacterPosition();
        final RecordContent content = readContent();
        if (content.isEmpty()) {
            return null;
        }
        lastRecordNumber++;
        return new CSVRecord(content.getValues(), headerMap, content.getComment(), lastRecordNumber, startPosition);
    }

    /**
     * Reads the content of the next record.
     *
     * @return the content, which is empty if the end of the stream has been reached
     * @throws IOException
     *             on parse error or input read-failure
     */
    private RecordContent readContent() throws IOException {
        final RecordContent content = new RecordContent();
        do {
            lexer.nextToken(token);
            if (token.isComment()) {
                content.addComment(token.getContent());
            } else if (token.hasValue()) {
                addValue(content);
            }
        } while (!token.endsRecord());
        return content;
    }

    /**
     * Adds the value of the current token to a record, unless it is only there because the record ends with a
     * delimiter.
     *
     * @param content
     *            the content of the record
     */
    private void addValue(final RecordContent content) {
        final String text = token.getContent();
        final String value = format.getTrim() ? text.trim() : text;
        final boolean trailing = format.getTrailingDelimiter() && token.endsRecord() && value.isEmpty();
        if (!trailing) {
            content.addValue(value.equals(format.getNullString()) ? null : value);
        }
    }

    /**
     * Determines the column names, which are those of the format or else those in the first record.
     *
     * @return the column names, none if they were to be read from an empty input
     * @throws IOException
     *             if there is a problem reading the header or skipping the first record
     */
    private String[] readHeader() throws IOException {
        final String[] names = format.getHeader();
        final boolean namesInInput = names.length == 0;
        if (namesInInput || format.getSkipHeaderRecord()) {
            final String[] firstRecord = readContent().getValues();
            return namesInInput ? firstRecord : names;
        }
        return names;
    }
}
