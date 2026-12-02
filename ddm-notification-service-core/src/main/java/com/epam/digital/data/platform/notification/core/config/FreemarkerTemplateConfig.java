/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.notification.core.config;

import com.epam.digital.data.platform.notification.core.template.FreemarkerTemplateResolver;
import freemarker.core.HTMLOutputFormat;
import freemarker.core.PlainTextOutputFormat;
import freemarker.core.TemplateClassResolver;
import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
@EnableConfigurationProperties(FreemarkerTemplateProperties.class)
public class FreemarkerTemplateConfig {

  private final FreemarkerTemplateProperties properties;

  public FreemarkerTemplateConfig(FreemarkerTemplateProperties properties) {
    this.properties = properties;
  }

  @Bean("htmlTemplateResolver")
  public FreemarkerTemplateResolver htmlTemplateResolver() {
    var configuration = baseConfiguration();
    configuration.setOutputFormat(HTMLOutputFormat.INSTANCE);
    configuration.setAutoEscapingPolicy(Configuration.ENABLE_IF_SUPPORTED_AUTO_ESCAPING_POLICY);
    return new FreemarkerTemplateResolver(configuration);
  }

  @Bean("plainTextTemplateResolver")
  public FreemarkerTemplateResolver plainTextTemplateResolver() {
    var configuration = baseConfiguration();
    configuration.setOutputFormat(PlainTextOutputFormat.INSTANCE);
    return new FreemarkerTemplateResolver(configuration);
  }

  private Configuration baseConfiguration() {
    var configuration = new Configuration(Configuration.VERSION_2_3_30);
    configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
    configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    configuration.setLogTemplateExceptions(false);
    configuration.setWrapUncheckedExceptions(true);
    configuration.setFallbackOnNullLoopVariable(false);
    configuration.setLocalizedLookup(false);
    configuration.setTagSyntax(Configuration.SQUARE_BRACKET_TAG_SYNTAX);
    configuration.setTimeZone(properties.getTimeZone());
    configuration.setNewBuiltinClassResolver(TemplateClassResolver.ALLOWS_NOTHING_RESOLVER);
    return configuration;
  }

}
