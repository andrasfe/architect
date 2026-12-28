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
 * Members can be added using the {@code add(String, ...)} methods which accept instances of
 * {@link JsonValue}, strings, primitive numbers, and boolean values. To modify certain values of an
 * object, use the {@code set(String, ...)} methods. Please note that the {@code add}
 * methods are faster than {@code set} as they do not search for existing members. On the other
 * hand, the {@code add} methods do not prevent adding multiple members with the same name.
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
 * {@code JsonObject} instance concurrently, while at least one of these threads modifies the
 * contents of this object, access to the instance must be synchronized externally. Failure to do so
 * may lead to an inconsistent state.
 * </p>
 * <p>
 * This class is <strong>not supposed to be extended</strong> by clients.
 * </p>
 */
public class JsonObject extends JsonValue implements Iterable<Member> {

  /** Keeps the serialized form compatible with earlier versions. */
  private static final long serialVersionUID = 7893417696836620753L;

  /** The index that stands for a name that does not exist. */
  private static final int NOT_FOUND = -1;

  /** The names of all members in document order. */
  private final List<String> names;

  /** The values of all members, each at the same position as its name. */
  private final List<JsonValue> values;

  /** Speeds up the search for a name. */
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
   *          the JSON object to get the initial contents from, must not be {@code null}
   */
  public JsonObject(final JsonObject object) {
    this(new ArrayList<>(requireObject(object).names), new ArrayList<>(object.values));
  }

  private JsonObject(final List<String> memberNames, final List<JsonValue> memberValues) {
    names = memberNames;
    values = memberValues;
    table = HashIndexTable.forNames(memberNames);
  }

  /**
   * Reads a JSON object from the given reader.
   * <p>
   * Characters are read in chunks and buffered internally, therefore wrapping an existing reader in
   * an additional {@code BufferedReader} does <strong>not</strong> improve reading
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
   * {@code UnsupportedOperationException}.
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
   * representation of the specified {@code int} value.
   * <p>
   * Like {@link #add(String, JsonValue)}, this method does not prevent duplicate names.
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
   * representation of the specified {@code long} value.
   * <p>
   * Like {@link #add(String, JsonValue)}, this method does not prevent duplicate names.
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
   * representation of the specified {@code float} value.
   * <p>
   * Like {@link #add(String, JsonValue)}, this method does not prevent duplicate names.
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
   * representation of the specified {@code double} value.
   * <p>
   * Like {@link #add(String, JsonValue)}, this method does not prevent duplicate names.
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
   * representation of the specified {@code boolean} value.
   * <p>
   * Like {@link #add(String, JsonValue)}, this method does not prevent duplicate names.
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
   * Like {@link #add(String, JsonValue)}, this method does not prevent duplicate names.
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
   * replace existing members, use the method {@code set(name, value)} instead. However,
   * <strong> <em>add</em> is much faster than <em>set</em></strong> (because it does not need to
   * search for existing members). Therefore <em>add</em> should be preferred when constructing new
   * objects.
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add, must not be {@code null}
   * @return the object itself, to enable method chaining
   */
  public JsonObject add(final String name, final JsonValue value) {
    requireMember(name, value);
    append(name, value);
    return this;
  }

