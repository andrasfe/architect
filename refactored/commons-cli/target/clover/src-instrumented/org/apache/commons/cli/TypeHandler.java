/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ *//**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.cli;

import java.io.File;

import java.net.MalformedURLException;
import java.net.URL;

import java.util.Date;

/**
 * This is a temporary implementation. TypeHandler will handle the
 * pluggableness of OptionTypes and it will direct all of these types
 * of conversion functionalities to ConvertUtils component in Commons
 * already. BeanUtils I think.
 *
 * @version $Id: TypeHandler.java 1677452 2015-05-03 17:10:00Z ggregory $
 */
public class TypeHandler
{public static class __CLR5_1_115r15rmxfs93zg{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,1573,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /**
     * Returns the <code>Object</code> of type <code>obj</code>
     * with the value of <code>str</code>.
     *
     * @param str the command line value
     * @param obj the type of argument
     * @return The instance of <code>obj</code> initialised with
     * the value of <code>str</code>.
     * @throws ParseException if the value creation for the given object type failed
     */
    public static Object createValue(String str, Object obj) throws ParseException
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1503);
        __CLR5_1_115r15rmxfs93zg.R.inc(1504);return createValue(str, (Class<?>) obj);
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Returns the <code>Object</code> of type <code>clazz</code>
     * with the value of <code>str</code>.
     *
     * @param str the command line value
     * @param clazz the type of argument
     * @return The instance of <code>clazz</code> initialised with
     * the value of <code>str</code>.
     * @throws ParseException if the value creation for the given class failed
     */
    public static Object createValue(String str, Class<?> clazz) throws ParseException
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1505);
        __CLR5_1_115r15rmxfs93zg.R.inc(1506);if ((((PatternOptionBuilder.STRING_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1507)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1508)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1509);return str;
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1510);if ((((PatternOptionBuilder.OBJECT_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1511)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1512)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1513);return createObject(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1514);if ((((PatternOptionBuilder.NUMBER_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1515)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1516)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1517);return createNumber(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1518);if ((((PatternOptionBuilder.DATE_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1519)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1520)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1521);return createDate(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1522);if ((((PatternOptionBuilder.CLASS_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1523)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1524)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1525);return createClass(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1526);if ((((PatternOptionBuilder.FILE_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1527)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1528)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1529);return createFile(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1530);if ((((PatternOptionBuilder.EXISTING_FILE_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1531)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1532)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1533);return createFile(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1534);if ((((PatternOptionBuilder.FILES_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1535)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1536)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1537);return createFiles(str);
        }
        }else {__CLR5_1_115r15rmxfs93zg.R.inc(1538);if ((((PatternOptionBuilder.URL_VALUE == clazz)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1539)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1540)==0&false)))
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1541);return createURL(str);
        }
        }else
        {{
            __CLR5_1_115r15rmxfs93zg.R.inc(1542);return null;
        }
    }}}}}}}}}}finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
      * Create an Object from the classname and empty constructor.
      *
      * @param classname the argument value
      * @return the initialised object
      * @throws ParseException if the class could not be found or the object could not be created
      */
    public static Object createObject(String classname) throws ParseException
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1543);
        __CLR5_1_115r15rmxfs93zg.R.inc(1544);Class<?> cl;

        __CLR5_1_115r15rmxfs93zg.R.inc(1545);try
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1546);cl = Class.forName(classname);
        }
        catch (ClassNotFoundException cnfe)
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1547);throw new ParseException("Unable to find the class: " + classname);
        }
        
        __CLR5_1_115r15rmxfs93zg.R.inc(1548);try
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1549);return cl.newInstance();
        }
        catch (Exception e)
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1550);throw new ParseException(e.getClass().getName() + "; Unable to create an instance of: " + classname);
        }
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Create a number from a String. If a . is present, it creates a
     * Double, otherwise a Long.
     *
     * @param str the value
     * @return the number represented by <code>str</code>
     * @throws ParseException if <code>str</code> is not a number
     */
    public static Number createNumber(String str) throws ParseException
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1551);
        __CLR5_1_115r15rmxfs93zg.R.inc(1552);try
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1553);if ((((str.indexOf('.') != -1)&&(__CLR5_1_115r15rmxfs93zg.R.iget(1554)!=0|true))||(__CLR5_1_115r15rmxfs93zg.R.iget(1555)==0&false)))
            {{
                __CLR5_1_115r15rmxfs93zg.R.inc(1556);return Double.valueOf(str);
            }
            }__CLR5_1_115r15rmxfs93zg.R.inc(1557);return Long.valueOf(str);
        }
        catch (NumberFormatException e)
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1558);throw new ParseException(e.getMessage());
        }
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Returns the class whose name is <code>classname</code>.
     *
     * @param classname the class name
     * @return The class if it is found
     * @throws ParseException if the class could not be found
     */
    public static Class<?> createClass(String classname) throws ParseException
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1559);
        __CLR5_1_115r15rmxfs93zg.R.inc(1560);try
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1561);return Class.forName(classname);
        }
        catch (ClassNotFoundException e)
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1562);throw new ParseException("Unable to find the class: " + classname);
        }
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Returns the date represented by <code>str</code>.
     * <p>
     * This method is not yet implemented and always throws an
     * {@link UnsupportedOperationException}.
     *
     * @param str the date string
     * @return The date if <code>str</code> is a valid date string,
     * otherwise return null.
     * @throws UnsupportedOperationException always
     */
    public static Date createDate(String str)
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1563);
        __CLR5_1_115r15rmxfs93zg.R.inc(1564);throw new UnsupportedOperationException("Not yet implemented");
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Returns the URL represented by <code>str</code>.
     *
     * @param str the URL string
     * @return The URL in <code>str</code> is well-formed
     * @throws ParseException if the URL in <code>str</code> is not well-formed
     */
    public static URL createURL(String str) throws ParseException
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1565);
        __CLR5_1_115r15rmxfs93zg.R.inc(1566);try
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1567);return new URL(str);
        }
        catch (MalformedURLException e)
        {
            __CLR5_1_115r15rmxfs93zg.R.inc(1568);throw new ParseException("Unable to parse the URL: " + str);
        }
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Returns the File represented by <code>str</code>.
     *
     * @param str the File location
     * @return The file represented by <code>str</code>.
     */
    public static File createFile(String str)
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1569);
        __CLR5_1_115r15rmxfs93zg.R.inc(1570);return new File(str);
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}

    /**
     * Returns the File[] represented by <code>str</code>.
     * <p>
     * This method is not yet implemented and always throws an
     * {@link UnsupportedOperationException}.
     *
     * @param str the paths to the files
     * @return The File[] represented by <code>str</code>.
     * @throws UnsupportedOperationException always
     */
    public static File[] createFiles(String str)
    {try{__CLR5_1_115r15rmxfs93zg.R.inc(1571);
        // to implement/port:
        //        return FileW.findFiles(str);
        __CLR5_1_115r15rmxfs93zg.R.inc(1572);throw new UnsupportedOperationException("Not yet implemented");
    }finally{__CLR5_1_115r15rmxfs93zg.R.flushNeeded();}}
}
