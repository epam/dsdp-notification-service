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

package com.epam.digital.data.platform.notification.email.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.epam.digital.data.platform.notification.email.BaseIT;
import com.epam.digital.data.platform.notification.email.dto.Attachment;
import com.epam.digital.data.platform.notification.email.dto.EmailRequest;
import com.icegreen.greenmail.store.FolderException;
import com.icegreen.greenmail.util.GreenMailUtil;
import jakarta.activation.DataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class MailServiceIT extends BaseIT {

  @Autowired
  private MailService mailService;

  @BeforeEach
  void setUp() throws FolderException {
    greenMail.purgeEmailFromAllMailboxes();
  }

  @Test
  void shouldSendEmail() throws MessagingException {
    var email = "test@test.com";
    var subject = "Subject";
    var payload = "<html>Hello John!</html>";

    mailService.send(subject, payload, email);

    var receivedMessages = greenMail.getReceivedMessages();
    assertThat(receivedMessages).isNotEmpty();
    var receivedMessage = receivedMessages[0];
    assertThat(GreenMailUtil.getBody(receivedMessage)).isEqualTo(payload);
    assertThat(receivedMessage.getSubject()).isEqualTo(subject);
    assertThat(receivedMessage.getAllRecipients()[0].toString()).hasToString(email);
  }

  @Test
  void shouldSendEmailRequest() throws MessagingException {
    var request = EmailRequest.builder()
        .subject("Subject")
        .body("<html>Hello!</html>")
        .recipients(List.of("recipient@test.com"))
        .build();

    mailService.send(request);

    var receivedMessages = greenMail.getReceivedMessages();
    assertThat(receivedMessages).isNotEmpty();
    var receivedMessage = receivedMessages[0];
    assertThat(receivedMessage.getSubject()).isEqualTo(request.getSubject());
    assertThat(receivedMessage.getAllRecipients()[0].toString()).isEqualTo("recipient@test.com");
  }

  @Test
  void shouldSendEmailRequestWithAttachment() throws MessagingException, java.io.IOException {
    var attachmentContent = "file content".getBytes();
    var fileName = "simple.txt";

    DataSource dataSource = new ByteArrayDataSource(
        attachmentContent,
        "text/plain"
    );

    var request = EmailRequest.builder()
        .subject("Subject with attachment")
        .body("<html>See attachment</html>")
        .recipients(List.of("recipient@test.com"))
        .attachments(List.of(
            Attachment.builder()
                .fileName(fileName)
                .dataSource(dataSource)
                .build()
        ))
        .build();

    mailService.send(request);

    var receivedMessages = greenMail.getReceivedMessages();
    assertThat(receivedMessages).isNotEmpty();
    var receivedMessage = receivedMessages[0];
    assertThat(receivedMessage.getSubject()).isEqualTo(request.getSubject());
    assertThat(receivedMessage.getContentType()).contains("multipart/mixed");
    var multipart = new MimeMultipart(receivedMessage.getDataHandler().getDataSource());
    assertThat(multipart.getCount()).isEqualTo(2);
    var attachmentPart = multipart.getBodyPart(1);
    assertThat(attachmentPart.getFileName()).isEqualTo(fileName);
    assertThat(new String(attachmentPart.getInputStream().readAllBytes()))
        .isEqualTo(new String(attachmentContent));
  }
}
