package com.github.itmovalesnikov.web1;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class FormParser {
    public static Map<String, String> parse(String input) throws ClientException {
        Map<String, String> result = new HashMap<>();
        if (input == null || input.isEmpty())
            return result;
        String[] pairs = input.split("&");
        for (String pair : pairs) {
            String[] keyAndValue = pair.split("=", 2);
            if (keyAndValue.length > 2) {
                throw new ClientException("Invalid form");
            }
            String key = URLDecoder.decode(keyAndValue[0].trim(), StandardCharsets.UTF_8);
            String value = keyAndValue.length > 1 ? URLDecoder.decode(keyAndValue[1].trim(), StandardCharsets.UTF_8)
                    : "";
            result.put(key, value);
        }
        return result;
    }
}