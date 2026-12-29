package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureServiceBusSessionReceiverClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

@MagikExemplar(@Name("az_service_bus_session_receiver"))
public class AzureServiceBusSessionReceiverClient implements AutoCloseable {
	private final AzureServiceBusSessionReceiverClientEngine receiver;

	public AzureServiceBusSessionReceiverClient(AzureServiceBusSessionReceiverClientEngine receiver) {
		this.receiver = receiver;
	}

	@ExemplarInstance
	public static AzureServiceBusSessionReceiverClient initialiseExemplar() {
		return new AzureServiceBusSessionReceiverClient(null);
	}

	@MagikMethod("accept_next_session()")
	public final AzureServiceBusReceiverClient acceptNextSession() {
		return new AzureServiceBusReceiverClient(receiver.acceptNextSession());
	}

	@MagikMethod("accept_session()")
	public final AzureServiceBusReceiverClient acceptSession(Object sessionId) {
		return new AzureServiceBusReceiverClient(receiver.acceptSession(
			MagikInteropUtils.fromMagikString(sessionId)));
	}

	@MagikMethod("close()")
	@Override
	public final void close() {
		receiver.close();
	}
}
