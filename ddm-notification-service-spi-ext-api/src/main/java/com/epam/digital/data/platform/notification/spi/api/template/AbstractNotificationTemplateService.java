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
package com.epam.digital.data.platform.notification.spi.api.template;

import com.epam.digital.data.platform.notification.entity.NotificationTemplate;
import com.epam.digital.data.platform.notification.exception.NotificationTemplateNotFoundException;
import com.epam.digital.data.platform.notification.model.NotificationTemplateSearchParams;
import com.epam.digital.data.platform.notification.spi.api.repository.NotificationTemplateRepository;
import com.epam.digital.data.platform.settings.model.dto.Channel;
import io.micrometer.common.util.StringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.function.Function;

@Slf4j
@AllArgsConstructor
public abstract class AbstractNotificationTemplateService implements NotificationTemplateService<String> {

  private static final String SEARCH_LOG_MESSAGE= "Searching for template {}";
  private final NotificationTemplateRepository repository;
  private final String localeLanguage;

  @Override
  public String getContentBySearchParams(NotificationTemplateSearchParams searchParams) {
    log.info("Getting {} template", searchParams.getTemplateName());
    var template = getTemplateBySearchParams(searchParams);
    log.info("Template {} found", searchParams.getTemplateName());
    return template.getContent();
  }

  @Override
  public String getTitleBySearchParams(NotificationTemplateSearchParams searchParams) {
    log.info("Getting template title from {}", searchParams.getTemplateName());
    var template = getTemplateBySearchParams(searchParams);
    log.info("Template title is found from {}", searchParams.getTemplateName());
    return template.getTitle();
  }

  @Override
  public String getTypeBySearchParams(NotificationTemplateSearchParams searchParams) {
    log.info("Getting template type from {}", searchParams.getTemplateName());
    var template = getTemplateBySearchParams(searchParams);
    log.info("Template type is found from {}", searchParams.getTemplateName());
    return template.getType();
  }

  @Override
  public NotificationTemplate getTemplateBySearchParams(NotificationTemplateSearchParams searchParams) {
    var templateName = searchParams.getTemplateName();
    var language = searchParams.getLanguage();
    var channel = searchParams.getChannel();
    var templateForSearchLang = getTemplateForLang(templateName, language, channel);
    if (templateForSearchLang.isPresent()) {
      return templateForSearchLang.get();
    }
    var templateForDefaultLang = getTemplateForLang(templateName, localeLanguage, channel);
    if (templateForDefaultLang.isPresent()) {
      return templateForDefaultLang.get();
    }
    log.info(SEARCH_LOG_MESSAGE, templateName);
    return repository
        .findByNameAndChannel(templateName, channel.getValue())
        .orElseThrow(() -> new NotificationTemplateNotFoundException(templateName));
  }

  private Optional<NotificationTemplate> getTemplateForLang(
      String templateName, String language, Channel channel) {
    return Optional.ofNullable(language)
        .filter(StringUtils::isNotBlank)
        .map(
            lang -> {
              var localizedTemplateName = String.format("%s-%s", templateName, lang);
              log.info(SEARCH_LOG_MESSAGE, localizedTemplateName);
              return repository.findByNameAndChannel(localizedTemplateName, channel.getValue());
            })
        .flatMap(Function.identity());
  }
}