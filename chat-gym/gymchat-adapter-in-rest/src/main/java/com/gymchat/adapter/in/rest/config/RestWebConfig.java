package com.gymchat.adapter.in.rest.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Prefijo {@code /api/v1} (el {@code servers.url} del OpenAPI) para los controladores REST. */
@Configuration(proxyBeanMethods = false)
public class RestWebConfig implements WebMvcConfigurer {

  public static final String BASE_PATH = "/api/v1";
  static final String REST_PACKAGE = "com.gymchat.adapter.in.rest";

  @Override
  public void configurePathMatch(PathMatchConfigurer configurer) {
    configurer.addPathPrefix(BASE_PATH, HandlerTypePredicate.forBasePackage(REST_PACKAGE));
  }
}
