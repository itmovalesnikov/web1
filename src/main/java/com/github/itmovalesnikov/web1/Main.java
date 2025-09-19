package com.github.itmovalesnikov.web1;

import com.fastcgi.FCGIInterface;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {
    public static void main(String[] args) {
        if (!System.getProperties().containsKey("FCGI_PORT")) {
            if (args.length > 0) {
                System.setProperty("FCGI_PORT", args[0]);
            } else {
                throw new RuntimeException("required select port");
            }
        }

        Logger logger = Logger.getLogger(Main.class.getName());
        FileHandler fileHandler;
        try {
            fileHandler = new FileHandler("log.txt", true);
        } catch (SecurityException e) {
            throw new RuntimeException(e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
        fileHandler.setFormatter(new SimpleFormatter());
        logger.addHandler(fileHandler);

        var fcgi = new FCGIInterface();
        while (fcgi.FCGIaccept() >= 0) {
            try {
                var path = (String) System.getProperties().get("PATH_INFO");
                if (path.equals("/check")) {
                    checkPoint();
                } else if (path.equals("/time")) {
                    getTime();
                } else {
                    throw new ClientException("Wrong path: " + path);
                }
            } catch (NumberFormatException | ClientException e) {
                HttpWriter.write(
                        System.out,
                        400,
                        "Bad Request",
                        "application/json",
                        new JsonBuilder()
                                .add("error", e.getMessage())
                                .build().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                HttpWriter.write(
                        System.out,
                        500,
                        "Internal error",
                        "application/json",
                        new JsonBuilder()
                                .add("error", "Internal IO exception")
                                .build().getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    private static void getTime() throws ClientException, IOException {
        HttpWriter.write(
                System.out,
                200,
                "OK",
                "application/json",
                new JsonBuilder()
                        .add("now", DateTimeFormatter.ISO_INSTANT.format(Instant.now()))
                        .build().getBytes(StandardCharsets.UTF_8));
    }

    private static void checkPoint() throws ClientException, IOException {
        var method = (String) System.getProperties().get("REQUEST_METHOD");
        if (!method.equals("POST")) {
            throw new ClientException("Wrong method: " + method);
        }

        var contentType = (String) System.getProperties().get("CONTENT_TYPE");
        if (!contentType.equals("application/x-www-form-urlencoded")) {
            throw new ClientException("Wrong content type: " + contentType);
        }

        var form = Utils.readAllStream(System.in);
        var map = FormParser.parse(form);

        if (!map.containsKey("x")) {
            throw new ClientException("Missing X param");
        }
        if (!map.containsKey("y")) {
            throw new ClientException("Missing Y param");
        }
        if (!map.containsKey("r")) {
            throw new ClientException("Missing R param");
        }

        BigDecimal x = new BigDecimal(map.get("x"));
        BigDecimal y = new BigDecimal(map.get("y"));
        BigDecimal r = new BigDecimal(map.get("r"));

        long startTime = System.nanoTime();
        boolean result = Check.check(x, y, r);
        long duration = System.nanoTime() - startTime;
        String now = DateTimeFormatter.ISO_INSTANT.format(Instant.now());

        HttpWriter.write(
                System.out,
                200,
                "OK",
                "application/json",
                new JsonBuilder()
                        .add("result", result)
                        .add("duration", duration)
                        .add("now", now)
                        .build().getBytes(StandardCharsets.UTF_8));
    }

}