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

import com.epam.digital.data.platform.notification.email.config.properties.MailOAuth2Properties;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestOperations;

@Slf4j
@RequiredArgsConstructor
public class OAuthTokenProvider {

  private final MailOAuth2Properties properties;
  private final RestOperations restTemplate;

  public String getAccessToken() {
    var headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

    var body = new LinkedMultiValueMap<String, String>();
    body.add("grant_type", "client_credentials");
    body.add("client_id", properties.getClientId());
    body.add("client_secret", properties.getClientSecret());
    body.add("scope", properties.getScope());

    var request = new HttpEntity<>(body, headers);

    var responseEntity = restTemplate.exchange(
        properties.getOauth2Url(),
        HttpMethod.POST,
        request,
        new ParameterizedTypeReference<Map<String, Object>>() {});

    var response = responseEntity.getBody();

    if (response == null || !response.containsKey("access_token")) {
      log.error("OAuth2 token response does not contain access_token. Response keys: {}",
          response != null ? response.keySet() : "null");
      throw new IllegalStateException(
          "OAuth2 token response from " + properties.getOauth2Url()
              + " does not contain access_token");
    }

    var token = (String) response.get("access_token");
    log.debug("OAuth2 token obtained successfully");
    return token;
  }
}
