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
package com.epam.digital.data.platform.notification.entity;

import com.epam.digital.data.platform.notification.dto.NotificationCategory;
import com.epam.digital.data.platform.notification.dto.NotificationStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "inbox_notification", schema = "public", indexes = {
    @Index(name = "idx_inbox_notification_recipient_created",
        columnList = "recipient_id, created_at")
})
public class InboxNotification {

  @Id
  @GeneratedValue
  private UUID id;
  private String recipientId;
  private String subject;
  private String message;
  private boolean isAcknowledged;
  @CreationTimestamp
  private LocalDateTime createdAt;
  @UpdateTimestamp
  private LocalDateTime updatedAt;
  @Enumerated(EnumType.STRING)
  private NotificationCategory category;
  @Enumerated(EnumType.STRING)
  private NotificationStatus status;
  private String type;
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> data;
}
