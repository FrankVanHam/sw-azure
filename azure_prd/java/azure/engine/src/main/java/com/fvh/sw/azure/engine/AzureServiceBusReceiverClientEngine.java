package com.fvh.sw.azure.engine;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceiverClient;

public class AzureServiceBusReceiverClientEngine implements AutoCloseable {
	private final ServiceBusReceiverClient client;

	public AzureServiceBusReceiverClientEngine(ServiceBusReceiverClient client) {
		this.client = client;
	}

	public String getEntityPath() {
		return client.getEntityPath();
	}

	public String getSessionId() {
		return client.getSessionId();
	}

	public List<AzureServiceBusReceivedMessageEngine> receiveMessages(int maxMessages, int waitSeconds) {
		Iterable<com.azure.messaging.servicebus.ServiceBusReceivedMessage> messages =
			waitSeconds >= 0
				? client.receiveMessages(maxMessages, Duration.ofSeconds(waitSeconds))
				: client.receiveMessages(maxMessages);
		List<AzureServiceBusReceivedMessageEngine> result = new ArrayList<>();
		for (ServiceBusReceivedMessage message : messages) {
			result.add(new AzureServiceBusReceivedMessageEngine(message));
		}
		return result;
	}

	public List<AzureServiceBusReceivedMessageEngine> peekMessages(int maxMessages) {
		List<AzureServiceBusReceivedMessageEngine> result = new ArrayList<>();
		for (ServiceBusReceivedMessage message : client.peekMessages(maxMessages)) {
			result.add(new AzureServiceBusReceivedMessageEngine(message));
		}
		return result;
	}

	public AzureServiceBusReceivedMessageEngine peekMessage(long sequenceNumber) {
		ServiceBusReceivedMessage message = sequenceNumber < 0
			? client.peekMessage()
			: client.peekMessage(sequenceNumber);
		return message == null ? null : new AzureServiceBusReceivedMessageEngine(message);
	}

	public void complete(AzureServiceBusReceivedMessageEngine message) {
		client.complete(message.message());
	}

	public void abandon(AzureServiceBusReceivedMessageEngine message) {
		client.abandon(message.message());
	}

	public void defer(AzureServiceBusReceivedMessageEngine message) {
		client.defer(message.message());
	}

	public void deadLetter(AzureServiceBusReceivedMessageEngine message, String reason, String description) {
		if (reason == null && description == null) {
			client.deadLetter(message.message());
		} else {
			com.azure.messaging.servicebus.models.DeadLetterOptions options =
				new com.azure.messaging.servicebus.models.DeadLetterOptions();
			if (reason != null) {
				options.setDeadLetterReason(reason);
			}
			if (description != null) {
				options.setDeadLetterErrorDescription(description);
			}
			client.deadLetter(message.message(), options);
		}
	}

	public AzureServiceBusReceivedMessageEngine receiveDeferredMessage(long sequenceNumber) {
		ServiceBusReceivedMessage message = client.receiveDeferredMessage(sequenceNumber);
		return message == null ? null : new AzureServiceBusReceivedMessageEngine(message);
	}

	public List<AzureServiceBusReceivedMessageEngine> receiveDeferredMessages(List<Long> sequenceNumbers) {
		List<AzureServiceBusReceivedMessageEngine> result = new ArrayList<>();
		for (ServiceBusReceivedMessage message : client.receiveDeferredMessageBatch(sequenceNumbers)) {
			result.add(new AzureServiceBusReceivedMessageEngine(message));
		}
		return result;
	}

	public String renewMessageLock(AzureServiceBusReceivedMessageEngine message) {
		OffsetDateTime lockedUntil = client.renewMessageLock(message.message());
		return lockedUntil == null ? null : lockedUntil.toString();
	}

	public String renewSessionLock() {
		OffsetDateTime lockedUntil = client.renewSessionLock();
		return lockedUntil == null ? null : lockedUntil.toString();
	}

	@Override
	public void close() {
		client.close();
	}
}
