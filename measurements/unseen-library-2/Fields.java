import com.eclipsesource.json.*;
import java.io.*;
/** The serialized fields of each class named; and writes or reads saved values. */
public class Fields { public static void main(String[] a) throws Exception {
  if (a[0].equals("fields")) { for (int i = 1; i < a.length; i++) { ObjectStreamClass c = ObjectStreamClass.lookup(Class.forName(a[i])); if (c == null) continue;
      StringBuilder b = new StringBuilder(a[i] + " uid=" + c.getSerialVersionUID()); for (ObjectStreamField f : c.getFields()) b.append(" ").append(f.getName()).append(":").append(f.getTypeString() == null ? f.getTypeCode() : f.getTypeString()); System.out.println(b); } }
  else { JsonObject o = (JsonObject) Json.parse("{\"a\":[1,2.5,\"x\",true,false,null,{}],\"b\":{\"c\":[]},\"a\":\"last\"}"); for (int i = 0; i < 300; i++) o.add("k" + i, i);
    Exception[] e = new Exception[1]; try { Json.parse("[1,\n x"); } catch (ParseException x) { e[0] = x; }
    Object[] all = {o, o.get("b"), Json.array(1, 2), Json.value("s"), Json.value(3), Json.TRUE, Json.FALSE, Json.NULL, JsonObject.unmodifiableObject(new JsonObject().add("z", 1)), JsonArray.unmodifiableArray(Json.array("q"))};
    if (a[0].equals("write")) { try (ObjectOutputStream s = new ObjectOutputStream(new FileOutputStream(a[1]))) { for (Object x : all) s.writeObject(x); }
      try (ObjectOutputStream s = new ObjectOutputStream(new ByteArrayOutputStream())) { s.writeObject(e[0]); System.out.println("exception saved"); } catch (IOException x) { System.out.println("exception " + x.getClass().getName()); } }
    else try (ObjectInputStream s = new ObjectInputStream(new FileInputStream(a[1]))) { for (Object x : all) { JsonValue v = (JsonValue) s.readObject(); System.out.println(v.equals(x) + " " + v + " " + v.isTrue() + v.isFalse() + v.isNull() + (v.isObject() ? " " + v.asObject().get("a") + v.asObject().get("k299") + v.asObject().get("z") : ""));
      try { if (v.isObject()) v.asObject().add("n", 1); if (v.isArray()) v.asArray().add(1); System.out.println("open"); } catch (UnsupportedOperationException u) { System.out.println("closed"); } } } } } }
