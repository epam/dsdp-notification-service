/*
 *  Copyright 2023 EPAM Systems.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package com.epam.digital.data.platform.notification.inbox.config;

import com.epam.digital.data.platform.notification.core.service.IdmServiceProvider;
import com.epam.digital.data.platform.notification.core.service.BaseNotificationTemplateServiceImpl;
import com.epam.digital.data.platform.notification.core.template.FreemarkerTemplateResolver;
import com.epam.digital.data.platform.notification.inbox.controller.InboxNotificationController;
import com.epam.digital.data.platform.notification.inbox.repository.InboxNotificationRepository;
import com.epam.digital.data.platform.notification.inbox.repository.InboxNotificationTemplateRepository;
import com.epam.digital.data.platform.notification.inbox.service.InboxNotificationService;
import com.epam.digital.data.platform.notification.inbox.service.TokenParserService;
import com.epam.digital.data.platform.notification.spi.api.template.NotificationTemplateService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InboxControllerTestConfig {

  @Bean
  public InboxNotificationService inboxNotificationService(
      @Qualifier("inboxNotificationTemplateService") NotificationTemplateService<String> inboxNotificationTemplateService,
      @Qualifier("plainTextTemplateResolver")
      FreemarkerTemplateResolver plainTextTemplateResolver,
      InboxNotificationRepository inboxNotificationRepository,
      TokenParserService tokenParserService,
      IdmServiceProvider idmServiceProvider) {
    return new InboxNotificationService(
        inboxNotificationTemplateService,
        plainTextTemplateResolver,
        inboxNotificationRepository,
        tokenParserService,
        idmServiceProvider);
  }

  @Bean
  public InboxNotificationController inboxNotificationController(
      InboxNotificationService inboxNotificationService) {
    return new InboxNotificationController(inboxNotificationService);
  }

  @Bean
  @Qualifier("inboxNotificationTemplateService")
  public NotificationTemplateService<String> inboxNotificationTemplateService(
      InboxNotificationTemplateRepository inboxNotificationTemplateRepository,
      @Value("${locale.language:uk}") String localeLanguage) {
    return new BaseNotificationTemplateServiceImpl(inboxNotificationTemplateRepository, localeLanguage);
  }
}
