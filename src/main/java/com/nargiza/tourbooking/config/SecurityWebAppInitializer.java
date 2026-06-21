package com.nargiza.tourbooking.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

// Tell Tomcat to run Spring Security before controller methods handle requests.
public class SecurityWebAppInitializer extends AbstractSecurityWebApplicationInitializer {

}
