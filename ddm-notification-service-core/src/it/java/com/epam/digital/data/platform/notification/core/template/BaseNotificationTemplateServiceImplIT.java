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
package com.epam.digital.data.platform.notification.core.template;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.epam.digital.data.platform.notification.core.BaseIT;
import com.epam.digital.data.platform.notification.exception.NotificationTemplateNotFoundException;
import com.epam.digital.data.platform.notification.spi.api.template.NotificationTemplateService;
import com.epam.digital.data.platform.settings.model.dto.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

class BaseNotificationTemplateServiceImplIT extends BaseIT {

  @Autowired
  @Qualifier("coreNotificationTemplateService")
  private NotificationTemplateService<String> templateService;

  @Test
  void shouldGetDefaultTemplateContentByNameAndChannel() {
    var name = "test-name";
    var content = "<html>Hello ${name}!</html>";
    createTemplateInDb(name, content, null);

    var searchParams = createSearchParams(name, Channel.EMAIL, null);
    var result = templateService.getContentBySearchParams(searchParams);

    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(content);
  }

  @Test
  void shouldGetDefaultTemplateTitle() {
    var name = "test-name2";
    var content = "<html>Hello ${name}!</html>";
    var title = "sign notification";
    createTemplateInDb(name, content, title);

    var searchParams = createSearchParams(name, Channel.EMAIL, null);

    var result = templateService.getTitleBySearchParams(searchParams);

    assertThat(result).isNotNull();
    assertThat(result).isEqualTo(title);
  }

  @Test
  void shouldGetDefaultTemplateByNameAndChannelIfAnyLangSpecificNotFound() {
    var name = "test-name3";
    var content = "<html>Hello ${name}!</html>";
    createTemplateInDb(name, content, null);

    var searchParams = createSearchParams(name, Channel.EMAIL, null);

    var result = templateService.getTemplateBySearchParams(searchParams);

    assertThat(result).isNotNull();
    assertThat(result.getContent()).isEqualTo(content);
  }

  @Test
  void shouldGetTemplateInDefaultLangIfSearchedLangNotFound() {
    var name = "test-name-en";
    var content = "<html>Hello ${name}!</html>";
    createTemplateInDb(name, content, null);

    var searchParams = createSearchParams(name, Channel.EMAIL, null);

    var result = templateService.getTemplateBySearchParams(searchParams);

    assertThat(result).isNotNull();
    assertThat(result.getContent()).isEqualTo(content);
  }

  @Test
  void shouldGetTemplateInSpecifiedLangByNameAndChannel() {
    var name = "test-name-fr";
    var content = "<html>Hello ${name}!</html>";
    createTemplateInDb(name, content, null);

    var searchParams = createSearchParams(name, Channel.EMAIL, "fr");

    var result = templateService.getTemplateBySearchParams(searchParams);

    assertThat(result).isNotNull();
    assertThat(result.getContent()).isEqualTo(content);
  }

  @Test
  void shouldThrowExceptionIfAnyTemplateNotFoundInDb() {
    var name = "invalid-name";

    var searchParams = createSearchParams(name, Channel.EMAIL, "fr");

    var exception =
        assertThrows(
            NotificationTemplateNotFoundException.class,
            () -> templateService.getTemplateBySearchParams(searchParams));

    assertThat(exception.getMessage())
        .isEqualTo(
            "Notification template 'invalid-name' not found neither for specified lang, default lang or default template");
  }
}