package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureServiceBusClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

@MagikExemplar(@Name("az_service_bus_client"))
public class AzureServiceBusClient {
	private final AzureServiceBusClientEngine client;

	public AzureServiceBusClient(AzureServiceBusClientEngine client) {
		this.client = client;
	}

	@ExemplarInstance
	public static AzureServiceBusClient initialiseExemplar() {
		return new AzureServiceBusClient(null);
	}

	@MagikMethod("new()")
	public static AzureServiceBusClient _new(Object self, Object credential, Object namespace) {
		AzureCredential azureCredential = (AzureCredential) credential;
		return new AzureServiceBusClient(AzureServiceBusClientEngine.create(
			azureCredential.getCredential(),
			MagikInteropUtils.fromMagikString(namespace)));
	}

	@MagikMethod("create_queue_sender()")
	public final AzureServiceBusSenderClient createQueueSender(Object queueName) {
		return new AzureServiceBusSenderClient(client.createQueueSender(
			MagikInteropUtils.fromMagikString(queueName)));
	}

	@MagikMethod("create_topic_sender()")
	public final AzureServiceBusSenderClient createTopicSender(Object topicName) {
		return new AzureServiceBusSenderClient(client.createTopicSender(
			MagikInteropUtils.fromMagikString(topicName)));
	}

	@MagikMethod("create_queue_receiver()")
	public final AzureServiceBusReceiverClient createQueueReceiver(
			Object queueName, Object receiveMode, Object subQueue) {
		return new AzureServiceBusReceiverClient(client.createQueueReceiver(
			MagikInteropUtils.fromMagikString(queueName),
			receiveMode == null ? null : MagikInteropUtils.fromMagikString(receiveMode),
			subQueue == null ? null : MagikInteropUtils.fromMagikString(subQueue)));
	}

	@MagikMethod("create_subscription_receiver()")
	public final AzureServiceBusReceiverClient createSubscriptionReceiver(
			Object topicName, Object subscriptionName, Object receiveMode, Object subQueue) {
		return new AzureServiceBusReceiverClient(client.createSubscriptionReceiver(
			MagikInteropUtils.fromMagikString(topicName),
			MagikInteropUtils.fromMagikString(subscriptionName),
			receiveMode == null ? null : MagikInteropUtils.fromMagikString(receiveMode),
			subQueue == null ? null : MagikInteropUtils.fromMagikString(subQueue)));
	}

	@MagikMethod("create_queue_session_receiver()")
	public final AzureServiceBusSessionReceiverClient createQueueSessionReceiver(
			Object queueName, Object receiveMode, Object subQueue) {
		return new AzureServiceBusSessionReceiverClient(client.createQueueSessionReceiver(
			MagikInteropUtils.fromMagikString(queueName),
			receiveMode == null ? null : MagikInteropUtils.fromMagikString(receiveMode),
			subQueue == null ? null : MagikInteropUtils.fromMagikString(subQueue)));
	}

	@MagikMethod("create_subscription_session_receiver()")
	public final AzureServiceBusSessionReceiverClient createSubscriptionSessionReceiver(
			Object topicName, Object subscriptionName, Object receiveMode, Object subQueue) {
		return new AzureServiceBusSessionReceiverClient(client.createSubscriptionSessionReceiver(
			MagikInteropUtils.fromMagikString(topicName),
			MagikInteropUtils.fromMagikString(subscriptionName),
			receiveMode == null ? null : MagikInteropUtils.fromMagikString(receiveMode),
			subQueue == null ? null : MagikInteropUtils.fromMagikString(subQueue)));
	}

	@MagikMethod("create_administration_client()")
	public final AzureServiceBusAdministrationClient createAdministrationClient() {
		return new AzureServiceBusAdministrationClient(client.createAdministrationClient());
	}
}
