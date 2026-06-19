package com.nargiza.tourbooking.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        // There is no root context yet.
        return null;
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
}
