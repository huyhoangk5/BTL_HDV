package com.bookshop.gift.config;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

@Configuration
public class JacksonConfig {

	@Bean
	public Jackson2ObjectMapperBuilderCustomizer jsonCustomizer() {
		return builder -> {
			// Hibernate module để xử lý lazy loading
			Hibernate5JakartaModule hibernateModule = new Hibernate5JakartaModule();
			hibernateModule.configure(Hibernate5JakartaModule.Feature.FORCE_LAZY_LOADING, false);
			
			JavaTimeModule javaTimeModule = new JavaTimeModule();

			// Serializer cho LocalDateTime
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));

			// Custom Deserializer hỗ trợ nhiều format
			javaTimeModule.addDeserializer(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
				@Override
				public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
					String dateString = p.getText().trim();
					
					// Thử parse với format đầy đủ: yyyy-MM-dd'T'HH:mm:ss
					try {
						return LocalDateTime.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
					} catch (DateTimeParseException e1) {
						// Thử parse với format ISO: yyyy-MM-ddTHH:mm:ss
						try {
							return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
						} catch (DateTimeParseException e2) {
							// Thử parse chỉ có ngày: yyyy-MM-dd (set giờ là 00:00:00)
							try {
								LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE);
								return LocalDateTime.of(date, LocalTime.MIDNIGHT);
							} catch (DateTimeParseException e3) {
								throw new IOException("Cannot parse date: " + dateString, e3);
							}
						}
					}
				}
			});

			builder.modules(hibernateModule, javaTimeModule);
			builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
			builder.featuresToDisable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
			builder.featuresToDisable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
		};
	}
}