/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *  *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *  *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.notification.email.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.notification.email.config.properties.MailOAuth2Properties;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestOperations;

@ExtendWith(MockitoExtension.class)
class OAuthTokenProviderTest {

  @Mock
  private RestOperations restOperations;

  private MailOAuth2Properties properties;
  private OAuthTokenProvider tokenProvider;

  @BeforeEach
  void setUp() {
    properties = new MailOAuth2Properties();
    properties.setOauth2Url("https://login.example.com/oauth2/token");
    properties.setClientId("test-client-id");
    properties.setClientSecret("test-client-secret");
    properties.setScope("https://outlook.office.com/.default");
    tokenProvider = new OAuthTokenProvider(properties, restOperations);
  }

  @Test
  void shouldFetchAccessToken() {
    mockExchange(Map.of("access_token", "test-oauth2-token"));

    var token = tokenProvider.getAccessToken();

    assertThat(token).isEqualTo("test-oauth2-token");
    verify(restOperations, times(1)).exchange(
        eq(properties.getOauth2Url()),
        eq(HttpMethod.POST),
        any(HttpEntity.class),
        any(ParameterizedTypeReference.class));
  }


  @Test
  void shouldThrowExceptionWhenResponseBodyIsNull() {
    when(restOperations.exchange(
        eq(properties.getOauth2Url()),
        eq(HttpMethod.POST),
        any(HttpEntity.class),
        any(ParameterizedTypeReference.class)))
        .thenReturn(ResponseEntity.ok(null));

    assertThatThrownBy(() -> tokenProvider.getAccessToken())
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("access_token");
  }

  @Test
  void shouldThrowExceptionWhenNoAccessTokenInResponse() {
    mockExchange(Map.of("token_type", "Bearer"));

    assertThatThrownBy(() -> tokenProvider.getAccessToken())
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("access_token");
  }

  private void mockExchange(Map<String, Object> responseBody) {
    when(restOperations.exchange(
        eq(properties.getOauth2Url()),
        eq(HttpMethod.POST),
        any(HttpEntity.class),
        any(ParameterizedTypeReference.class)))
        .thenReturn(ResponseEntity.ok(responseBody));
  }
}
