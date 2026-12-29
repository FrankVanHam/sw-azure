package com.fvh.sw.azure.engine;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

import com.azure.messaging.servicebus.ServiceBusReceivedMessage;

public class AzureServiceBusReceivedMessageEngine {
	private final ServiceBusReceivedMessage message;

	public AzureServiceBusReceivedMessageEngine(ServiceBusReceivedMessage message) {
		this.message = message;
	}

	public ServiceBusReceivedMessage message() {
		return message;
	}

	public String getBodyAsString() {
		return new String(message.getBody().toBytes(), StandardCharsets.UTF_8);
	}

	public String getMessageId() {
		return message.getMessageId();
	}

	public String getCorrelationId() {
		return message.getCorrelationId();
	}

	public String getSessionId() {
		return message.getSessionId();
	}

	public String getSubject() {
		return message.getSubject();
	}

	public String getContentType() {
		return message.getContentType();
	}

	public String getApplicationProperty(String name) {
		Object value = message.getApplicationProperties().get(name);
		return value == null ? null : value.toString();
	}

	public long getDeliveryCount() {
		return message.getDeliveryCount();
	}

	public long getSequenceNumber() {
		return message.getSequenceNumber();
	}

	public long getEnqueuedSequenceNumber() {
		return message.getEnqueuedSequenceNumber();
	}

	public String getEnqueuedTime() {
		OffsetDateTime time = message.getEnqueuedTime();
		return time == null ? null : time.toString();
	}

	public String getExpiresAt() {
		OffsetDateTime time = message.getExpiresAt();
		return time == null ? null : time.toString();
	}

	public String getLockedUntil() {
		OffsetDateTime time = message.getLockedUntil();
		return time == null ? null : time.toString();
	}

	public String getDeadLetterReason() {
		return message.getDeadLetterReason();
	}

	public String getDeadLetterErrorDescription() {
		return message.getDeadLetterErrorDescription();
	}

	public String getDeadLetterSource() {
		return message.getDeadLetterSource();
	}
}
