package com.nargiza.tourbooking.config;

import jakarta.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        // Tell Spring which class should configure services and database access.
        return new Class<?>[]{RootConfig.class, SecurityConfig.class};
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        // Tell Spring which class should be used to configure DispatcherServlet.
        return new Class<?>[]{WebMvcConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        // Tell the DispatcherServlet to handle all requests.
        return new String[]{"/"};
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        // Let the global exception handler render the application's 404 page for unknown URLs.
        registration.setInitParameter("throwExceptionIfNoHandlerFound", "true");
    }
}
