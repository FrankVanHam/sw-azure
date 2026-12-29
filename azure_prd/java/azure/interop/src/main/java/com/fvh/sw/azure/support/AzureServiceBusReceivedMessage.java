package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureServiceBusReceivedMessageEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import java.math.BigInteger;

@MagikExemplar(@Name("az_service_bus_received_message"))
public class AzureServiceBusReceivedMessage {
	private final AzureServiceBusReceivedMessageEngine message;

	public AzureServiceBusReceivedMessage(AzureServiceBusReceivedMessageEngine message) {
		this.message = message;
	}

	@ExemplarInstance
	public static AzureServiceBusReceivedMessage initialiseExemplar() {
		return new AzureServiceBusReceivedMessage(null);
	}

	public AzureServiceBusReceivedMessageEngine getEngine() {
		return message;
	}

	@MagikMethod("body()")
	public final Object body() {
		return MagikInteropUtils.toMagikString(message.getBodyAsString());
	}

	@MagikMethod("message_id()")
	public final Object messageId() {
		String value = message.getMessageId();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("correlation_id()")
	public final Object correlationId() {
		String value = message.getCorrelationId();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("session_id()")
	public final Object sessionId() {
		String value = message.getSessionId();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("subject()")
	public final Object subject() {
		String value = message.getSubject();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("content_type()")
	public final Object contentType() {
		String value = message.getContentType();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("delivery_count()")
	public final Object deliveryCount() {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(message.getDeliveryCount()));
	}

	@MagikMethod("sequence_number()")
	public final Object sequenceNumber() {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(message.getSequenceNumber()));
	}

	@MagikMethod("enqueued_time()")
	public final Object enqueuedTime() {
		String value = message.getEnqueuedTime();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("dead_letter_reason()")
	public final Object deadLetterReason() {
		String value = message.getDeadLetterReason();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("dead_letter_error_description()")
	public final Object deadLetterErrorDescription() {
		String value = message.getDeadLetterErrorDescription();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("application_property()")
	public final Object applicationProperty(Object name) {
		String value = message.getApplicationProperty(MagikInteropUtils.fromMagikString(name));
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}
}
