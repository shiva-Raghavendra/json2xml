package com.example.json2xml;

import java.io.File;

public class Main {
    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: java -jar json2xml.jar <input.json> <output.xml>");
            return;
        }

        File input = new File(args[0]);
        File output = new File(args[1]);

        XMLJSONConverterI converter = ConverterFactory.createXMLJSONConverter();
        try {
            converter.convertJSONtoXML(input, output);
            System.out.println("Conversion successful! Output saved to " + output.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
