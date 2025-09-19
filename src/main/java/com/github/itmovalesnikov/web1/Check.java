package com.github.itmovalesnikov.web1;

import java.math.BigDecimal;

public class Check {

    public static boolean check(BigDecimal x, BigDecimal y, BigDecimal r) throws ClientException {
        checkBounds(x, y, r);
        if (x.compareTo(new BigDecimal(0)) >= 0 && y.compareTo(new BigDecimal(0)) >= 0) { // 0-90
            return x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;
        } else if (x.compareTo(new BigDecimal(0)) < 0 && y.compareTo(new BigDecimal(0)) > 0) { // 90-180
            return false;
        } else if (x.compareTo(new BigDecimal(0)) < 0 && y.compareTo(new BigDecimal(0)) >= 0) { // 180-270
            return x.add(y.multiply(new BigDecimal(2))).compareTo(r.negate()) >= 0;
        } else { // 270 -360
            return x.compareTo(r.divide(new BigDecimal(2))) < 0 && y.compareTo(r.negate()) >= 0;
        }
    }

    private static void checkBounds(BigDecimal x, BigDecimal y, BigDecimal r) throws ClientException {
        if (!isInteger(x) || x.compareTo(new BigDecimal(-4)) == -1 || x.compareTo(new BigDecimal(4)) == 1) {
            throw new ClientException("X out of range");
        }
        if (y.compareTo(new BigDecimal(-3)) == -1 || y.compareTo(new BigDecimal(5)) == 1) {
            throw new ClientException("Y out of range");
        }
        if (r.compareTo(new BigDecimal(2)) == -1 || r.compareTo(new BigDecimal(5)) == 1) {
            throw new ClientException("R out of range");
        }
    }

    public static boolean isInteger(BigDecimal number) {
        return number.stripTrailingZeros().scale() <= 0;
    }

    public static boolean check(double x, double y, double r) throws ClientException {
        checkBounds(x, y, r);
        if (x >= 0 && y >= 0) { // 0-90
            return x * x + y * y <= r * r;
        } else if (x < 0 && y > 0) { // 90-180
            return false;
        } else if (x < 0 && y <= 0) { // 180-270
            return x + 2 * y >= -r;
        } else { // 270 -360
            return x < r / 2 && y >= -r;
        }
    }

    private static void checkBounds(double x, double y, double r) throws ClientException {
        if (x != Math.floor(x) || x < -4 || x > 4) {
            throw new ClientException("X out of range");
        }
        if (y < -3 || y > 5) {
            throw new ClientException("Y out of range");
        }
        if (r < 2 || r > 5) {
            throw new ClientException("R out of range");
        }
    }
}
