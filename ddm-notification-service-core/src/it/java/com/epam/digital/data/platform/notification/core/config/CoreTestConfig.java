/*
 * Copyright 2023 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.epam.digital.data.platform.notification.core.config;

import com.epam.digital.data.platform.notification.core.repository.CoreNotificationTemplateRepository;
import com.epam.digital.data.platform.notification.core.service.BaseNotificationTemplateServiceImpl;
import com.epam.digital.data.platform.notification.spi.api.template.NotificationTemplateService;
import freemarker.template.TemplateExceptionHandler;
import java.nio.charset.StandardCharsets;
import java.util.TimeZone;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CoreTestConfig {

  @Bean
  @Qualifier("coreNotificationTemplateService")
  public NotificationTemplateService<String> coreNotificationTemplateService(
      CoreNotificationTemplateRepository notificationTemplateRepository,
      @Value("${locale.language:uk}") String localeLanguage) {
    return new BaseNotificationTemplateServiceImpl(notificationTemplateRepository, localeLanguage);
  }

  @Bean
  public freemarker.template.Configuration freemarkerConfig() {
    var configuration = new freemarker.template.Configuration(
        freemarker.template.Configuration.VERSION_2_3_30);
    configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
    configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    configuration.setLogTemplateExceptions(false);
    configuration.setWrapUncheckedExceptions(true);
    configuration.setFallbackOnNullLoopVariable(false);
    configuration.setLocalizedLookup(false);
    configuration.setTagSyntax(freemarker.template.Configuration.SQUARE_BRACKET_TAG_SYNTAX);
    configuration.setTimeZone(TimeZone.getTimeZone("Europe/Kiev"));
    return configuration;
  }

}
