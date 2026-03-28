/*
 * Copyright 2026 EPAM Systems.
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

package com.epam.digital.data.platform.notification.email.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailException;

@ExtendWith(MockitoExtension.class)
class OAuth2JavaMailSenderTest {

  @Mock
  private OAuthTokenProvider tokenProvider;

  @Test
  void shouldFetchTokenAndSetPasswordBeforeSend() {
    when(tokenProvider.getAccessToken()).thenReturn("fresh-oauth2-token");

    var mailSender = new OAuth2JavaMailSender(tokenProvider);
    mailSender.setHost("localhost");
    mailSender.setPort(0);

    try {
      mailSender.send(mailSender.createMimeMessage());
    } catch (MailException ignored) {
    }

    verify(tokenProvider).getAccessToken();
    assertThat(mailSender.getPassword()).isEqualTo("fresh-oauth2-token");
  }
}
