package com.fvh.sw.azure.engine;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Map;

import com.azure.messaging.servicebus.ServiceBusMessage;

public class AzureServiceBusMessageEngine {
	public static final String JSON_CONTENT_TYPE = "application/json";
	public static final String XML_CONTENT_TYPE = "application/xml";

	private final ServiceBusMessage message;

	public AzureServiceBusMessageEngine(String body) {
		this(new ServiceBusMessage(body));
	}

	public AzureServiceBusMessageEngine(String body, String contentType) {
		this(new ServiceBusMessage(body).setContentType(contentType));
	}

	public static AzureServiceBusMessageEngine json(String body) {
		return new AzureServiceBusMessageEngine(body, JSON_CONTENT_TYPE);
	}

	public static AzureServiceBusMessageEngine xml(String body) {
		return new AzureServiceBusMessageEngine(body, XML_CONTENT_TYPE);
	}

	public AzureServiceBusMessageEngine(ServiceBusMessage message) {
		this.message = message;
	}

	public ServiceBusMessage message() {
		return message;
	}

	public AzureServiceBusMessageEngine setSessionId(String sessionId) {
		message.setSessionId(sessionId);
		return this;
	}

	public AzureServiceBusMessageEngine setCorrelationId(String correlationId) {
		message.setCorrelationId(correlationId);
		return this;
	}

	public AzureServiceBusMessageEngine setMessageId(String messageId) {
		message.setMessageId(messageId);
		return this;
	}

	public AzureServiceBusMessageEngine setSubject(String subject) {
		message.setSubject(subject);
		return this;
	}

	public AzureServiceBusMessageEngine setContentType(String contentType) {
		message.setContentType(contentType);
		return this;
	}

	public AzureServiceBusMessageEngine setApplicationProperty(String name, Object value) {
		message.getApplicationProperties().put(name, value);
		return this;
	}

	public AzureServiceBusMessageEngine setApplicationProperties(Map<String, Object> properties) {
		message.getApplicationProperties().putAll(properties);
		return this;
	}

	public AzureServiceBusMessageEngine setScheduledEnqueueTime(String isoTime) {
		message.setScheduledEnqueueTime(OffsetDateTime.parse(isoTime));
		return this;
	}

	public String getBodyAsString() {
		return new String(message.getBody().toBytes(), StandardCharsets.UTF_8);
	}
}
