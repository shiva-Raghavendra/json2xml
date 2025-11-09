package com.example.json2xml;

public class ConverterFactory {
    public static XMLJSONConverterI createXMLJSONConverter() {
        return new JSONToXMLConverter();
    }
}
