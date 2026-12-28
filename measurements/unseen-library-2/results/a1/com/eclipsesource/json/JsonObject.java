/*******************************************************************************
 * Copyright (c) 2013, 2015 EclipseSource.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 ******************************************************************************/
package com.eclipsesource.json;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import com.eclipsesource.json.JsonObject.Member;


/**
 * Represents a JSON object, a set of name/value pairs, where the names are strings and the values
 * are JSON values.
 * <p>
 * Members can be added using the <code>add(String, ...)</code> methods which accept instances of
 * {@link JsonValue}, strings, primitive numbers, and boolean values. To modify certain values of an
 * object, use the <code>set(String, ...)</code> methods. Please note that the <code>add</code>
 * methods are faster than <code>set</code> as they do not search for existing members. On the other
 * hand, the <code>add</code> methods do not prevent adding multiple members with the same name.
 * Duplicate names are discouraged but not prohibited by JSON.
 * </p>
 * <p>
 * Members can be accessed by their name using {@link #get(String)}. A list of all names can be
 * obtained from the method {@link #names()}. This class also supports iterating over the members in
 * document order using an {@link #iterator()} or an enhanced for loop:
 * </p>
 * <pre>
 * for (Member member : jsonObject) {
 *   String name = member.getName();
 *   JsonValue value = member.getValue();
 *   ...
 * }
 * </pre>
 * <p>
 * Even though JSON objects are unordered by definition, instances of this class preserve the order
 * of members to allow processing in document order and to guarantee a predictable output.
 * </p>
 * <p>
 * Note that this class is <strong>not thread-safe</strong>. If multiple threads access a
 * <code>JsonObject</code> instance concurrently, while at least one of these threads modifies the
 * contents of this object, access to the instance must be synchronized externally. Failure to do so
 * may lead to an inconsistent state.
 * </p>
 * <p>
 * This class is <strong>not supposed to be extended</strong> by clients.
 * </p>
 */
@SuppressWarnings("serial") // use default serial UID
public class JsonObject extends JsonValue implements Iterable<Member> {

  /** The message for a missing name. */
  private static final String NAME_IS_NULL = "name is null";

  /** The message for a missing object. */
  private static final String OBJECT_IS_NULL = "object is null";

  /** The index of a member that does not exist. */
  private static final int NOT_FOUND = -1;

  /** The names of the members in document order. */
  private final List<String> names;

  /** The values of the members, each at the index of its name. */
  private final List<JsonValue> values;

  /** Finds the index of most names without a search. */
  private transient HashIndexTable table;

  /**
   * Creates a new empty JsonObject.
   */
  public JsonObject() {
    names = new ArrayList<String>();
    values = new ArrayList<JsonValue>();
    table = new HashIndexTable();
  }

  /**
   * Creates a new JsonObject, initialized with the contents of the specified JSON object.
   *
   * @param object
   *          the JSON object to get the initial contents from, must not be <code>null</code>
   */
  public JsonObject(final JsonObject object) {
    this(new ArrayList<String>(Objects.requireNonNull(object, OBJECT_IS_NULL).names),
         new ArrayList<JsonValue>(object.values));
  }

  private JsonObject(final List<String> nameList, final List<JsonValue> valueList) {
    names = nameList;
    values = valueList;
    table = createIndex(nameList);
  }

  /**
   * Reads a JSON object from the given reader.
   * <p>
   * Characters are read in chunks and buffered internally, therefore wrapping an existing reader in
   * an additional <code>BufferedReader</code> does <strong>not</strong> improve reading
   * performance.
   * </p>
   *
   * @param reader
   *          the reader to read the JSON object from
   * @return the JSON object that has been read
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the input is not valid JSON
   * @throws UnsupportedOperationException
   *           if the input does not contain a JSON object
   * @deprecated Use {@link Json#parse(Reader)}{@link JsonValue#asObject() .asObject()} instead
   */
  @Deprecated
  public static JsonObject readFrom(final Reader reader) throws IOException {
    return JsonValue.readFrom(reader).asObject();
  }

