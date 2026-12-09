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
{public static class __CLR5_1_1132132mxfqcnyp{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,1476,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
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
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1406);
        __CLR5_1_1132132mxfqcnyp.R.inc(1407);return createValue(str, (Class<?>) obj);
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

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
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1408);
        __CLR5_1_1132132mxfqcnyp.R.inc(1409);if ((((PatternOptionBuilder.STRING_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1410)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1411)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1412);return str;
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1413);if ((((PatternOptionBuilder.OBJECT_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1414)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1415)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1416);return createObject(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1417);if ((((PatternOptionBuilder.NUMBER_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1418)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1419)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1420);return createNumber(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1421);if ((((PatternOptionBuilder.DATE_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1422)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1423)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1424);return createDate(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1425);if ((((PatternOptionBuilder.CLASS_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1426)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1427)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1428);return createClass(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1429);if ((((PatternOptionBuilder.FILE_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1430)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1431)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1432);return createFile(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1433);if ((((PatternOptionBuilder.EXISTING_FILE_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1434)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1435)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1436);return createFile(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1437);if ((((PatternOptionBuilder.FILES_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1438)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1439)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1440);return createFiles(str);
        }
        }else {__CLR5_1_1132132mxfqcnyp.R.inc(1441);if ((((PatternOptionBuilder.URL_VALUE == clazz)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1442)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1443)==0&false)))
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1444);return createURL(str);
        }
        }else
        {{
            __CLR5_1_1132132mxfqcnyp.R.inc(1445);return null;
        }
    }}}}}}}}}}finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

    /**
      * Create an Object from the classname and empty constructor.
      *
      * @param classname the argument value
      * @return the initialised object
      * @throws ParseException if the class could not be found or the object could not be created
      */
    public static Object createObject(String classname) throws ParseException
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1446);
        __CLR5_1_1132132mxfqcnyp.R.inc(1447);Class<?> cl;

        __CLR5_1_1132132mxfqcnyp.R.inc(1448);try
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1449);cl = Class.forName(classname);
        }
        catch (ClassNotFoundException cnfe)
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1450);throw new ParseException("Unable to find the class: " + classname);
        }
        
        __CLR5_1_1132132mxfqcnyp.R.inc(1451);try
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1452);return cl.newInstance();
        }
        catch (Exception e)
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1453);throw new ParseException(e.getClass().getName() + "; Unable to create an instance of: " + classname);
        }
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

    /**
     * Create a number from a String. If a . is present, it creates a
     * Double, otherwise a Long.
     *
     * @param str the value
     * @return the number represented by <code>str</code>
     * @throws ParseException if <code>str</code> is not a number
     */
    public static Number createNumber(String str) throws ParseException
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1454);
        __CLR5_1_1132132mxfqcnyp.R.inc(1455);try
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1456);if ((((str.indexOf('.') != -1)&&(__CLR5_1_1132132mxfqcnyp.R.iget(1457)!=0|true))||(__CLR5_1_1132132mxfqcnyp.R.iget(1458)==0&false)))
            {{
                __CLR5_1_1132132mxfqcnyp.R.inc(1459);return Double.valueOf(str);
            }
            }__CLR5_1_1132132mxfqcnyp.R.inc(1460);return Long.valueOf(str);
        }
        catch (NumberFormatException e)
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1461);throw new ParseException(e.getMessage());
        }
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

    /**
     * Returns the class whose name is <code>classname</code>.
     *
     * @param classname the class name
     * @return The class if it is found
     * @throws ParseException if the class could not be found
     */
    public static Class<?> createClass(String classname) throws ParseException
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1462);
        __CLR5_1_1132132mxfqcnyp.R.inc(1463);try
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1464);return Class.forName(classname);
        }
        catch (ClassNotFoundException e)
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1465);throw new ParseException("Unable to find the class: " + classname);
        }
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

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
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1466);
        __CLR5_1_1132132mxfqcnyp.R.inc(1467);throw new UnsupportedOperationException("Not yet implemented");
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

    /**
     * Returns the URL represented by <code>str</code>.
     *
     * @param str the URL string
     * @return The URL in <code>str</code> is well-formed
     * @throws ParseException if the URL in <code>str</code> is not well-formed
     */
    public static URL createURL(String str) throws ParseException
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1468);
        __CLR5_1_1132132mxfqcnyp.R.inc(1469);try
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1470);return new URL(str);
        }
        catch (MalformedURLException e)
        {
            __CLR5_1_1132132mxfqcnyp.R.inc(1471);throw new ParseException("Unable to parse the URL: " + str);
        }
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

    /**
     * Returns the File represented by <code>str</code>.
     *
     * @param str the File location
     * @return The file represented by <code>str</code>.
     */
    public static File createFile(String str)
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1472);
        __CLR5_1_1132132mxfqcnyp.R.inc(1473);return new File(str);
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}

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
    {try{__CLR5_1_1132132mxfqcnyp.R.inc(1474);
        // to implement/port:
        //        return FileW.findFiles(str);
        __CLR5_1_1132132mxfqcnyp.R.inc(1475);throw new UnsupportedOperationException("Not yet implemented");
    }finally{__CLR5_1_1132132mxfqcnyp.R.flushNeeded();}}
}
