package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureServiceBusMessageEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.interop.MagikInteropUtils;

@MagikExemplar(@Name("az_service_bus_message"))
public class AzureServiceBusMessage {
	private final AzureServiceBusMessageEngine message;

	public AzureServiceBusMessage(AzureServiceBusMessageEngine message) {
		this.message = message;
	}

	@ExemplarInstance
	public static AzureServiceBusMessage initialiseExemplar() {
		return new AzureServiceBusMessage(null);
	}

	@MagikMethod("new()")
	public static AzureServiceBusMessage _new(Object self, Object body) {
		return new AzureServiceBusMessage(
			new AzureServiceBusMessageEngine(MagikInteropUtils.fromMagikString(body)));
	}

	@MagikMethod("new_json()")
	public static AzureServiceBusMessage newJson(Object self, Object body) {
		return new AzureServiceBusMessage(
			AzureServiceBusMessageEngine.json(MagikInteropUtils.fromMagikString(body)));
	}

	@MagikMethod("new_xml()")
	public static AzureServiceBusMessage newXml(Object self, Object body) {
		return new AzureServiceBusMessage(
			AzureServiceBusMessageEngine.xml(MagikInteropUtils.fromMagikString(body)));
	}

	@MagikMethod("set_session_id()")
	public final AzureServiceBusMessage setSessionId(Object value) {
		message.setSessionId(MagikInteropUtils.fromMagikString(value));
		return this;
	}

	@MagikMethod("set_correlation_id()")
	public final AzureServiceBusMessage setCorrelationId(Object value) {
		message.setCorrelationId(MagikInteropUtils.fromMagikString(value));
		return this;
	}

	@MagikMethod("set_message_id()")
	public final AzureServiceBusMessage setMessageId(Object value) {
		message.setMessageId(MagikInteropUtils.fromMagikString(value));
		return this;
	}

	@MagikMethod("set_subject()")
	public final AzureServiceBusMessage setSubject(Object value) {
		message.setSubject(MagikInteropUtils.fromMagikString(value));
		return this;
	}

	@MagikMethod("set_content_type()")
	public final AzureServiceBusMessage setContentType(Object value) {
		message.setContentType(MagikInteropUtils.fromMagikString(value));
		return this;
	}

	@MagikMethod("set_application_property()")
	public final AzureServiceBusMessage setApplicationProperty(Object name, Object value) {
		message.setApplicationProperty(
			MagikInteropUtils.fromMagikString(name),
			MagikInteropUtils.fromMagikString(value));
		return this;
	}

	@MagikMethod("set_scheduled_enqueue_time()")
	public final AzureServiceBusMessage setScheduledEnqueueTime(Object isoTime) {
		message.setScheduledEnqueueTime(MagikInteropUtils.fromMagikString(isoTime));
		return this;
	}

	public AzureServiceBusMessageEngine getEngine() {
		return message;
	}
}
