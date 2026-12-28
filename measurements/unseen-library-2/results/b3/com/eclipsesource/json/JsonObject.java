/*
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
 */
package com.eclipsesource.json;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;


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
public class JsonObject extends JsonValue implements Iterable<JsonObject.Member> {

  /** The version of the serialized form. */
  private static final long serialVersionUID = 7893417696836620753L;

  /** The names of the members in document order. */
  private final List<String> names;

  /** The values of the members, at the same positions as their names. */
  private final List<JsonValue> values;

  /** Speeds up the search for names. */
  private transient HashIndexTable table;

  /**
   * Creates a new empty JsonObject.
   */
  public JsonObject() {
    this(new ArrayList<>(), new ArrayList<>());
  }

  /**
   * Creates a new JsonObject, initialized with the contents of the specified JSON object.
   *
   * @param object
   *          the JSON object to get the initial contents from, must not be <code>null</code>
   */
  public JsonObject(final JsonObject object) {
    this(new ArrayList<>(requireObject(object).names), new ArrayList<>(object.values));
  }

  private JsonObject(final List<String> memberNames, final List<JsonValue> memberValues) {
    names = memberNames;
    values = memberValues;
    table = HashIndexTable.of(memberNames);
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
   * The returned JsonObject is backed by the given object and reflects changes that happen to it.
   * Attempts to modify the returned JsonObject result in an
   * <code>UnsupportedOperationException</code>.
   * </p>
   * <p>
   * Access by name relies on positions that are recorded when the view is created. If members are
   * added to or removed from the given object after that, or if the view has refused an attempt to
   * modify it, access by name may return the value of another member with the same name, or fail
   * with an <code>IndexOutOfBoundsException</code>. Iterating and writing are not affected.
   * </p>
   *
   * @param object
   *          the JsonObject for which an unmodifiable JsonObject is to be returned
   * @return an unmodifiable view of the specified JsonObject
   */
  public static JsonObject unmodifiableObject(final JsonObject object) {
    return requireObject(object).unmodifiableView();
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>int</code> value.
   * <p>
   * Like {@link #add(String, JsonValue)}, this method <strong>does not prevent duplicate
   * names</strong>.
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
   * Like {@link #add(String, JsonValue)}, this method <strong>does not prevent duplicate
   * names</strong>.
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
   * Like {@link #add(String, JsonValue)}, this method <strong>does not prevent duplicate
   * names</strong>.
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
   * Like {@link #add(String, JsonValue)}, this method <strong>does not prevent duplicate
   * names</strong>.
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
   * Like {@link #add(String, JsonValue)}, this method <strong>does not prevent duplicate
   * names</strong>.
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
   * Like {@link #add(String, JsonValue)}, this method <strong>does not prevent duplicate
   * names</strong>.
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
    requireMember(name, value);
    append(name, value);
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>int</code> value.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method adds a new member if there is none with this
   * name, and should <strong>only be used to modify existing objects</strong>.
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
   * specified <code>long</code> value.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method adds a new member if there is none with this
   * name, and should <strong>only be used to modify existing objects</strong>.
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
   * specified <code>float</code> value.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method adds a new member if there is none with this
   * name, and should <strong>only be used to modify existing objects</strong>.
   * </p>
   *
   * @param name
   *          the name of the member to replace
   * @param value
   *          the value to set to the member
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final float value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>double</code> value.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method adds a new member if there is none with this
   * name, and should <strong>only be used to modify existing objects</strong>.
   * </p>
   *
   * @param name
   *          the name of the member to replace
   * @param value
   *          the value to set to the member
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final double value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified <code>boolean</code> value.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method adds a new member if there is none with this
   * name, and should <strong>only be used to modify existing objects</strong>.
   * </p>
   *
   * @param name
   *          the name of the member to replace
   * @param value
   *          the value to set to the member
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final boolean value) {
    set(name, Json.value(value));
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified string.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method adds a new member if there is none with this
   * name, and should <strong>only be used to modify existing objects</strong>.
   * </p>
   *
   * @param name
   *          the name of the member to replace
   * @param value
   *          the value to set to the member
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
   *          the name of the member to replace
   * @param value
   *          the value to set to the member, must not be <code>null</code>
   * @return the object itself, to enable method chaining
   */
  public JsonObject set(final String name, final JsonValue value) {
    requireMember(name, value);
    final int index = indexOf(name);
    if (index >= 0) {
      values.set(index, value);
    } else {
      append(name, value);
    }
    return this;
  }

  /**
   * Removes a member with the specified name from this object. If this object contains multiple
   * members with the given name, only the last one is removed. If this object does not contain a
   * member with the specified name, the object is not modified.
   * <p>
   * After a removal from an object with more than 127 members, access by name may fail with an
   * <code>IndexOutOfBoundsException</code>, or find another member with the same name than the last
   * one. A copy of the object does not have this limitation.
   * </p>
   *
   * @param name
   *          the name of the member to remove
   * @return the object itself, to enable method chaining
   */
  public JsonObject remove(final String name) {
    final int index = indexOf(name);
    if (index >= 0) {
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
    for (final Member member : requireObject(object)) {
      set(member.getName(), member.getValue());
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
    final int index = indexOf(name);
    return index >= 0 ? values.get(index) : null;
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

  /** {@inheritDoc} */
  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeObjectOpen();
    final Iterator<String> memberNames = names.iterator();
    final Iterator<JsonValue> memberValues = values.iterator();
    boolean first = true;
    while (memberNames.hasNext()) {
      if (!first) {
        writer.writeObjectSeparator();
      }
      first = false;
      writer.writeMemberName(memberNames.next());
      writer.writeMemberSeparator();
      memberValues.next().write(writer);
    }
    writer.writeObjectClose();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isObject() {
    return true;
  }

  /** {@inheritDoc} */
  @Override
  public JsonObject asObject() {
    return this;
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
   * @return <code>true</code> if the specified object is equal to this JsonObject,
   *         <code>false</code> otherwise
   */
  @Override
  public boolean equals(final Object object) {
    if (this == object) {
      return true;
    }
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    final JsonObject other = (JsonObject)object;
    return names.equals(other.names) && values.equals(other.values);
  }

  /**
   * Returns a hash code that is based on the names and values of the members.
   *
   * @return the hash code of this object
   */
  @Override
  public int hashCode() {
    return Objects.hash(names, values);
  }

  /**
   * Returns the position of the last member with the specified name.
   *
   * @param name
   *          the name to search for, must not be <code>null</code>
   * @return the index of the member, or -1 if there is no member with this name
   * @throws IndexOutOfBoundsException
   *           if the table still refers to a member that has been removed
   */
  int indexOf(final String name) {
    final int index = table.get(Objects.requireNonNull(name, "name is null"));
    if (index >= 0 && name.equals(names.get(index))) {
      return index;
    }
    return names.lastIndexOf(name);
  }

  /**
   * Adds a member to the table first and to the lists afterwards. This order is visible to users of
   * an unmodifiable object: its lists refuse the member, but its table refers to it from then on.
   *
   * @param name
   *          the name of the new member
   * @param value
   *          the value of the new member
   */
  private void append(final String name, final JsonValue value) {
    table.add(name, names.size());
    names.add(name);
    values.add(value);
  }

  private void readObject(final ObjectInputStream inputStream)
      throws IOException, ClassNotFoundException {
    inputStream.defaultReadObject();
    table = HashIndexTable.of(names);
  }

  private JsonObject unmodifiableView() {
    return new JsonObject(Collections.unmodifiableList(names),
                          Collections.unmodifiableList(values));
  }

  private static JsonObject requireObject(final JsonObject object) {
    return Objects.requireNonNull(object, "object is null");
  }

  private static void requireMember(final String name, final JsonValue value) {
    Objects.requireNonNull(name, "name is null");
    Objects.requireNonNull(value, "value is null");
  }

  /**
   * Represents a member of a JSON object, a pair of a name and a value.
   */
  public static class Member {

    /** The name of this member. */
    private final String name;

    /** The value of this member. */
    private final JsonValue value;

    /**
     * Creates a new member.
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
     * Indicates whether a given object is "equal to" this member. An object is considered equal if
     * it is also a <code>Member</code> with the same name and the same value.
     *
     * @param object
     *          the object to be compared with this member
     * @return <code>true</code> if the specified object is equal to this member,
     *         <code>false</code> otherwise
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

    /**
     * Returns a hash code that is based on the name and the value.
     *
     * @return the hash code of this member
     */
    @Override
    public int hashCode() {
      return Objects.hash(name, value);
    }

  }

  /**
   * An iterator over the members that does not support to remove them.
   */
  private static final class MemberIterator implements Iterator<Member> {

    /** The iterator over the names of the members. */
    private final Iterator<String> names;

    /** The iterator over the values of the members. */
    private final Iterator<JsonValue> values;

    MemberIterator(final Iterator<String> memberNames, final Iterator<JsonValue> memberValues) {
      names = memberNames;
      values = memberValues;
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
   * A small hash table that knows the position of the last member with a certain name. It is only a
   * hint: names may share a slot, in which the last one wins, and the positions from
   * {@link #MAX_ENTRIES} are not recorded. Hence, the name at a returned position must be checked.
   */
  static class HashIndexTable {

    /** The number of slots, must be a power of two. */
    private static final int SLOTS = 32;

    /** The number of positions that can be recorded in a slot. */
    private static final int MAX_ENTRIES = 0xff;

    /** The content of a slot without a position. */
    private static final byte EMPTY = 0;

    /** For every slot the recorded position plus one as an unsigned byte, or {@link #EMPTY}. */
    private final byte[] slots;

    /**
     * Creates an empty table.
     */
    HashIndexTable() {
      slots = new byte[SLOTS];
    }

    /**
     * Creates a copy of a table.
     *
     * @param original
     *          the table to copy
     */
    HashIndexTable(final HashIndexTable original) {
      slots = original.slots.clone();
    }

    /**
     * Creates a table for a list of names.
     *
     * @param names
     *          the names to record the positions of
     * @return the new table
     */
    static HashIndexTable of(final List<String> names) {
      final HashIndexTable table = new HashIndexTable();
      final int size = names.size();
      for (int i = 0; i < size; i++) {
        table.add(names.get(i), i);
      }
      return table;
    }

    /**
     * Records the position of a name.
     *
     * @param name
     *          the name of a member
     * @param index
     *          the position of the member, must be greater than the ones added before
     */
    void add(final String name, final int index) {
      slots[slotFor(name)] = index < MAX_ENTRIES ? (byte)(index + 1) : EMPTY;
    }

    /**
     * Forgets a position and moves the subsequent ones up by one. This is only done for positions
     * up to 126. The ones above are negative numbers in the signed comparison, and are out of date
     * after this call. The last of them may then exceed the number of members.
     *
     * @param index
     *          the position of the removed member
     */
    void remove(final int index) {
      final int removed = index + 1;
      for (int i = 0; i < slots.length; i++) {
        if (slots[i] == removed) {
          slots[i] = EMPTY;
        } else if (slots[i] > removed) {
          slots[i]--;
        }
      }
    }

    /**
     * Looks up the position of a name.
     *
     * @param name
     *          the name of a member
     * @return the position where the name may be found, or -1 if there is none recorded
     */
    int get(final String name) {
      return Byte.toUnsignedInt(slots[slotFor(name)]) - 1;
    }

    private static int slotFor(final String name) {
      return name.hashCode() & SLOTS - 1;
    }

  }

}
