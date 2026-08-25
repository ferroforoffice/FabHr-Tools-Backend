package com.fabhr.compliancechecker.util;

import java.math.BigDecimal;

/**
 * Converts a BigDecimal amount to Indian English words.
 * e.g. 524498 → "Rupees Five Lakh Twenty-Four Thousand Four Hundred Ninety-Eight Only"
 */
public class NumberToWordsUtil {

    private static final String[] ONES = {
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
    };
    private static final String[] TENS = {
            "", "", "Twenty", "Thirty", "Forty", "Fifty",
            "Sixty", "Seventy", "Eighty", "Ninety"
    };

    public static String convert(BigDecimal amount) {
        long value = amount.longValue();
        if (value == 0) return "Rupees Zero Only";
        return "Rupees " + convertIndian(value) + " Only";
    }

    private static String convertIndian(long n) {
        if (n == 0) return "";
        StringBuilder result = new StringBuilder();
        long crore = n / 10_000_000;
        n %= 10_000_000;
        long lakh = n / 100_000;
        n %= 100_000;
        long thousand = n / 1_000;
        n %= 1_000;
        long hundred = n / 100;
        n %= 100;

        if (crore > 0)   result.append(belowHundred(crore)).append(" Crore ");
        if (lakh > 0)    result.append(belowHundred(lakh)).append(" Lakh ");
        if (thousand > 0) result.append(belowHundred(thousand)).append(" Thousand ");
        if (hundred > 0) result.append(ONES[(int) hundred]).append(" Hundred ");
        if (n > 0)       result.append(belowHundred(n));

        return result.toString().trim();
    }

    private static String belowHundred(long n) {
        if (n < 20) return ONES[(int) n];
        return TENS[(int) (n / 10)] + (n % 10 != 0 ? "-" + ONES[(int) (n % 10)] : "");
    }
}
