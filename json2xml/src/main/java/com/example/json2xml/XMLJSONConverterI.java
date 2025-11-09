package com.example.json2xml;

import java.io.File;
import java.io.IOException;

public interface XMLJSONConverterI {
    void convertJSONtoXML(File input, File output) throws IOException, IllegalArgumentException;
}
