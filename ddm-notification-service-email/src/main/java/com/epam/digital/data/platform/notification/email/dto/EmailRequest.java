package com.epam.digital.data.platform.notification.email.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailRequest {
  private String subject;
  private String body;
  private List<String> recipients;
  private List<Attachment> attachments;
}
