/*
 * Copyright 2022 EPAM Systems.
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

package com.epam.digital.data.platform.notification.config;

import com.epam.digital.data.platform.notification.core.repository.CoreNotificationTemplateRepository;
import com.epam.digital.data.platform.notification.core.repository.CoreNotificationTemplateAttributeRepository;
import com.epam.digital.data.platform.notification.service.NotificationTemplateFacade;
import com.epam.digital.data.platform.notification.service.SaveDefaultNotificationTemplateService;
import com.epam.digital.data.platform.notification.spi.api.service.SaveNotificationTemplateService;
import com.epam.digital.data.platform.settings.model.dto.Channel;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemplatePublishingConfig {

  @Bean
  public SaveDefaultNotificationTemplateService defaultNotificationTemplateService(
      CoreNotificationTemplateRepository notificationTemplateRepository,
      CoreNotificationTemplateAttributeRepository coreNotificationTemplateAttributeRepository) {
    return new SaveDefaultNotificationTemplateService(
        notificationTemplateRepository, coreNotificationTemplateAttributeRepository);
  }

  @Bean(name = "notification-template-publisher-map")
  public Map<Channel, SaveNotificationTemplateService> notificationServiceMap(
      SaveDefaultNotificationTemplateService defaultNotificationTemplateService) {
    Map<Channel, SaveNotificationTemplateService> notificationServiceMap = new HashMap<>();
    notificationServiceMap.put(Channel.EMAIL, defaultNotificationTemplateService);
    notificationServiceMap.put(Channel.INBOX, defaultNotificationTemplateService);
    return notificationServiceMap;
  }

  @Bean
  public NotificationTemplateFacade notificationTemplateFacade(
      @Qualifier("notification-template-publisher-map")
      Map<Channel, SaveNotificationTemplateService> notificationTemplatesMap) {
    return new NotificationTemplateFacade(notificationTemplatesMap);
  }
}
