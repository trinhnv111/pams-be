package com.smart.client.i18n;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import com.smart.client.utils.Const;

import java.util.Locale;

@Component
public class LanguageResolver extends AcceptHeaderLocaleResolver {

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String language = request.getHeader("Accept-Language");
        if (StringUtils.isBlank(language)) {
            return Locale.of(Const.LANGUAGE_VI);
        }
        return Locale.forLanguageTag(language);
    }

}