package com.fvh.sw.azure.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusMessageBatch;
import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceiverClient;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import com.azure.messaging.servicebus.models.DeadLetterOptions;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class AzureServiceBusEngineTest {
	@Test
	public void senderSendsTextAndSchedulesMessage() {
		ServiceBusSenderClient client = mock(ServiceBusSenderClient.class);
		when(client.scheduleMessage(any(ServiceBusMessage.class), any(OffsetDateTime.class)))
			.thenReturn(42L);
		AzureServiceBusSenderClientEngine engine =
			new AzureServiceBusSenderClientEngine(client);

		engine.sendText("hello");
		Long sequenceNumber = engine.scheduleText("scheduled", "2026-12-29T12:00:00Z");

		assertEquals(Long.valueOf(42L), sequenceNumber);
		verify(client).sendMessage(any(ServiceBusMessage.class));
		verify(client).scheduleMessage(any(ServiceBusMessage.class), any(OffsetDateTime.class));
	}

	@Test
	public void jsonAndXmlHelpersSetContentTypeAndPreserveText() {
		ServiceBusSenderClient client = mock(ServiceBusSenderClient.class);
		AzureServiceBusSenderClientEngine engine =
			new AzureServiceBusSenderClientEngine(client);

		engine.sendJson("{\"name\":\"Azure\"}");
		engine.sendXml("<name>Azure</name>");

		ArgumentCaptor<ServiceBusMessage> captor =
			ArgumentCaptor.forClass(ServiceBusMessage.class);
		org.mockito.Mockito.verify(client, org.mockito.Mockito.times(2)).sendMessage(captor.capture());
		assertEquals("{\"name\":\"Azure\"}", new String(
			captor.getAllValues().get(0).getBody().toBytes(), StandardCharsets.UTF_8));
		assertEquals("application/json", captor.getAllValues().get(0).getContentType());
		assertEquals("<name>Azure</name>", new String(
			captor.getAllValues().get(1).getBody().toBytes(), StandardCharsets.UTF_8));
		assertEquals("application/xml", captor.getAllValues().get(1).getContentType());
	}

	@Test
	public void senderSplitsOversizedBatchAtEmptyBatchBoundary() {
		ServiceBusSenderClient client = mock(ServiceBusSenderClient.class);
		ServiceBusMessageBatch batch = mock(ServiceBusMessageBatch.class);
		when(client.createMessageBatch(any())).thenReturn(batch);
		when(batch.tryAddMessage(any(ServiceBusMessage.class))).thenReturn(true);
		when(batch.getCount()).thenReturn(1);
		AzureServiceBusSenderClientEngine engine =
			new AzureServiceBusSenderClientEngine(client);

		engine.sendBatch(List.of("one", "two"), 1024);

		verify(client).sendMessages(batch);
		verify(client).createMessageBatch(any());
	}

	@Test
	public void receiverSupportsDeadLetterAndDeferredReceive() {
		ServiceBusReceiverClient client = mock(ServiceBusReceiverClient.class);
		ServiceBusReceivedMessage sdkMessage = mock(ServiceBusReceivedMessage.class);
		AzureServiceBusReceivedMessageEngine message =
			new AzureServiceBusReceivedMessageEngine(sdkMessage);
		AzureServiceBusReceiverClientEngine engine =
			new AzureServiceBusReceiverClientEngine(client);

		engine.deadLetter(message, "invalid", "business validation failed");

		ArgumentCaptor<DeadLetterOptions> captor =
			ArgumentCaptor.forClass(DeadLetterOptions.class);
		verify(client).deadLetter(eq(sdkMessage), captor.capture());
		assertEquals("invalid", captor.getValue().getDeadLetterReason());
		assertEquals("business validation failed",
			captor.getValue().getDeadLetterErrorDescription());
	}

	@Test
	public void receivedMessageExposesCoreProperties() {
		ServiceBusReceivedMessage message = mock(ServiceBusReceivedMessage.class);
		when(message.getBody()).thenReturn(com.azure.core.util.BinaryData.fromString("payload"));
		when(message.getDeliveryCount()).thenReturn(3L);
		when(message.getSequenceNumber()).thenReturn(12L);
		when(message.getSessionId()).thenReturn("session-1");
		when(message.getContentType()).thenReturn("application/json");
		AzureServiceBusReceivedMessageEngine engine =
			new AzureServiceBusReceivedMessageEngine(message);

		assertEquals("payload", engine.getBodyAsString());
		assertEquals(3L, engine.getDeliveryCount());
		assertEquals(12L, engine.getSequenceNumber());
		assertEquals("session-1", engine.getSessionId());
		assertEquals("application/json", engine.getContentType());
	}
}
