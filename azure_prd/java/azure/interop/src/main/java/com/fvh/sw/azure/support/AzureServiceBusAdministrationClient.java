package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureServiceBusAdministrationClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import java.math.BigInteger;

@MagikExemplar(@Name("az_service_bus_administration"))
public class AzureServiceBusAdministrationClient implements AutoCloseable {
	private final AzureServiceBusAdministrationClientEngine administration;

	public AzureServiceBusAdministrationClient(AzureServiceBusAdministrationClientEngine administration) {
		this.administration = administration;
	}

	@ExemplarInstance
	public static AzureServiceBusAdministrationClient initialiseExemplar() {
		return new AzureServiceBusAdministrationClient(null);
	}

	@MagikMethod("queue_exists?()")
	public final Object queueExists(Object queueName) {
		return MagikInteropUtils.toMagikBoolean(
			administration.queueExists(MagikInteropUtils.fromMagikString(queueName)));
	}

	@MagikMethod("topic_exists?()")
	public final Object topicExists(Object topicName) {
		return MagikInteropUtils.toMagikBoolean(
			administration.topicExists(MagikInteropUtils.fromMagikString(topicName)));
	}

	@MagikMethod("subscription_exists?()")
	public final Object subscriptionExists(Object topicName, Object subscriptionName) {
		return MagikInteropUtils.toMagikBoolean(administration.subscriptionExists(
			MagikInteropUtils.fromMagikString(topicName),
			MagikInteropUtils.fromMagikString(subscriptionName)));
	}

	@MagikMethod("get_queue_active_message_count()")
	public final Object getQueueActiveMessageCount(Object queueName) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(
			administration.getQueueActiveMessageCount(MagikInteropUtils.fromMagikString(queueName))));
	}

	@MagikMethod("get_queue_dead_letter_message_count()")
	public final Object getQueueDeadLetterMessageCount(Object queueName) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(
			administration.getQueueDeadLetterMessageCount(MagikInteropUtils.fromMagikString(queueName))));
	}

	@MagikMethod("get_subscription_active_message_count()")
	public final Object getSubscriptionActiveMessageCount(Object topicName, Object subscriptionName) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(administration.getSubscriptionActiveMessageCount(
			MagikInteropUtils.fromMagikString(topicName),
			MagikInteropUtils.fromMagikString(subscriptionName))));
	}

	@MagikMethod("get_subscription_dead_letter_message_count()")
	public final Object getSubscriptionDeadLetterMessageCount(Object topicName, Object subscriptionName) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(administration.getSubscriptionDeadLetterMessageCount(
			MagikInteropUtils.fromMagikString(topicName),
			MagikInteropUtils.fromMagikString(subscriptionName))));
	}

	@MagikMethod("close()")
	@Override
	public final void close() {
		administration.close();
	}
}
