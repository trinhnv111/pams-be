package com.smart.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtil {

  public static final String EMPTY_STRING = "";

  public static final String STR_PERCENT = "%";

  public static boolean isEmpty(String str) {
    return str == null || str.trim().isEmpty();
  }

  public static String trim(String str) {
    return str == null ? EMPTY_STRING : str.trim();
  }

  public static String concatPercent(String str) {
    return isEmpty(str) ? EMPTY_STRING : STR_PERCENT + trim(str) + STR_PERCENT;
  }
}
