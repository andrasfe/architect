import java.io.*;
/** The serialized fields of each class named, and with a file: writes or reads one saved format and record. */
public class Fields { public static void main(String[] a) throws Exception {
  if (a[0].equals("fields")) { for (int i = 1; i < a.length; i++) { ObjectStreamClass c = ObjectStreamClass.lookup(Class.forName(a[i])); if (c == null) continue;
      StringBuilder b = new StringBuilder(a[i] + " uid=" + c.getSerialVersionUID()); for (ObjectStreamField f : c.getFields()) b.append(" ").append(f.getName()).append(":").append(f.getTypeString() == null ? f.getTypeCode() : f.getTypeString()); System.out.println(b); } }
  else { org.apache.commons.csv.CSVFormat f = org.apache.commons.csv.CSVFormat.EXCEL.withHeader("a", "b").withNullString("N").withQuoteMode(org.apache.commons.csv.QuoteMode.ALL).withCommentMarker('#').withHeaderComments("x");
    if (a[0].equals("write")) try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(a[1]))) { o.writeObject(f); o.writeObject(f.parse(new StringReader("#c\n1,2\n")).getRecords().get(0)); }
    else try (ObjectInputStream i = new ObjectInputStream(new FileInputStream(a[1]))) { Object g = i.readObject(); org.apache.commons.csv.CSVRecord r = (org.apache.commons.csv.CSVRecord) i.readObject(); System.out.println(g.equals(f) + " " + g + " " + r + " " + r.get("b") + " " + r.toMap()); } } } }
