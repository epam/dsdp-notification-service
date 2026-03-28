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

package com.epam.digital.data.platform.notification.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.epam.digital.data.platform.integration.idm.service.IdmService;
import com.epam.digital.data.platform.notification.dto.Recipient.RecipientRealm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IdmServiceProviderTest {

  @Mock
  private IdmService officerIdmService;
  @Mock
  private IdmService citizenIdmService;

  private IdmServiceProvider idmServiceProvider;

  @BeforeEach
  void setup() {
    idmServiceProvider = new IdmServiceProvider(officerIdmService, citizenIdmService);
  }

  @Test
  void shouldReturnOfficerIdmServiceWhenRealmIsOfficer() {
    var result = idmServiceProvider.getIdmService(RecipientRealm.OFFICER);

    assertEquals(officerIdmService, result);
  }

  @Test
  void shouldReturnCitizenIdmServiceWhenRealmIsCitizen() {
    var result = idmServiceProvider.getIdmService(RecipientRealm.CITIZEN);

    assertEquals(citizenIdmService, result);
  }

  @Test
  void shouldThrowIllegalStateExceptionWhenOfficerIdmServiceIsNull() {
    idmServiceProvider = new IdmServiceProvider(null, citizenIdmService);

    assertEquals(
        "Officer IDM service is not configured. Please enable officerPortal in configuration.",
        assertThrows(IllegalStateException.class,
            () -> idmServiceProvider.getIdmService(RecipientRealm.OFFICER)).getMessage()
    );
  }

  @Test
  void shouldReturnCitizenIdmServiceEvenWhenOfficerIdmServiceIsNull() {
    idmServiceProvider = new IdmServiceProvider(null, citizenIdmService);

    var result = idmServiceProvider.getIdmService(RecipientRealm.CITIZEN);

    assertEquals(citizenIdmService, result);
  }
}
