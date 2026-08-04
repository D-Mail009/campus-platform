package com.campus.lostandfound.util;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class SensitiveWordUtils {

    private static final List<String> SENSITIVE_WORDS = Arrays.asList(
            "傻逼", "智障", "脑残", "废物", "垃圾",
            "fuck", "shit", "bitch", "asshole",
            "反动", "暴力", "恐怖", "赌博", "毒品",
            "作弊", "代考", "替考"
    );

    private static final Pattern SENSITIVE_PATTERN;

    static {
        StringBuilder patternBuilder = new StringBuilder();
        for (int i = 0; i < SENSITIVE_WORDS.size(); i++) {
            if (i > 0) {
                patternBuilder.append("|");
            }
            patternBuilder.append("\\b").append(Pattern.quote(SENSITIVE_WORDS.get(i))).append("\\b");
        }
        SENSITIVE_PATTERN = Pattern.compile(patternBuilder.toString(), Pattern.CASE_INSENSITIVE);
    }

    public static String filter(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        return SENSITIVE_PATTERN.matcher(content).replaceAll("***");
    }

    public static boolean containsSensitiveWord(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        return SENSITIVE_PATTERN.matcher(content).find();
    }

    public static List<String> getSensitiveWords() {
        return SENSITIVE_WORDS;
    }
}
