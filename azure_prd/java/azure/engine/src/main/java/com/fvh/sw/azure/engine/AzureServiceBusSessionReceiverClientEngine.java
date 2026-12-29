package com.fvh.sw.azure.engine;

import com.azure.messaging.servicebus.ServiceBusSessionReceiverClient;

public class AzureServiceBusSessionReceiverClientEngine implements AutoCloseable {
	private final ServiceBusSessionReceiverClient client;

	public AzureServiceBusSessionReceiverClientEngine(ServiceBusSessionReceiverClient client) {
		this.client = client;
	}

	public AzureServiceBusReceiverClientEngine acceptNextSession() {
		return new AzureServiceBusReceiverClientEngine(client.acceptNextSession());
	}

	public AzureServiceBusReceiverClientEngine acceptSession(String sessionId) {
		return new AzureServiceBusReceiverClientEngine(client.acceptSession(sessionId));
	}

	@Override
	public void close() {
		client.close();
	}
}