  /**
   * Reads a JSON object from the given string.
   *
   * @param string
   *          the string that contains the JSON object
   * @return the JSON object that has been read
   * @throws ParseException
   *           if the input is not valid JSON
   * @throws UnsupportedOperationException
   *           if the input does not contain a JSON object
   * @deprecated Use {@link Json#parse(String)}{@link JsonValue#asObject() .asObject()} instead
   */
  @Deprecated
  public static JsonObject readFrom(final String string) {
    return JsonValue.readFrom(string).asObject();
  }

  /**
   * Returns an unmodifiable JsonObject for the specified one. This method allows to provide
   * read-only access to a JsonObject.
   * <p>
   * The returned JsonObject is backed by the given object and reflect changes that happen to it.
   * Attempts to modify the returned JsonObject result in an
   * <code>UnsupportedOperationException</code>.
   * </p>
   *
   * @param object
   *          the JsonObject for which an unmodifiable JsonObject is to be returned
   * @return an unmodifiable view of the specified JsonObject
   */
  public static JsonObject unmodifiableObject(final JsonObject object) {
    return Objects.requireNonNull(object, OBJECT_IS_NULL).unmodifiableView();
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>int</code> value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final int value) {
    add(name, Json.value(value));
    return this;
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>long</code> value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final long value) {
    add(name, Json.value(value));
    return this;
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>float</code> value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final float value) {
    add(name, Json.value(value));
    return this;
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>double</code> value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final double value) {
    add(name, Json.value(value));
    return this;
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>boolean</code> value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final boolean value) {
    add(name, Json.value(value));
    return this;
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified string.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final String value) {
    add(name, Json.value(value));
    return this;
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the specified JSON
   * value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>. Calling this method with a name
   * that already exists in the object will append another member with the same name. In order to
   * replace existing members, use the method <code>set(name, value)</code> instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add, must not be <code>null</code>
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final JsonValue value) {
    Objects.requireNonNull(name, NAME_IS_NULL);
    append(name, Objects.requireNonNull(value, "value is null"));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>int</code> value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to replace
   * @param value
   *          the value to set to the member
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final int value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>long</code> value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to replace
   * @param value
   *          the value to set to the member
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final long value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>float</code> value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final float value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>double</code> value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final double value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>boolean</code> value. If this object does not contain a member with this name,
   * a new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final boolean value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified string. If this object does not contain a member with this name, a new member is
   * added at the end of the object. If this object contains multiple members with this name, only
   * the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final String value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the specified JSON value. If this
   * object does not contain a member with this name, a new member is added at the end of the
   * object. If this object contains multiple members with this name, only the last one is changed.
   * <p>
   * This method should <strong>only be used to modify existing objects</strong>. To fill a new
   * object with members, the method <code>add(name, value)</code> should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add, must not be <code>null</code>
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final JsonValue value) {
    Objects.requireNonNull(name, NAME_IS_NULL);
    Objects.requireNonNull(value, "value is null");
    final int index = indexOf(name);
    if (index == NOT_FOUND) {
      append(name, value);
    } else {
      values.set(index, value);
    }
    return this;
  }

  /**
   * Removes a member with the specified name from this object. If this object contains multiple
   * members with the given name, only the last one is removed. If this object does not contain a
   * member with the specified name, the object is not modified.
   *
   * @param name
   *          the name of the member to remove
   * @return the object itself, to enable method chaining
   */
  public JsonObject remove(final String name) {
    Objects.requireNonNull(name, NAME_IS_NULL);
    final int index = indexOf(name);
    if (index != NOT_FOUND) {
      table.remove(index);
      names.remove(index);
      values.remove(index);
    }
    return this;
  }

  /**
   * Copies all members of the specified object into this object. When the specified object contains
   * members with names that also exist in this object, the existing values in this object will be
   * replaced by the corresponding values in the specified object.
   *
   * @param object
   *          the object to merge
   * @return the object itself, to enable method chaining
   */
  public JsonObject merge(final JsonObject object) {
    Objects.requireNonNull(object, OBJECT_IS_NULL);
    for (final Member member : object) {
      member.setIn(this);
    }
    return this;
  }

