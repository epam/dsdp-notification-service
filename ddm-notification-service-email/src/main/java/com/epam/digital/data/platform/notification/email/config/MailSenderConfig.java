/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * ...
 */
package com.epam.digital.data.platform.notification.email.config;

import com.epam.digital.data.platform.notification.email.config.properties.MailOAuth2Properties;
import com.epam.digital.data.platform.notification.email.service.MailService;
import com.epam.digital.data.platform.notification.email.service.OAuth2JavaMailSender;
import com.epam.digital.data.platform.notification.email.service.OAuthTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.mail.autoconfigure.MailProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.client.RestTemplate;

/**
 * Common mail-infrastructure configuration: JavaMailSender (standard or OAuth2)
 * and the {@link MailService} wrapper. Reusable across services that need to send
 * email regardless of the notification subsystem.
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({MailOAuth2Properties.class, MailProperties.class})
public class MailSenderConfig {
  @Bean
  @Primary
  @ConditionalOnProperty(prefix = "spring.mail.oauth2", name = "enabled", havingValue = "true")
  public JavaMailSender oAuth2JavaMailSender(MailProperties mailProperties,
      MailOAuth2Properties oAuth2Properties,
      @Value("${notifications.email.address}") String senderEmail) {
    var restTemplate = new RestTemplate();
    var tokenProvider = new OAuthTokenProvider(oAuth2Properties, restTemplate);
    var mailSender = new OAuth2JavaMailSender(tokenProvider);

    mailSender.setHost(mailProperties.getHost());
    mailSender.setPort(mailProperties.getPort());
    mailSender.setUsername(senderEmail);
    mailSender.setDefaultEncoding(mailProperties.getDefaultEncoding().name());

    var props = mailSender.getJavaMailProperties();
    props.putAll(mailProperties.getProperties());
    props.setProperty("mail.smtp.auth.mechanisms", oAuth2Properties.getAuthMechanisms());
    props.setProperty("mail.smtp.auth", "true");

    log.info("OAuth2 JavaMailSender created successfully with XOAUTH2 mechanism");
    return mailSender;
  }

  @Bean
  @ConditionalOnProperty(prefix = "spring.mail.oauth2", name = "enabled",
      havingValue = "false", matchIfMissing = true)
  public JavaMailSender standardJavaMailSender(MailProperties mailProperties) {
    log.info("Using standard SMTP authentication");
    var mailSender = new JavaMailSenderImpl();
    mailSender.setHost(mailProperties.getHost());
    mailSender.setPort(mailProperties.getPort());
    mailSender.setUsername(mailProperties.getUsername());
    mailSender.setPassword(mailProperties.getPassword());
    mailSender.setDefaultEncoding(mailProperties.getDefaultEncoding().name());
    mailSender.getJavaMailProperties().putAll(mailProperties.getProperties());
    return mailSender;
  }

  @Bean
  @ConditionalOnProperty(prefix = "spring.mail", value = "host")
  public MailService mailService(JavaMailSender javaMailSender,
      @Value("${notifications.email.address}") String from) {
    return new MailService(javaMailSender, from);
  }
}
