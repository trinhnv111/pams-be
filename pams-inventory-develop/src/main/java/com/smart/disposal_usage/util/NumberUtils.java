package com.smart.disposal_usage.util;

import org.apache.logging.log4j.util.Strings;

import java.util.ArrayList;
import java.util.List;

public class NumberUtils {

    public static List<Integer> textToNumber(String text, String separator) {
        if (Strings.isNotBlank(text) && Strings.isNotBlank(separator)) {
            try {
                var list = new ArrayList<Integer>();
                var listText = text.split(separator);
                for (String s : listText) {
                    list.add(Integer.parseInt(s));
                }
                return list;
            } catch (Exception e) {
                //todo
            }
        }
        return new ArrayList<>();
    }

    public static Long integerToLong(Integer numbers) {
        return numbers == null ? null : numbers.longValue();
    }

    public static Integer longToInteger(Long numbers) {
        return numbers == null ? null : numbers.intValue();
    }
}