  /**
   * Returns the value of the member with the specified name in this object. If this object contains
   * multiple members with the given name, this method will return the last one.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @return the value of the last member with the specified name, or <code>null</code> if this
   *         object does not contain a member with that name
   */
  public JsonValue get(final String name) {
    Objects.requireNonNull(name, NAME_IS_NULL);
    final int index = indexOf(name);
    return index == NOT_FOUND ? null : values.get(index);
  }

  /**
   * Returns the <code>int</code> value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * <code>int</code>, an exception is thrown.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @param defaultValue
   *          the value to be returned if the requested member is missing
   * @return the value of the last member with the specified name, or the given default value if
   *         this object does not contain a member with that name
   */
  public int getInt(final String name, final int defaultValue) {
    final JsonValue value = get(name);
    return value == null ? defaultValue : value.asInt();
  }

  /**
   * Returns the <code>long</code> value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * <code>long</code>, an exception is thrown.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @param defaultValue
   *          the value to be returned if the requested member is missing
   * @return the value of the last member with the specified name, or the given default value if
   *         this object does not contain a member with that name
   */
  public long getLong(final String name, final long defaultValue) {
    final JsonValue value = get(name);
    return value == null ? defaultValue : value.asLong();
  }

  /**
   * Returns the <code>float</code> value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * <code>float</code>, an exception is thrown.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @param defaultValue
   *          the value to be returned if the requested member is missing
   * @return the value of the last member with the specified name, or the given default value if
   *         this object does not contain a member with that name
   */
  public float getFloat(final String name, final float defaultValue) {
    final JsonValue value = get(name);
    return value == null ? defaultValue : value.asFloat();
  }

  /**
   * Returns the <code>double</code> value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * <code>double</code>, an exception is thrown.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @param defaultValue
   *          the value to be returned if the requested member is missing
   * @return the value of the last member with the specified name, or the given default value if
   *         this object does not contain a member with that name
   */
  public double getDouble(final String name, final double defaultValue) {
    final JsonValue value = get(name);
    return value == null ? defaultValue : value.asDouble();
  }

  /**
   * Returns the <code>boolean</code> value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON <code>true</code> or <code>false</code> value, an
   * exception is thrown.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @param defaultValue
   *          the value to be returned if the requested member is missing
   * @return the value of the last member with the specified name, or the given default value if
   *         this object does not contain a member with that name
   */
  public boolean getBoolean(final String name, final boolean defaultValue) {
    final JsonValue value = get(name);
    return value == null ? defaultValue : value.asBoolean();
  }

  /**
   * Returns the <code>String</code> value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one is picked. If this
   * member's value does not represent a JSON string, an exception is thrown.
   *
   * @param name
   *          the name of the member whose value is to be returned
   * @param defaultValue
   *          the value to be returned if the requested member is missing
   * @return the value of the last member with the specified name, or the given default value if
   *         this object does not contain a member with that name
   */
  public String getString(final String name, final String defaultValue) {
    final JsonValue value = get(name);
    return value == null ? defaultValue : value.asString();
  }

  /**
   * Returns the number of members (name/value pairs) in this object.
   *
   * @return the number of members in this object
   */
  public int size() {
    return names.size();
  }

  /**
   * Returns <code>true</code> if this object contains no members.
   *
   * @return <code>true</code> if this object contains no members
   */
  public boolean isEmpty() {
    return names.isEmpty();
  }

  /**
   * Returns a list of the names in this object in document order. The returned list is backed by
   * this object and will reflect subsequent changes. It cannot be used to modify this object.
   * Attempts to modify the returned list will result in an exception.
   *
   * @return a list of the names in this object
   */
  public List<String> names() {
    return Collections.unmodifiableList(names);
  }