  /**
   * Sets the value of the member with the specified name to the JSON representation of the
   * specified {@code int} value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method should only be used to modify existing
   * objects.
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
   * specified {@code long} value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method should only be used to modify existing
   * objects.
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
   * specified {@code float} value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method should only be used to modify existing
   * objects.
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
   * specified {@code double} value. If this object does not contain a member with this name, a
   * new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method should only be used to modify existing
   * objects.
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
   * specified {@code boolean} value. If this object does not contain a member with this name,
   * a new member is added at the end of the object. If this object contains multiple members with
   * this name, only the last one is changed.
   * <p>
   * Like {@link #set(String, JsonValue)}, this method should only be used to modify existing
   * objects.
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
   * Like {@link #set(String, JsonValue)}, this method should only be used to modify existing
   * objects.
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
   * object with members, the method {@code add(name, value)} should be preferred which is much
   * faster (as it does not need to search for existing members).
   * </p>
   *
   * @param name
   *          the name of the member to add
   * @param value
   *          the value of the member to add, must not be {@code null}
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
    Objects.requireNonNull(name, "name is null");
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
   * @return the value of the last member with the specified name, or {@code null} if this
   *         object does not contain a member with that name
   */
  public JsonValue get(final String name) {
    Objects.requireNonNull(name, "name is null");
    int index = indexOf(name);
    return index == NOT_FOUND ? null : values.get(index);
  }

  /**
   * Returns the {@code int} value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * {@code int}, an exception is thrown.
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
   * Returns the {@code long} value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * {@code long}, an exception is thrown.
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
   * Returns the {@code float} value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * {@code float}, an exception is thrown.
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
   * Returns the {@code double} value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON number or if it cannot be interpreted as Java
   * {@code double}, an exception is thrown.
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
   * Returns the {@code boolean} value of the member with the specified name in this object. If
   * this object does not contain a member with this name, the given default value is returned. If
   * this object contains multiple members with the given name, the last one will be picked. If this
   * member's value does not represent a JSON {@code true} or {@code false} value, an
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
   * Returns the {@code String} value of the member with the specified name in this object. If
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
   * Returns {@code true} if this object contains no members.
   *
   * @return {@code true} if this object contains no members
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
    Iterator<String> namesIterator = names.iterator();
    Iterator<JsonValue> valuesIterator = values.iterator();
    boolean hasNext = namesIterator.hasNext();
    while (hasNext) {
      writer.writeMemberName(namesIterator.next());
      writer.writeMemberSeparator();
      valuesIterator.next().write(writer);
      hasNext = namesIterator.hasNext();
      if (hasNext) {
        writer.writeObjectSeparator();
      }
    }
    writer.writeObjectClose();
  }

  /**
   * {@inheritDoc}
   *
   * @return always {@code true}
   */
  @Override
  public boolean isObject() {
    return true;
  }

  /**
   * {@inheritDoc}
   *
   * @return this object itself
   */
  @Override
  public JsonObject asObject() {
    return this;
  }

  /**
   * Returns a hash code that depends on the members of this object and their order.
   *
   * @return a hash code for this object
   */
  @Override
  public int hashCode() {
    return Objects.hash(names, values);
  }

  /**
   * Indicates whether a given object is "equal to" this JsonObject. An object is considered equal
   * if it is also a {@code JsonObject} and both objects contain the same members <em>in the same
   * order</em>.
   * <p>
   * If two JsonObjects are equal, they will also produce the same JSON output.
   * </p>
   *
   * @param object
   *          the object to be compared with this JsonObject
   * @return {@code true} if the specified object is equal to this JsonObject, {@code false}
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
    JsonObject other = (JsonObject)object;
    return names.equals(other.names) && values.equals(other.values);
  }

  /**
   * Finds the last member with the given name.
   *
   * @param name
   *          the name to look for
   * @return the index of the member, or -1 if there is no member with this name
   */
  int indexOf(final String name) {
    int index = table.get(name);
    if (index != NOT_FOUND && name.equals(names.get(index))) {
      return index;
    }
    return names.lastIndexOf(name);
  }

  private JsonObject unmodifiableView() {
    return new JsonObject(Collections.unmodifiableList(names), Collections.unmodifiableList(values));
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
    table = HashIndexTable.forNames(names);
  }

  private static void requireMember(final String name, final JsonValue value) {
    Objects.requireNonNull(name, "name is null");
    Objects.requireNonNull(value, "value is null");
  }

  private static JsonObject requireObject(final JsonObject object) {
    return Objects.requireNonNull(object, "object is null");
  }

