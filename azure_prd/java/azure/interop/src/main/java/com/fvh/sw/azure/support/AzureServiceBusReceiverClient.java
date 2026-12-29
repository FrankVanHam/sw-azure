package com.fvh.sw.azure.support;

import java.util.List;

import com.fvh.sw.azure.engine.AzureServiceBusReceivedMessageEngine;
import com.fvh.sw.azure.engine.AzureServiceBusReceiverClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import com.gesmallworld.magik.interop.MagikVectorUtils;

@MagikExemplar(@Name("az_service_bus_receiver"))
public class AzureServiceBusReceiverClient implements AutoCloseable {
	private final AzureServiceBusReceiverClientEngine receiver;

	public AzureServiceBusReceiverClient(AzureServiceBusReceiverClientEngine receiver) {
		this.receiver = receiver;
	}

	@ExemplarInstance
	public static AzureServiceBusReceiverClient initialiseExemplar() {
		return new AzureServiceBusReceiverClient(null);
	}

	@MagikMethod("get_entity_path()")
	public final Object getEntityPath() {
		return MagikInteropUtils.toMagikString(receiver.getEntityPath());
	}

	@MagikMethod("get_session_id()")
	public final Object getSessionId() {
		String value = receiver.getSessionId();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("receive_messages()")
	public final Object receiveMessages(Object maxMessages, @Optional Object waitSeconds) {
		List<AzureServiceBusReceivedMessageEngine> engines = receiver.receiveMessages(
			MagikInteropUtils.fromMagikInteger(maxMessages),
			waitSeconds == null ? -1 : MagikInteropUtils.fromMagikInteger(waitSeconds));
		Object[] messages = engines.stream()
			.map(AzureServiceBusReceivedMessage::new)
			.toArray();
		return MagikVectorUtils.createMagikVector(messages);
	}

	@MagikMethod("peek_messages()")
	public final Object peekMessages(Object maxMessages) {
		Object[] messages = receiver.peekMessages(MagikInteropUtils.fromMagikInteger(maxMessages))
			.stream()
			.map(AzureServiceBusReceivedMessage::new)
			.toArray();
		return MagikVectorUtils.createMagikVector(messages);
	}

	@MagikMethod("peek_message()")
	public final AzureServiceBusReceivedMessage peekMessage(@Optional Object sequenceNumber) {
		var engine = receiver.peekMessage(sequenceNumber == null ? -1
			: MagikInteropUtils.fromMagikLong(sequenceNumber));
		return engine == null ? null : new AzureServiceBusReceivedMessage(engine);
	}

	@MagikMethod("complete()")
	public final void complete(Object message) {
		receiver.complete(((AzureServiceBusReceivedMessage) message).getEngine());
	}

	@MagikMethod("abandon()")
	public final void abandon(Object message) {
		receiver.abandon(((AzureServiceBusReceivedMessage) message).getEngine());
	}

	@MagikMethod("defer()")
	public final void defer(Object message) {
		receiver.defer(((AzureServiceBusReceivedMessage) message).getEngine());
	}

	@MagikMethod("dead_letter()")
	public final void deadLetter(Object message, @Optional Object reason,
			@Optional Object description) {
		receiver.deadLetter(
			((AzureServiceBusReceivedMessage) message).getEngine(),
			reason == null ? null : MagikInteropUtils.fromMagikString(reason),
			description == null ? null : MagikInteropUtils.fromMagikString(description));
	}

	@MagikMethod("receive_deferred_message()")
	public final AzureServiceBusReceivedMessage receiveDeferredMessage(Object sequenceNumber) {
		var engine = receiver.receiveDeferredMessage(
			MagikInteropUtils.fromMagikLong(sequenceNumber));
		return engine == null ? null : new AzureServiceBusReceivedMessage(engine);
	}

	@MagikMethod("renew_message_lock()")
	public final Object renewMessageLock(Object message) {
		String value = receiver.renewMessageLock(
			((AzureServiceBusReceivedMessage) message).getEngine());
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("renew_session_lock()")
	public final Object renewSessionLock() {
		String value = receiver.renewSessionLock();
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("close()")
	@Override
	public final void close() {
		receiver.close();
	}
}
