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
public class JsonObject extends JsonValue implements Iterable<Member> {

  /** Identifies the serialized form. */
  private static final long serialVersionUID = 7893417696836620753L;

  /** Explains why a missing name is rejected. */
  private static final String NAME_MISSING = "name is null";

  /** The index of a name that this object does not contain. */
  private static final int NOT_FOUND = -1;

  /** The names of the members in document order. */
  private final List<String> names;

  /** The values of the members, each at the same position as its name. */
  private final List<JsonValue> values;

  /** Speeds up finding the position of a name. */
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
    table = new HashIndexTable(memberNames);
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
    return Json.parse(reader).asObject();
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
    return Json.parse(string).asObject();
  }

  /**
   * Returns an unmodifiable JsonObject for the specified one. This method allows to provide
   * read-only access to a JsonObject.
   * <p>
   * The returned JsonObject is backed by the given object and reflects changes that happen to it.
   * Attempts to modify the returned JsonObject result in an
   * <code>UnsupportedOperationException</code>.
   * </p>
   *
   * @param object
   *          the JsonObject for which an unmodifiable JsonObject is to be returned
   * @return an unmodifiable view of the specified JsonObject
   */
  public static JsonObject unmodifiableObject(final JsonObject object) {
    return new JsonObject(Collections.unmodifiableList(requireObject(object).names),
                          Collections.unmodifiableList(object.values));
  }

  /**
   * Appends a new member to the end of this object, with the specified name and the JSON
   * representation of the specified <code>int</code> value.
   * <p>
   * This method <strong>does not prevent duplicate names</strong>, see
   * {@link #add(String, JsonValue)}.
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
   * This method <strong>does not prevent duplicate names</strong>, see
   * {@link #add(String, JsonValue)}.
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
   * This method <strong>does not prevent duplicate names</strong>, see
   * {@link #add(String, JsonValue)}.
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
   * This method <strong>does not prevent duplicate names</strong>, see
   * {@link #add(String, JsonValue)}.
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
   * This method <strong>does not prevent duplicate names</strong>, see
   * {@link #add(String, JsonValue)}.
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
   * This method <strong>does not prevent duplicate names</strong>, see
   * {@link #add(String, JsonValue)}.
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
   * specified <code>int</code> value. Adds a new member if there is none with this name, see
   * {@link #set(String, JsonValue)}.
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
   * specified <code>long</code> value. Adds a new member if there is none with this name, see
   * {@link #set(String, JsonValue)}.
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
   * specified <code>float</code> value. Adds a new member if there is none with this name, see
   * {@link #set(String, JsonValue)}.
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
   * specified <code>double</code> value. Adds a new member if there is none with this name, see
   * {@link #set(String, JsonValue)}.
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
   * specified <code>boolean</code> value. Adds a new member if there is none with this name, see
   * {@link #set(String, JsonValue)}.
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
   * specified string. Adds a new member if there is none with this name, see
   * {@link #set(String, JsonValue)}.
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
    int index = indexOf(name);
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
    int index = indexOf(name);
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
    for (Member member : requireObject(object)) {
      set(member.name, member.value);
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
    int index = indexOf(name);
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
    JsonValue value = get(name);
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
    JsonValue value = get(name);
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
    JsonValue value = get(name);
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
    JsonValue value = get(name);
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
    JsonValue value = get(name);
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
    JsonValue value = get(name);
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
   * {@inheritDoc}
   */
  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeObjectOpen();
    Iterator<String> memberNames = names.iterator();
    Iterator<JsonValue> memberValues = values.iterator();
    boolean hasMore = memberNames.hasNext();
    while (hasMore) {
      writer.writeMemberName(memberNames.next());
      writer.writeMemberSeparator();
      memberValues.next().write(writer);
      hasMore = memberNames.hasNext();
      if (hasMore) {
        writer.writeObjectSeparator();
      }
    }
    writer.writeObjectClose();
  }

  /**
   * Returns <code>true</code>.
   */
  @Override
  public boolean isObject() {
    return true;
  }

  /**
   * Returns this object.
   */
  @Override
  public JsonObject asObject() {
    return this;
  }

  /**
   * {@inheritDoc}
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
    JsonObject other = (JsonObject)object;
    return names.equals(other.names) && values.equals(other.values);
  }

  /**
   * Returns the index of the last member with the specified name.
   *
   * @param name
   *          the name to look for, must not be <code>null</code>
   * @return the index of the member, or -1 if there is none with this name
   */
  int indexOf(final String name) {
    Objects.requireNonNull(name, NAME_MISSING);
    int index = table.get(name);
    if (index != NOT_FOUND && name.equals(names.get(index))) {
      return index;
    }
    return names.lastIndexOf(name);
  }

  private void append(final String name, final JsonValue value) {
    table.add(name, names.size());
    names.add(name);
    values.add(value);
  }

  private void readObject(final ObjectInputStream inputStream)
      throws IOException, ClassNotFoundException
  {
    inputStream.defaultReadObject();
    table = new HashIndexTable(names);
  }

  private static JsonObject requireObject(final JsonObject object) {
    return Objects.requireNonNull(object, "object is null");
  }

  private static void requireMember(final String name, final JsonValue value) {
    Objects.requireNonNull(name, NAME_MISSING);
    Objects.requireNonNull(value, "value is null");
  }

  /**
   * Represents a member of a JSON object, a pair of a name and a value.
   */
  public static class Member {

    /** The name of the member. */
    private final String name;

    /** The value of the member. */
    private final JsonValue value;

    /**
     * Creates a member.
     *
     * @param memberName
     *          the name, must not be <code>null</code>
     * @param memberValue
     *          the value, must not be <code>null</code>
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
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
      return Objects.hash(name, value);
    }

    /**
     * Indicates whether a given object is "equal to" this member. An object is considered equal if
     * it is also a <code>Member</code> and both members have the same name and the same value.
     *
     * @param object
     *          the object to be compared with this member
     * @return <code>true</code> if the specified object is equal to this member, <code>false</code>
     *         otherwise
     */
    @Override
    public boolean equals(final Object object) {
      if (this == object) {
        return true;
      }
      if (object == null || getClass() != object.getClass()) {
        return false;
      }
      Member other = (Member)object;
      return name.equals(other.name) && value.equals(other.value);
    }

  }

  /**
   * Iterates over the members of an object without allowing to remove them.
   */
  private static final class MemberIterator implements Iterator<Member> {

    /** Provides the names of the members. */
    private final Iterator<String> names;

    /** Provides the values of the members, in the same order. */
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
   * Remembers the positions of names in a list, for a limited number of names. A position that is
   * found here may belong to another name with a similar hash code and has to be verified.
   */
  static class HashIndexTable {

    /** The number of slots, must be a power of two. */
    private static final int SIZE = 32;

    /** The mask that turns a byte into the unsigned number it stands for. */
    private static final int UNSIGNED = 0xff;

    /**
     * For every slot, the position of the name that was added last plus one, as an unsigned byte. 0
     * stands for an empty slot.
     */
    private final byte[] slots = new byte[SIZE];

    /**
     * Creates an empty table.
     */
    HashIndexTable() {
      // all slots are empty
    }

    /**
     * Creates a copy of a table.
     *
     * @param original
     *          the table to copy
     */
    HashIndexTable(final HashIndexTable original) {
      System.arraycopy(original.slots, 0, slots, 0, SIZE);
    }

    /**
     * Creates a table for the given names.
     *
     * @param names
     *          the names to add, in the order of their positions
     */
    HashIndexTable(final List<String> names) {
      int index = 0;
      for (String name : names) {
        add(name, index);
        index++;
      }
    }

    /**
     * Remembers the position of a name if it is small enough, or else forgets what is in its slot.
     *
     * @param name
     *          the name to add
     * @param index
     *          the position of the name
     */
    final void add(final String name, final int index) {
      slots[slotFor(name)] = index < UNSIGNED ? (byte)(index + 1) : 0;
    }

    /**
     * Forgets the given position and moves the positions behind it down by one. This compares signed
     * bytes: entries above 127 are negative and stay as they are. After removing members from a large
     * object, a slot can therefore hold a position behind the last member, and looking up a name with
     * this slot fails with an <code>IndexOutOfBoundsException</code>. Callers can observe this.
     *
     * @param index
     *          the position to remove
     */
    void remove(final int index) {
      int removed = index + 1;
      for (int slot = 0; slot < SIZE; slot++) {
        if (slots[slot] == removed) {
          slots[slot] = 0;
        } else if (slots[slot] > removed) {
          slots[slot]--;
        }
      }
    }

    /**
     * Returns the position that is remembered for a name.
     *
     * @param name
     *          the name to look for
     * @return a position that has to be verified, or -1 if there is none
     */
    int get(final String name) {
      return (slots[slotFor(name)] & UNSIGNED) - 1;
    }

    private static int slotFor(final String name) {
      return name.hashCode() & SIZE - 1;
    }

  }

}