  /**
   * Returns an iterator over the members of this object in document order. The returned iterator
   * cannot be used to modify this object.
   *
   * @return an iterator over the members of this object
   */
  @Override
  public Iterator<Member> iterator() {
    return new MemberIterator(names.iterator(), values.iterator());
  }

  /**
   * Writes the members of this object to the given writer.
   *
   * @param writer
   *          the writer to write this object to
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeObjectOpen();
    final Iterator<String> namesIterator = names.iterator();
    final Iterator<JsonValue> valuesIterator = values.iterator();
    boolean first = true;
    while (namesIterator.hasNext()) {
      if (!first) {
        writer.writeObjectSeparator();
      }
      first = false;
      writer.writeMemberName(namesIterator.next());
      writer.writeMemberSeparator();
      valuesIterator.next().write(writer);
    }
    writer.writeObjectClose();
  }

  /**
   * Detects whether this value represents a JSON object, which it does.
   *
   * @return <code>true</code>
   */
  @Override
  public boolean isObject() {
    return true;
  }

  /**
   * Returns this JSON object.
   *
   * @return this object itself
   */
  @Override
  public JsonObject asObject() {
    return this;
  }

  /**
   * Returns a hash code that equal objects have in common.
   *
   * @return the hash code
   */
  @Override
  public int hashCode() {
    return Objects.hash(names, values);
  }

  /**
   * Indicates whether a given object is "equal to" this JsonObject. An object is considered equal
   * if it is also a <code>JsonObject</code> and both objects contain the same members <em>in
   * the same order</em>.
   * <p>
   * If two JsonObjects are equal, they will also produce the same JSON output.
   * </p>
   *
   * @param object
   *          the object to be compared with this JsonObject
   * @return <tt>true</tt> if the specified object is equal to this JsonObject, <code>false</code>
   *         otherwise
   */
  @Override
  public boolean equals(final Object object) {
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    final JsonObject other = (JsonObject)object;
    return names.equals(other.names) && values.equals(other.values);
  }

  /**
   * Finds the last member with the given name.
   *
   * @param name
   *          the name to look for
   * @return the index of the member, or -1 if there is none
   */
  int indexOf(final String name) {
    return table.lastIndexIn(names, name);
  }

  private void append(final String name, final JsonValue value) {
    table.add(name, names.size());
    names.add(name);
    values.add(value);
  }

  private void readObject(final ObjectInputStream inputStream)
      throws IOException, ClassNotFoundException {
    inputStream.defaultReadObject();
    table = createIndex(names);
  }

  /**
   * Creates a view that shares the members, but not the index of the names. The index of the view is
   * not told about later changes, so the view may then find another occurrence of a name that this
   * object contains more than once, or run into the end of the list. Kept for compatibility.
   *
   * @return a view that cannot be modified
   */
  private JsonObject unmodifiableView() {
    return new JsonObject(Collections.unmodifiableList(names),
                          Collections.unmodifiableList(values));
  }

  private static HashIndexTable createIndex(final List<String> nameList) {
    final HashIndexTable result = new HashIndexTable();
    int index = 0;
    for (final String name : nameList) {
      result.add(name, index);
      index++;
    }
    return result;
  }

  /**
   * Represents a member of a JSON object, a pair of a name and a value.
   */
  public static class Member {

    /** Multiplies the hash code of what comes before. */
    private static final int HASH_FACTOR = 31;

    /** The name of this member. */
    private final String name;

    /** The value of this member. */
    private final JsonValue value;

    /**
     * Creates a member.
     *
     * @param memberName
     *          the name of the member
     * @param memberValue
     *          the value of the member
     */
    Member(final String memberName, final JsonValue memberValue) {
      name = memberName;
      value = memberValue;
    }

    /**
     * Returns the name of this member.
     *
     * @return the name of this member, never <code>null</code>
     */
    public String getName() {
      return name;
    }

    /**
     * Returns the value of this member.
     *
     * @return the value of this member, never <code>null</code>
     */
    public JsonValue getValue() {
      return value;
    }

    /**
     * Gives an object a member with this name and this value.
     *
     * @param object
     *          the object to change
     */
    void setIn(final JsonObject object) {
      object.set(name, value);
    }

