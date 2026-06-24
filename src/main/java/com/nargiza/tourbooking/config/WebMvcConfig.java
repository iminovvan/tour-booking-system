package com.nargiza.tourbooking.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.MessageSource;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.extras.springsecurity6.dialect.SpringSecurityDialect;

import java.util.Locale;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.nargiza.tourbooking.controller")
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * Creates the message source used to load application text from message property files.
     *
     * @return a message source configured to use the {@code messages} resource bundle with UTF-8 encoding
     */
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding("UTF-8");
        return source;
    }

    /**
     * Creates the resolver that stores the selected language in the user's session.
     *
     * @return a locale resolver with English as the default language
     */
    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver resolver = new SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    /**
     * Creates the interceptor that changes the current language from the {@code lang} request parameter.
     *
     * @return a locale change interceptor configured to use the {@code lang} parameter
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    /**
     * Creates the Thymeleaf template resolver used to find HTML view templates.
     *
     * @return a template resolver configured to load UTF-8 HTML files from {@code /WEB-INF/views/}
     */
    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        // Tell Thymeleaf where the HTML page templates are located.
        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        return resolver;
    }

    /**
     * Creates the Thymeleaf template engine used to process HTML templates.
     *
     * @param templateResolver resolver that locates the HTML templates
     * @return a template engine configured with the template resolver and Spring Security dialect
     */
    @Bean
    public SpringTemplateEngine templateEngine(SpringResourceTemplateResolver templateResolver) {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templateResolver);
        engine.addDialect(new SpringSecurityDialect());

        return engine;
    }

    /**
     * Creates the view resolver that renders Thymeleaf templates as HTTP responses.
     *
     * @param templateEngine template engine used to process view templates
     * @return a UTF-8 Thymeleaf view resolver
     */
    @Bean
    public ThymeleafViewResolver viewResolver(SpringTemplateEngine templateEngine) {
        ThymeleafViewResolver resolver = new ThymeleafViewResolver();
        resolver.setTemplateEngine(templateEngine);
        resolver.setCharacterEncoding("UTF-8");

        return resolver;
    }

    /**
     * Registers the location used to serve static resources, such as CSS and JavaScript files.
     *
     * @param registry registry where static resource handlers are added
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**").addResourceLocations("/resources/");
    }

    /**
     * Registers the interceptor that changes the current language from the request.
     *
     * @param registry registry where MVC interceptors are added
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
