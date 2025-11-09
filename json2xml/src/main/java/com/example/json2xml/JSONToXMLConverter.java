package com.example.json2xml;

import com.google.gson.*;
import java.io.*;
import java.util.Map;

public class JSONToXMLConverter implements XMLJSONConverterI {
    @Override
    public void convertJSONtoXML(File input, File output) throws IOException {
        if (!input.exists()) throw new IllegalArgumentException("Input file not found!");

        JsonElement root;
        try (Reader reader = new InputStreamReader(new FileInputStream(input), "UTF-8")) {
            root = JsonParser.parseReader(reader);
        }

        if (!root.isJsonObject() && !root.isJsonArray())
            throw new IllegalArgumentException("Top-level JSON must be object or array!");

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");

        if (root.isJsonObject()) xml.append(parseObject(root.getAsJsonObject(), 0, null));
        else xml.append(parseArray(root.getAsJsonArray(), 0, null));

        try (Writer w = new OutputStreamWriter(new FileOutputStream(output), "UTF-8")) {
            w.write(xml.toString());
        }
    }
    private String parseObject(JsonObject obj, int indent, String nameAttr) {
        StringBuilder sb = new StringBuilder();
        String space = "  ".repeat(indent);
        if (nameAttr != null) sb.append(space).append("<object name=\"").append(escape(nameAttr)).append("\">\n");
        else sb.append(space).append("<object>\n");

        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            sb.append(parseValue(entry.getValue(), indent + 1, entry.getKey()));
        }

        sb.append(space).append("</object>\n");
        return sb.toString();
    }
    private String parseArray(JsonArray arr, int indent, String nameAttr) {
        StringBuilder sb = new StringBuilder();
        String space = "  ".repeat(indent);
        if (nameAttr != null) sb.append(space).append("<array name=\"").append(escape(nameAttr)).append("\">\n");
        else sb.append(space).append("<array>\n");

        for (JsonElement e : arr) sb.append(parseValue(e, indent + 1, null));

        sb.append(space).append("</array>\n");
        return sb.toString();
    }
    private String parseValue(JsonElement e, int indent, String name) {
        String space = "  ".repeat(indent);
        if (e.isJsonObject()) return parseObject(e.getAsJsonObject(), indent, name);
        else if (e.isJsonArray()) return parseArray(e.getAsJsonArray(), indent, name);
        else if (e.isJsonNull()) {
            return name != null ? space + "<null name=\"" + escape(name) + "\"/>\n" : space + "<null/>\n";
        } else {
            JsonPrimitive p = e.getAsJsonPrimitive();
            String tag, value = escape(p.getAsString());
            if (p.isBoolean()) tag = "boolean";
            else if (p.isNumber()) tag = "number";
            else tag = "string";
            if (name != null)
                return space + "<" + tag + " name=\"" + escape(name) + "\">" + value + "</" + tag + ">\n";
            else
                return space + "<" + tag + ">" + value + "</" + tag + ">\n";
        }
    }
    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
