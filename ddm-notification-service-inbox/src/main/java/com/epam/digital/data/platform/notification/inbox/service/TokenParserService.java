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

package com.epam.digital.data.platform.notification.inbox.service;

import com.epam.digital.data.platform.notification.exception.ParsingException;
import com.epam.digital.data.platform.notification.model.JwtClaims;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;
import org.springframework.stereotype.Service;

@Service
public class TokenParserService {

  private final JsonMapper jsonMapper;

  public TokenParserService(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  public JwtClaims parseClaims(String token) {
    try {
      SignedJWT signedJWT = SignedJWT.parse(token);
      return jsonMapper.readValue(signedJWT.getPayload().toString(), JwtClaims.class);
    } catch (ParseException | JacksonException e) {
      throw new ParsingException("Error while JWT parsing", e);
    }
  }
}