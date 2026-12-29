package com.fvh.sw.azure.engine;

import com.azure.messaging.servicebus.administration.ServiceBusAdministrationClient;
import com.azure.messaging.servicebus.administration.models.QueueRuntimeProperties;
import com.azure.messaging.servicebus.administration.models.SubscriptionRuntimeProperties;

public class AzureServiceBusAdministrationClientEngine implements AutoCloseable {
	private final ServiceBusAdministrationClient client;

	public AzureServiceBusAdministrationClientEngine(ServiceBusAdministrationClient client) {
		this.client = client;
	}

	public boolean queueExists(String queueName) {
		return client.getQueueExists(queueName);
	}

	public long getQueueActiveMessageCount(String queueName) {
		QueueRuntimeProperties runtime = client.getQueueRuntimeProperties(queueName);
		return runtime.getActiveMessageCount();
	}

	public long getQueueDeadLetterMessageCount(String queueName) {
		QueueRuntimeProperties runtime = client.getQueueRuntimeProperties(queueName);
		return runtime.getDeadLetterMessageCount();
	}

	public boolean topicExists(String topicName) {
		return client.getTopicExists(topicName);
	}

	public boolean subscriptionExists(String topicName, String subscriptionName) {
		return client.getSubscriptionExists(topicName, subscriptionName);
	}

	public long getSubscriptionActiveMessageCount(String topicName, String subscriptionName) {
		SubscriptionRuntimeProperties runtime =
			client.getSubscriptionRuntimeProperties(topicName, subscriptionName);
		return runtime.getActiveMessageCount();
	}

	public long getSubscriptionDeadLetterMessageCount(String topicName, String subscriptionName) {
		SubscriptionRuntimeProperties runtime =
			client.getSubscriptionRuntimeProperties(topicName, subscriptionName);
		return runtime.getDeadLetterMessageCount();
	}

	@Override
	public void close() {
		// The administration client has no dedicated close operation.
	}
}
