package com.fvh.sw.azure.engine;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusMessageBatch;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import com.azure.messaging.servicebus.models.CreateMessageBatchOptions;

public class AzureServiceBusSenderClientEngine implements AutoCloseable {
	private final ServiceBusSenderClient client;

	public AzureServiceBusSenderClientEngine(ServiceBusSenderClient client) {
		this.client = client;
	}

	public void sendText(String body) {
		client.sendMessage(new ServiceBusMessage(body));
	}

	public void sendJson(String body) {
		client.sendMessage(AzureServiceBusMessageEngine.json(body).message());
	}

	public void sendXml(String body) {
		client.sendMessage(AzureServiceBusMessageEngine.xml(body).message());
	}

	public void sendText(String body, Map<String, Object> properties, String sessionId,
			String correlationId, String subject, String contentType) {
		ServiceBusMessage message = new ServiceBusMessage(body);
		if (properties != null) {
			message.getApplicationProperties().putAll(properties);
		}
		if (sessionId != null) {
			message.setSessionId(sessionId);
		}
		if (correlationId != null) {
			message.setCorrelationId(correlationId);
		}
		if (subject != null) {
			message.setSubject(subject);
		}
		if (contentType != null) {
			message.setContentType(contentType);
		}
		client.sendMessage(message);
	}

	public void send(AzureServiceBusMessageEngine message) {
		client.sendMessage(message.message());
	}

	public void sendTexts(List<String> bodies) {
		List<ServiceBusMessage> messages = new ArrayList<>();
		for (String body : bodies) {
			messages.add(new ServiceBusMessage(body));
		}
		client.sendMessages(messages);
	}

	public void sendBatch(List<String> bodies, int maximumSizeInBytes) {
		CreateMessageBatchOptions options = new CreateMessageBatchOptions();
		if (maximumSizeInBytes > 0) {
			options.setMaximumSizeInBytes(maximumSizeInBytes);
		}
		ServiceBusMessageBatch batch = client.createMessageBatch(options);
		for (String body : bodies) {
			if (!batch.tryAddMessage(new ServiceBusMessage(body))) {
				if (batch.getCount() == 0) {
					throw new IllegalArgumentException("Message is too large for an empty batch");
				}
				client.sendMessages(batch);
				batch = client.createMessageBatch(options);
				if (!batch.tryAddMessage(new ServiceBusMessage(body))) {
					throw new IllegalArgumentException("Message is too large for an empty batch");
				}
			}
		}
		if (batch.getCount() > 0) {
			client.sendMessages(batch);
		}
	}

	public long scheduleText(String body, String isoTime) {
		ServiceBusMessage message = new ServiceBusMessage(body);
		return client.scheduleMessage(message, OffsetDateTime.parse(isoTime));
	}

	public long schedule(AzureServiceBusMessageEngine message, String isoTime) {
		message.setScheduledEnqueueTime(isoTime);
		return client.scheduleMessage(message.message(), OffsetDateTime.parse(isoTime));
	}

	public void cancelScheduledMessage(long sequenceNumber) {
		client.cancelScheduledMessage(sequenceNumber);
	}

	public void cancelScheduledMessages(List<Long> sequenceNumbers) {
		client.cancelScheduledMessages(sequenceNumbers);
	}

	@Override
	public void close() {
		client.close();
	}
}
