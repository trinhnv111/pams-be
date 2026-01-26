package com.smart.client.i18n;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import com.smart.client.utils.Const;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration
public class MessageSourceConfiguration {

    private static String messageBundleFileStatic;

    @Bean
    public static ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames(String.format("%s:%s", Const.FILE_PATH, messageBundleFileStatic), Const.MESSAGE_DEFAULT_PATH);
        messageSource.setCacheSeconds(10);
        messageSource.setDefaultLocale(Locale.of(Const.LANGUAGE_VI));
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messageSource;
    }

    @Value("${custom.message.bundle.path}")
    public void setMessageBundleFile(String messageBundleFile) {
        MessageSourceConfiguration.messageBundleFileStatic = messageBundleFile;
    }

}
