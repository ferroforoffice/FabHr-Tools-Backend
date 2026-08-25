package com.fabhr.offerletter.service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

final class OfferLetterFormatter {

    private static final DecimalFormat MONEY = moneyFormat();

    private OfferLetterFormatter() {}

    static String formatMoney(Double value) {
        if (value == null) {
            return "";
        }
        return MONEY.format(value);
    }

    static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static DecimalFormat moneyFormat() {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("en-IN"));
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        format.setGroupingUsed(true);
        return format;
    }
}
