package com.example.bankcards.util;

public final class CardNumberMasker {

    private CardNumberMasker() {
    }

    public static String mask(String lastFour) {
        String digits = lastFour == null ? "" : lastFour.trim();
        if (digits.length() != 4) {
            return "**** **** **** ????";
        }
        return "**** **** **** " + digits;
    }
}