  /**
   * Represents a member of a JSON object, a pair of a name and a value.
   */
  public static class Member {

    /** The name of this member. */
    private final String name;

    /** The value of this member. */
    private final JsonValue value;

    Member(final String memberName, final JsonValue memberValue) {
      name = memberName;
      value = memberValue;
    }

    /**
     * Returns the name of this member.
     *
     * @return the name of this member, never {@code null}
     */
    public String getName() {
      return name;
    }

    /**
     * Returns the value of this member.
     *
     * @return the value of this member, never {@code null}
     */
    public JsonValue getValue() {
      return value;
    }

    /**
     * Returns a hash code that depends on the name and the value of this member.
     *
     * @return a hash code for this member
     */
    @Override
    public int hashCode() {
      return Objects.hash(name, value);
    }

    /**
     * Indicates whether a given object is "equal to" this member. An object is considered equal if
     * it is also a {@code Member} and both members have the same name and the same value.
     *
     * @param object
     *          the object to be compared with this member
     * @return {@code true} if the specified object is equal to this member, {@code false} otherwise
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
   * Iterates over names and values in parallel, without allowing to remove them.
   */
  private static final class MemberIterator implements Iterator<Member> {

    /** Provides the names. */
    private final Iterator<String> names;

    /** Provides the value for each of the names. */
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
   * Maps names to the index of the member that has been added most recently with this name. This is
   * only a hint: different names may share a slot, and not every index can be stored. The caller has
   * to compare the name at the returned index.
   */
  static final class HashIndexTable {

    /** The number of slots, must be a power of two. */
    private static final int SLOTS = 32;

    /** The content of a slot that does not refer to a member. */
    private static final byte EMPTY = 0;

    /** Every slot holds an index incremented by one, as an unsigned byte. */
    private static final int MAX_ENTRY = 0xff;

    /** The slots, selected by the hash code of a name. */
    private final byte[] hashTable;

    HashIndexTable() {
      hashTable = new byte[SLOTS];
    }

    HashIndexTable(final HashIndexTable original) {
      hashTable = original.hashTable.clone();
    }

    /**
     * Creates a table for existing members.
     *
     * @param names
     *          the names of all members, in the order of the members
     * @return a table that contains the given names
     */
    static HashIndexTable forNames(final List<String> names) {
      HashIndexTable table = new HashIndexTable();
      int size = names.size();
      for (int index = 0; index < size; index++) {
        table.add(names.get(index), index);
      }
      return table;
    }

    /**
     * Stores the index of a member, or clears the slot if the index is too big.
     *
     * @param name
     *          the name of the member
     * @param index
     *          the index of the member
     */
    void add(final String name, final int index) {
      int entry = index + 1;
      hashTable[slotFor(name)] = entry > MAX_ENTRY ? EMPTY : (byte)entry;
    }

    /**
     * Forgets the member at the given index and moves its successors up by one. Only considers
     * entries up to {@link Byte#MAX_VALUE}, any higher ones remain as they are. The index that
     * {@link #get(String)} returns for such an entry is too high afterwards, and may even be beyond
     * the last member.
     *
     * @param index
     *          the index of the removed member
     */
    void remove(final int index) {
      int removed = index + 1;
      for (int slot = 0; slot < hashTable.length; slot++) {
        if (hashTable[slot] == removed) {
          hashTable[slot] = EMPTY;
        } else if (hashTable[slot] > removed) {
          hashTable[slot]--;
        }
      }
    }

    /**
     * Returns the index that has been stored for the given name or for another name that shares its
     * slot.
     *
     * @param name
     *          the name to look for
     * @return the stored index, or -1 if the slot is empty
     */
    int get(final String name) {
      return Byte.toUnsignedInt(hashTable[slotFor(name)]) - 1;
    }

    private static int slotFor(final String name) {
      return name.hashCode() & SLOTS - 1;
    }

  }

}
