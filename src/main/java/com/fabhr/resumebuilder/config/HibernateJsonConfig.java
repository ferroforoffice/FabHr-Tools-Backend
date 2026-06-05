package com.fabhr.resumebuilder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.type.format.jackson.JacksonJsonFormatMapper;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Hibernate 7 needs a JSON FormatMapper for {@code @JdbcTypeCode(JSON)} / jsonb columns.
 * Spring Boot 4 wires Jackson 3 for HTTP; Hibernate 7.2 still uses Jackson 2 for JSON mapping.
 */
@Configuration
public class HibernateJsonConfig {

    /** Jackson 2 mapper for Hibernate JSON columns and AI resume JSON parsing (Boot 4 HTTP uses Jackson 3). */
    @Bean
    public ObjectMapper jackson2ObjectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public HibernatePropertiesCustomizer jsonFormatMapperCustomizer(ObjectMapper jackson2ObjectMapper) {
        return properties -> properties.put(
                AvailableSettings.JSON_FORMAT_MAPPER,
                new JacksonJsonFormatMapper(jackson2ObjectMapper));
    }
}
