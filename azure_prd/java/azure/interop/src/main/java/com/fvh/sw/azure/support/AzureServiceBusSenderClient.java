package com.fvh.sw.azure.support;

import java.util.List;

import com.fvh.sw.azure.engine.AzureServiceBusSenderClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import com.gesmallworld.magik.interop.MagikVectorUtils;
import java.math.BigInteger;

@MagikExemplar(@Name("az_service_bus_sender"))
public class AzureServiceBusSenderClient implements AutoCloseable {
	private final AzureServiceBusSenderClientEngine sender;

	public AzureServiceBusSenderClient(AzureServiceBusSenderClientEngine sender) {
		this.sender = sender;
	}

	@ExemplarInstance
	public static AzureServiceBusSenderClient initialiseExemplar() {
		return new AzureServiceBusSenderClient(null);
	}

	@MagikMethod("send_text()")
	public final void sendText(Object body) {
		sender.sendText(MagikInteropUtils.fromMagikString(body));
	}

	@MagikMethod("send_json()")
	public final void sendJson(Object body) {
		sender.sendJson(MagikInteropUtils.fromMagikString(body));
	}

	@MagikMethod("send_xml()")
	public final void sendXml(Object body) {
		sender.sendXml(MagikInteropUtils.fromMagikString(body));
	}

	@MagikMethod("send_message()")
	public final void sendMessage(Object message) {
		sender.send(((AzureServiceBusMessage) message).getEngine());
	}

	@MagikMethod("send_texts()")
	public final void sendTexts(Object bodies) {
		Object[] values = MagikVectorUtils.getObjectArray(bodies);
		java.util.ArrayList<String> texts = new java.util.ArrayList<>();
		for (Object value : values) {
			texts.add(MagikInteropUtils.fromMagikString(value));
		}
		sender.sendTexts(texts);
	}

	@MagikMethod("send_batch()")
	public final void sendBatch(Object bodies, @Optional Object maximumSizeInBytes) {
		Object[] values = MagikVectorUtils.getObjectArray(bodies);
		java.util.ArrayList<String> texts = new java.util.ArrayList<>();
		for (Object value : values) {
			texts.add(MagikInteropUtils.fromMagikString(value));
		}
		sender.sendBatch(texts, maximumSizeInBytes == null ? 0
			: MagikInteropUtils.fromMagikInteger(maximumSizeInBytes));
	}

	@MagikMethod("schedule_text()")
	public final Object scheduleText(Object body, Object isoTime) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(sender.scheduleText(
			MagikInteropUtils.fromMagikString(body),
			MagikInteropUtils.fromMagikString(isoTime))));
	}

	@MagikMethod("schedule_message()")
	public final Object scheduleMessage(Object message, Object isoTime) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(sender.schedule(
			((AzureServiceBusMessage) message).getEngine(),
			MagikInteropUtils.fromMagikString(isoTime))));
	}

	@MagikMethod("cancel_scheduled_message()")
	public final void cancelScheduledMessage(Object sequenceNumber) {
		sender.cancelScheduledMessage(MagikInteropUtils.fromMagikLong(sequenceNumber));
	}

	@MagikMethod("cancel_scheduled_messages()")
	public final void cancelScheduledMessages(Object sequenceNumbers) {
		Object[] values = MagikVectorUtils.getObjectArray(sequenceNumbers);
		java.util.ArrayList<Long> numbers = new java.util.ArrayList<>();
		for (Object value : values) {
			numbers.add(MagikInteropUtils.fromMagikLong(value));
		}
		sender.cancelScheduledMessages(numbers);
	}

	@MagikMethod("close()")
	@Override
	public final void close() {
		sender.close();
	}
}
