package com.the_tms.utils;

import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/**
 * Created by Amlan on 11/13/2017.
 */

public class XMLParser
{

    private static final String ns = null;
    public  HashMap myHashMap = new HashMap();

    public HashMap parse(InputStream in) throws XmlPullParserException, IOException
    {
        try
        {
            XmlPullParser parser = Xml.newPullParser();
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            parser.setInput(in, null);
            parser.nextTag();
            readPreferences(parser);
        }
        finally
        {
            in.close();
        }
        return  myHashMap;
    }

    private void readPreferences(XmlPullParser parser) throws XmlPullParserException, IOException
    {
        parser.require(XmlPullParser.START_TAG, ns, "map");
        while (parser.next() != XmlPullParser.END_DOCUMENT)
        {
            if (parser.getEventType() != XmlPullParser.START_TAG)
            {
                continue;
            }
            String node = parser.getName();
            if (node.equals("string"))
            {
                readName(parser);
            }
            else if (node.equals("int"))
            {
                readValueint(parser);
            }
            else if (node.equals("long"))
            {
                readValuelong(parser);
            }
            else if (node.equals("boolean"))
            {
                readValueBoolean(parser);
            }
            else if (node.equals("float"))
            {
                readValueFloat(parser);
            }
            else
            {
                skip(parser);
            }
        }
    }

    private void readName(XmlPullParser parser) throws IOException, XmlPullParserException
    {
        parser.require(XmlPullParser.START_TAG, ns, "string");
        //   String ValueData = parser.getAttributeValue(null, "value");
        String ValueKey = parser.getAttributeValue(null, "name");

        String name = readText(parser);
        parser.require(XmlPullParser.END_TAG, ns, "string");
        System.out.println("ValueData --> "+name +" "+"ValueKey ---> "+ValueKey);
        myHashMap.put(ValueKey,name);
        // System.out.println("Name --> "+name);
        //Set the Preference again after it is fetched
    }

    private String readText(XmlPullParser parser) throws IOException, XmlPullParserException
    {
        String result = "";
        if (parser.next() == XmlPullParser.TEXT)
        {
            result = parser.getText();
            parser.nextTag();
        }
        // System.out.println("Name --> "+result);
        return result;
    }

    private void readValueint(XmlPullParser parser) throws IOException, XmlPullParserException
    {
        parser.require(XmlPullParser.START_TAG, ns, "int");
        String ValueData = parser.getAttributeValue(null, "value");
        String ValueKey = parser.getAttributeValue(null, "name");
        System.out.println("ValueData --> "+ValueData +" "+"ValueKey ---> "+ValueKey);
        myHashMap.put(ValueKey,Integer.parseInt(ValueData));
        //Set the Preference again after it is fetched
    }

    private void readValuelong(XmlPullParser parser) throws IOException, XmlPullParserException
    {
        parser.require(XmlPullParser.START_TAG, ns, "long");
        String ValueData = parser.getAttributeValue(null, "value");
        String ValueKey = parser.getAttributeValue(null, "name");
        System.out.println("ValueData --> "+ValueData +" "+"ValueKey ---> "+ValueKey);
        myHashMap.put(ValueKey,Long.parseLong(ValueData));
        //Set the Preference again after it is fetched
    }
    private void readValueFloat(XmlPullParser parser) throws IOException, XmlPullParserException
    {
        parser.require(XmlPullParser.START_TAG, ns, "float");
        String ValueData = parser.getAttributeValue(null, "value");
        String ValueKey = parser.getAttributeValue(null, "name");
        System.out.println("ValueData --> "+ValueData +" "+"ValueKey ---> "+ValueKey);
        myHashMap.put(ValueKey,Float.parseFloat(ValueData));
        //Set the Preference again after it is fetched
    }
    private void readValueBoolean(XmlPullParser parser) throws IOException, XmlPullParserException
    {
        parser.require(XmlPullParser.START_TAG, ns, "boolean");
        String ValueData = parser.getAttributeValue(null, "value");
        String ValueKey = parser.getAttributeValue(null, "name");
        System.out.println("ValueData --> "+ValueData +" "+"ValueKey ---> "+ValueKey);
        myHashMap.put(ValueKey,Boolean.parseBoolean(ValueData));
        //Set the Preference again after it is fetched
    }

    private void skip(XmlPullParser parser) throws XmlPullParserException, IOException
    {
        if (parser.getEventType() != XmlPullParser.START_TAG)
        {
            throw new IllegalStateException();
        }
        int depth = 1;
        while (depth != 0)
        {
            switch (parser.next())
            {
                case XmlPullParser.END_TAG:
                    depth--;
                    break;
                case XmlPullParser.START_TAG:
                    depth++;
                    break;
            }
        }
    }

}
