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

package com.epam.digital.data.platform.notification.audit;

import com.epam.digital.data.platform.notification.dto.NotificationContextDto;
import com.epam.digital.data.platform.notification.dto.UserNotificationMessageDto;
import com.epam.digital.data.platform.notification.dto.audit.AuditResultDto;
import com.epam.digital.data.platform.notification.dto.audit.DeliveryAuditDto;
import com.epam.digital.data.platform.settings.model.dto.Channel;
import com.epam.digital.data.platform.starter.audit.model.AuditSourceInfo;
import com.epam.digital.data.platform.starter.audit.model.AuditUserInfo;
import com.epam.digital.data.platform.starter.audit.model.EventType;
import com.epam.digital.data.platform.starter.audit.model.Operation;
import com.epam.digital.data.platform.starter.audit.model.Status;
import com.epam.digital.data.platform.starter.audit.model.Step;
import com.epam.digital.data.platform.starter.audit.service.AbstractAuditFacade;
import com.epam.digital.data.platform.starter.audit.service.AuditService;
import com.epam.digital.data.platform.starter.security.jwt.JwtSecurityContextUtils;
import java.time.Clock;
import org.slf4j.MDC;

public class UserNotificationAuditFacade extends AbstractAuditFacade {

   private static final String MDC_TRACE_ID_HEADER = "traceId";

  private final JwtSecurityContextUtils jwtSecurityContextUtils;

  public UserNotificationAuditFacade(AuditService auditService, String appName,
                                     Clock clock, JwtSecurityContextUtils jwtSecurityContextUtils) {
    super(auditService, appName, clock);
    this.jwtSecurityContextUtils = jwtSecurityContextUtils;
  }

  public void sendAuditOnFailure(Channel channel, UserNotificationMessageDto notification, Step step,
      String failureReason) {
    this.sendNotificationAudit(EventType.SYSTEM_EVENT,
        Operation.SEND_USER_NOTIFICATION.name(), step.name(),
        AuditResultDto.builder().status(Status.FAILURE.name()).failureReason(failureReason).build(),
        channel, notification);
  }

  public void sendAuditOnSuccess(Channel channel, UserNotificationMessageDto notification) {
    this.sendNotificationAudit(EventType.SYSTEM_EVENT,
        Operation.SEND_USER_NOTIFICATION.name(), Step.AFTER.name(),
        AuditResultDto.builder().status(Status.SUCCESS.name()).build(),
        channel, notification);
  }

  public void sendAuditOnValidationFailure(
      UserNotificationMessageDto notification, String failureReason) {
    this.sendNotificationAudit(
        EventType.SYSTEM_EVENT,
        Operation.SEND_USER_NOTIFICATION.name(),
        Step.BEFORE.name(),
        AuditResultDto.builder()
            .status(Status.FAILURE.name())
            .failureReason(failureReason)
            .build(),
        null,
        notification
    );
  }

  private void sendNotificationAudit(EventType eventType, String action, String step,
                                     AuditResultDto result, Channel channel, UserNotificationMessageDto notificationDto) {
    var event = createBaseAuditEvent(eventType, action, MDC.get(MDC_TRACE_ID_HEADER));
    
    String userKeycloakId = jwtSecurityContextUtils.getKeycloakUserId().orElse(null);
    if (userKeycloakId != null) {
      var userInfo = AuditUserInfo.AuditUserInfoBuilder
          .anAuditUserInfo()
          .userKeycloakId(userKeycloakId)
          .build();
      event.setUserInfo(userInfo);
    }
    var context = auditService.createContext(action, step, null, null, null, result.getStatus());

    if (notificationDto != null && notificationDto.getRecipients() != null) {
      context.put("recipientCount", notificationDto.getRecipients().size());
    }

    if (notificationDto != null && notificationDto.getNotification() != null) {
      context.put("templateName", notificationDto.getNotification().getTemplateName());
    }

    context.put("delivery", DeliveryAuditDto.builder()
        .failureReason(result.getFailureReason())
        .status(result.getStatus())
        .channel(channel)
        .build());
    event.setContext(context);

    event.setSourceInfo(
        notificationDto != null && notificationDto.getContext() != null
            ? toAuditSourceDto(notificationDto.getContext())
            : null);

    auditService.sendAudit(event.build());
  }

  private AuditSourceInfo toAuditSourceDto(NotificationContextDto notificationContext) {
    return AuditSourceInfo.AuditSourceInfoBuilder.anAuditSourceInfo()
        .application(notificationContext.getApplication())
        .businessActivity(notificationContext.getBusinessActivity())
        .businessActivityInstanceId(notificationContext.getBusinessActivityInstanceId())
        .businessProcess(notificationContext.getBusinessProcess())
        .businessProcessDefinitionId(notificationContext.getBusinessProcessDefinitionId())
        .businessProcessInstanceId(notificationContext.getBusinessProcessInstanceId())
        .system(notificationContext.getSystem())
        .build();
  }
}