    /**
     * Returns a hash code that equal members have in common.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
      return HASH_FACTOR * (HASH_FACTOR + name.hashCode()) + value.hashCode();
    }

    /**
     * Indicates whether a given object is a <code>Member</code> with an equal name and an equal
     * value.
     *
     * @param object
     *          the object to be compared with this member
     * @return <code>true</code> if both members are equal, <code>false</code> otherwise
     */
    @Override
    public boolean equals(final Object object) {
      if (this == object) {
        return true;
      }
      if (object == null || getClass() != object.getClass()) {
        return false;
      }
      final Member other = (Member)object;
      return name.equals(other.name) && value.equals(other.value);
    }

  }

  /**
   * Iterates over names and values in step and does not support to remove members.
   */
  private static final class MemberIterator implements Iterator<Member> {

    /** The names of the members that follow. */
    private final Iterator<String> names;

    /** The values of the members that follow. */
    private final Iterator<JsonValue> values;

    MemberIterator(final Iterator<String> nameIterator, final Iterator<JsonValue> valueIterator) {
      names = nameIterator;
      values = valueIterator;
    }

    @Override
    public boolean hasNext() {
      return names.hasNext();
    }

    @Override
    public Member next() {
      return new Member(names.next(), values.next());
    }

  }

  /**
   * A small hash table that finds the index of most names in a list without a search. What it holds
   * is only a hint: names share its slots, and it has no room for a high index.
   */
  static class HashIndexTable {

    /** The number of slots, must be a power of two. */
    private static final int SIZE = 32;

    /** The lowest index that does not fit into a slot. */
    private static final int INDEX_LIMIT = 0xff;

    /** For each slot the index of the name that was added last plus 1, unsigned; 0 for none. */
    private final byte[] slots;

    /**
     * Creates an empty table.
     */
    HashIndexTable() {
      slots = new byte[SIZE];
    }

    /**
     * Creates a copy of another table.
     *
     * @param original
     *          the table to copy
     */
    HashIndexTable(final HashIndexTable original) {
      slots = original.slots.clone();
    }

    /**
     * Remembers the index of a name. Forgets the other names in its slot.
     *
     * @param name
     *          the name
     * @param index
     *          the index of the name
     */
    void add(final String name, final int index) {
      slots[slotOf(name)] = index < INDEX_LIMIT ? (byte)(index + 1) : 0;
    }

    /**
     * Forgets the name at an index, and moves the names behind it up by one. The slots are compared
     * as signed bytes, so a name at index 127 or higher is left out: its hint stays as it is, and
     * may then lead to another occurrence of the name or behind the end of the list. Kept for
     * compatibility.
     *
     * @param index
     *          the index that was removed
     */
    void remove(final int index) {
      final int removed = index + 1;
      for (int slot = 0; slot < slots.length; slot++) {
        if (slots[slot] == removed) {
          slots[slot] = 0;
        } else if (slots[slot] > removed) {
          slots[slot]--;
        }
      }
    }

    /**
     * Finds the last occurrence of a name in a list, and searches for it only if the hint of this
     * table does not lead there.
     *
     * @param names
     *          the list that this table was told about
     * @param name
     *          the name to look for
     * @return the index of the name, or -1 if the list does not contain it
     * @throws IndexOutOfBoundsException
     *           if the hint leads behind the end of the list, see {@link #remove(int)}
     */
    int lastIndexIn(final List<String> names, final String name) {
      final int hint = get(name);
      if (hint != NOT_FOUND && name.equals(names.get(hint))) {
        return hint;
      }
      return names.lastIndexOf(name);
    }

    /**
     * Looks up the index of a name.
     *
     * @param name
     *          the name
     * @return the index of the last name that was added to the same slot, or -1 for none
     */
    int get(final String name) {
      return Byte.toUnsignedInt(slots[slotOf(name)]) - 1;
    }

    private static int slotOf(final String name) {
      return name.hashCode() & SIZE - 1;
    }

  }

}
