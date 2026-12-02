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

package com.epam.digital.data.platform.notification.inbox.service;

import com.epam.digital.data.platform.notification.core.service.IdmServiceProvider;
import com.epam.digital.data.platform.notification.core.template.FreemarkerTemplateResolver;
import com.epam.digital.data.platform.notification.dto.NotificationCategory;
import com.epam.digital.data.platform.notification.dto.UserNotificationDto;
import com.epam.digital.data.platform.notification.dto.inbox.InboxNotificationMessageDto;
import com.epam.digital.data.platform.notification.dto.inbox.InboxNotificationResponseDto;
import com.epam.digital.data.platform.notification.entity.InboxNotification;
import com.epam.digital.data.platform.notification.exception.ForbiddenNotificationActionException;
import com.epam.digital.data.platform.notification.inbox.repository.InboxNotificationRepository;
import com.epam.digital.data.platform.notification.model.JwtClaims;
import com.epam.digital.data.platform.notification.model.NotificationTemplateSearchParams;
import com.epam.digital.data.platform.notification.spi.api.service.NotificationService;
import com.epam.digital.data.platform.notification.spi.api.template.NotificationTemplateService;
import com.epam.digital.data.platform.settings.model.dto.Channel;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.springframework.data.domain.Pageable;

@Slf4j
@RequiredArgsConstructor
public class InboxNotificationService implements NotificationService<InboxNotificationMessageDto> {

  private final NotificationTemplateService<String> templateService;
  private final FreemarkerTemplateResolver templateResolver;
  private final InboxNotificationRepository inboxNotificationRepository;
  private final TokenParserService tokenParserService;
  private final IdmServiceProvider idmServiceProvider;

  public void notify(InboxNotificationMessageDto message) {
    log.info("Sending inbox notification - saving in database");
    log.info("Getting user id by username");

    var idmService = idmServiceProvider.getIdmService(message.getRecipientRealm());
    var user = idmService.getFirstUserByUserName(message.getRecipientName())
            .orElseThrow(() -> new IllegalArgumentException("User not found by username"));

    inboxNotificationRepository.save(
        InboxNotification.builder()
            .subject(message.getNotification().getSubject())
            .message(message.getNotification().getMessage())
            .recipientId(user.getId())
            .category(message.getNotification().getCategory())
            .status(message.getNotification().getStatus())
            .type(message.getNotification().getType())
            .data(message.getNotification().getData())
            .build());
    log.info("Inbox notification was sent - saved in database");
  }

  public List<InboxNotificationResponseDto> getInboxNotifications(
      String accessToken,
      Pageable pageable,
      Boolean acknowledged,
      NotificationCategory category) {

    JwtClaims jwtClaims = tokenParserService.parseClaims(accessToken);

    List<InboxNotification> byRecipientId;
    if (acknowledged != null && category != null) {
      byRecipientId = inboxNotificationRepository.findByRecipientIdAndIsAcknowledgedAndCategory(
          jwtClaims.getSubject(), acknowledged, category, pageable);
    } else if (acknowledged != null) {
      byRecipientId = inboxNotificationRepository.findByRecipientIdAndIsAcknowledged(
          jwtClaims.getSubject(), acknowledged, pageable);
    } else if (category != null) {
      byRecipientId = inboxNotificationRepository.findByRecipientIdAndCategory(
          jwtClaims.getSubject(), category, pageable);
    } else {
      byRecipientId = inboxNotificationRepository.findByRecipientId(jwtClaims.getSubject(), pageable);
    }

    return byRecipientId.stream().map(inboxNotification ->
        InboxNotificationResponseDto.builder()
            .id(inboxNotification.getId())
            .subject(inboxNotification.getSubject())
            .message(inboxNotification.getMessage())
            .acknowledged(inboxNotification.isAcknowledged())
            .createdAt(inboxNotification.getCreatedAt())
            .category(inboxNotification.getCategory())
            .status(inboxNotification.getStatus())
            .type(inboxNotification.getType())
            .data(inboxNotification.getData())
            .build()).collect(Collectors.toList());
  }

  public void acknowledgeNotification(UUID notificationId, String accessToken) {
    Optional<InboxNotification> byId = inboxNotificationRepository.findById(notificationId);
    if (byId.isPresent()) {
      JwtClaims jwtClaims = tokenParserService.parseClaims(accessToken);

      InboxNotification inboxNotification = byId.get();
      if (!StringUtils.equals(jwtClaims.getSubject(), inboxNotification.getRecipientId())) {
        throw new ForbiddenNotificationActionException(
            "Forbidden. Notification state can't be updated.");
      }

      inboxNotification.setAcknowledged(true);
      inboxNotificationRepository.save(inboxNotification);
    }
  }

  public String prepareInboxBody(UserNotificationDto notificationDto, Map<String, Object> data) {
    var templateSearchParams = NotificationTemplateSearchParams.builder()
            .templateName(notificationDto.getTemplateName())
            .channel(Channel.INBOX)
            .language(notificationDto.getLanguage())
            .build();
    var template = templateService.getContentBySearchParams(templateSearchParams);
    return templateResolver.resolve(notificationDto.getTemplateName(), template, data);
  }
}
