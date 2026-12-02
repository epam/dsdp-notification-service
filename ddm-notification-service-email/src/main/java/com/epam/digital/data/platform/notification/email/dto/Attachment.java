package com.epam.digital.data.platform.notification.email.dto;

import jakarta.activation.DataSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attachment {
  private String fileName;
  private DataSource dataSource;
}
