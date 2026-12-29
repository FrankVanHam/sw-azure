package com.fvh.sw.azure.engine;

import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusClientBuilder.ServiceBusReceiverClientBuilder;
import com.azure.messaging.servicebus.ServiceBusClientBuilder.ServiceBusSessionReceiverClientBuilder;
import com.azure.messaging.servicebus.administration.ServiceBusAdministrationClientBuilder;
import com.azure.messaging.servicebus.models.ServiceBusReceiveMode;
import com.azure.messaging.servicebus.models.SubQueue;

public class AzureServiceBusClientEngine {
	private final String fullyQualifiedNamespace;
	private final AzureCredentialEngine credential;

	private AzureServiceBusClientEngine(AzureCredentialEngine credential, String fullyQualifiedNamespace) {
		this.credential = credential;
		this.fullyQualifiedNamespace = fullyQualifiedNamespace;
	}

	public static AzureServiceBusClientEngine create(AzureCredentialEngine credential,
			String fullyQualifiedNamespace) {
		return new AzureServiceBusClientEngine(credential, fullyQualifiedNamespace);
	}

	private ServiceBusClientBuilder builder() {
		return new ServiceBusClientBuilder()
			.fullyQualifiedNamespace(fullyQualifiedNamespace)
			.credential(credential.credential());
	}

	public AzureServiceBusSenderClientEngine createQueueSender(String queueName) {
		return new AzureServiceBusSenderClientEngine(builder()
			.sender()
			.queueName(queueName)
			.buildClient());
	}

	public AzureServiceBusSenderClientEngine createTopicSender(String topicName) {
		return new AzureServiceBusSenderClientEngine(builder()
			.sender()
			.topicName(topicName)
			.buildClient());
	}

	private ServiceBusReceiveMode receiveMode(String mode) {
		if ("receive_and_delete".equalsIgnoreCase(mode)
				|| "receive_and_delete".equals(mode)) {
			return ServiceBusReceiveMode.RECEIVE_AND_DELETE;
		}
		return ServiceBusReceiveMode.PEEK_LOCK;
	}

	private SubQueue subQueue(String subQueue) {
		if ("transfer_dead_letter".equalsIgnoreCase(subQueue)
				|| "transfer_dead_letter_queue".equalsIgnoreCase(subQueue)) {
			return SubQueue.TRANSFER_DEAD_LETTER_QUEUE;
		}
		if ("dead_letter".equalsIgnoreCase(subQueue)
				|| "dead_letter_queue".equalsIgnoreCase(subQueue)) {
			return SubQueue.DEAD_LETTER_QUEUE;
		}
		return SubQueue.NONE;
	}

	public AzureServiceBusReceiverClientEngine createQueueReceiver(String queueName,
			String receiveMode, String subQueue) {
		ServiceBusReceiverClientBuilder receiver = builder()
			.receiver()
			.queueName(queueName)
			.receiveMode(receiveMode(receiveMode))
			.subQueue(subQueue(subQueue));
		receiver.disableAutoComplete();
		return new AzureServiceBusReceiverClientEngine(receiver.buildClient());
	}

	public AzureServiceBusReceiverClientEngine createSubscriptionReceiver(String topicName,
			String subscriptionName, String receiveMode, String subQueue) {
		ServiceBusReceiverClientBuilder receiver = builder()
			.receiver()
			.topicName(topicName)
			.subscriptionName(subscriptionName)
			.receiveMode(receiveMode(receiveMode))
			.subQueue(subQueue(subQueue));
		receiver.disableAutoComplete();
		return new AzureServiceBusReceiverClientEngine(receiver.buildClient());
	}

	public AzureServiceBusSessionReceiverClientEngine createQueueSessionReceiver(
			String queueName, String receiveMode, String subQueue) {
		ServiceBusSessionReceiverClientBuilder receiver = builder()
			.sessionReceiver()
			.queueName(queueName)
			.receiveMode(receiveMode(receiveMode))
			.subQueue(subQueue(subQueue));
		receiver.disableAutoComplete();
		return new AzureServiceBusSessionReceiverClientEngine(receiver.buildClient());
	}

	public AzureServiceBusSessionReceiverClientEngine createSubscriptionSessionReceiver(
			String topicName, String subscriptionName, String receiveMode, String subQueue) {
		ServiceBusSessionReceiverClientBuilder receiver = builder()
			.sessionReceiver()
			.topicName(topicName)
			.subscriptionName(subscriptionName)
			.receiveMode(receiveMode(receiveMode))
			.subQueue(subQueue(subQueue));
		receiver.disableAutoComplete();
		return new AzureServiceBusSessionReceiverClientEngine(receiver.buildClient());
	}

	public AzureServiceBusAdministrationClientEngine createAdministrationClient() {
		return new AzureServiceBusAdministrationClientEngine(
			new ServiceBusAdministrationClientBuilder()
				.credential(fullyQualifiedNamespace, credential.credential())
				.buildClient());
	}
}
