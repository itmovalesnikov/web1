package com.github.itmovalesnikov.web1;

import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class HttpWriter {
    public static void write(OutputStream out, int statusCode, String reasonPhrase, String contentType, byte[] body) {
        if (out == null)
            return;

        if (reasonPhrase == null)
            reasonPhrase = "";
        if (contentType == null)
            contentType = "text/plain";
        if (body == null)
            body = new byte[0];

        StringBuilder headers = new StringBuilder();
        headers.append("HTTP/1.1 ").append(statusCode).append(" ").append(reasonPhrase).append("\r\n");
        headers.append("Content-Type: ").append(contentType).append("\r\n");
        headers.append("Content-Length: ").append(body.length).append("\r\n");
        headers.append("\r\n");

        try {
            out.write(headers.toString().getBytes(StandardCharsets.UTF_8));
            out.write(body);
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}