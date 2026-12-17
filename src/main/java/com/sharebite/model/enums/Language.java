package com.sharebite.model.enums;

import java.util.Locale;

/**
 * Supported runtime UI and Chatbot languages.
 */
public enum Language {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी (Hindi)"),
    KANNADA("kn", "ಕನ್ನಡ (Kannada)"),
    TELUGU("te", "తెలుగు (Telugu)"),
    TAMIL("ta", "தமிழ் (Tamil)"),
    MARATHI("mr", "मराठी (Marathi)");

    private final String code;
    private final String nativeName;

    Language(String code, String nativeName) {
        this.code = code;
        this.nativeName = nativeName;
    }

    public String getCode() {
        return code;
    }

    public String getNativeName() {
        return nativeName;
    }

    public Locale toLocale() {
        return Locale.forLanguageTag(code);
    }

    public static Language fromCode(String code) {
        if (code == null) {
            return ENGLISH;
        }
        for (Language lang : values()) {
            if (lang.code.equalsIgnoreCase(code.trim())) {
                return lang;
            }
        }
        return ENGLISH;
    }

    @Override
    public String toString() {
        return nativeName;
    }
}
