# Service Bus

The `azure_servicebus` module provides Azure Service Bus queue and topic
messaging using the Azure Java SDK.

Load the module:

```
sw_module_manager.load_module(:azure_servicebus)
```

Preparation:
* Create the Service Bus namespace `sb-sw-deb-gwc`
  (`sb-sw-deb-gwc.servicebus.windows.net`).
* Add the queue `sbq-smallworld-jobs`.
* Add the topic `sbt-smallworld-events` with subscriptions
  `sbts-acounting` and `sbts-processing`.

Create a namespace client:

```
_global cred << azure_credential.new_with_default_identity()
_global service_bus << azure_service_bus_client.new(
	cred,
	"sb-sw-deb-gwc.servicebus.windows.net")
```

The fully qualified namespace is the Service Bus namespace host name shown in
the Azure portal. Assign the Azure role "Azure Service Bus Data Sender" or
"Azure Service Bus Data Receiver" as appropriate. Receiver and administration
operations also require Azure Service Bus Data Owner or the corresponding
management permissions for the operations being performed.

These examples send or settle messages on live entities. Use a dedicated test
namespace or coordinate with other users before running them. Session examples
also require a queue configured for sessions.

## Queues

Create a queue sender and send a JSON message. The helper sets the
`application/json` content type:

```
_global sender << service_bus.create_queue_sender("sbq-smallworld-jobs")
sender.send_json("{\"event\":\"order-created\",\"orderId\":123}")
sender.close()
```

The smoke test instead sends a message object containing the following JSON:

```
_global sender << service_bus.create_queue_sender("sbq-smallworld-jobs")
_global json_string << json_encoder.new().generate_string(
	hash_table.new_with(:id, 0, :text, "Hello World"))
_global message << azure_service_bus_message.new_json(json_string)
sender.send(message)
sender.close()
```

Use a message object to attach session, correlation, subject,
application-property, or scheduled-enqueue metadata:

```
_global message << azure_service_bus_message.new_json("{\"orderId\":123}")
message.set_session_id("order-123")
message.set_correlation_id("request-456")
message.set_subject("order-created")
message.set_application_property("region", "eu-west")

_global sender << service_bus.create_queue_sender("sbq-smallworld-jobs")
sender.send(message)
sender.close()
```

For JSON and XML payloads, use the content-type-aware message constructors.
They pass the supplied text unchanged; the module does not serialize objects
or validate the payload format:

```
_global json_message << azure_service_bus_message.new_json(
	"{\"orderId\":123}")
_global xml_message << azure_service_bus_message.new_xml(
	"<order><id>123</id></order>")

_global sender << service_bus.create_queue_sender("sbq-smallworld-jobs")
sender.send(json_message)
sender.send(xml_message)
sender.close()
```

For simple sends, `sender.send_json(body)` and `sender.send_xml(body)` set
`application/json` and `application/xml` automatically:

```
_global sender << service_bus.create_queue_sender("sbq-smallworld-jobs")
sender.send_json("{\"orderId\":123}")
sender.send_xml("<order><id>123</id></order>")
sender.close()
```

Create a receive-and-settle receiver with peek-lock mode:

```
_global receiver << service_bus.create_queue_receiver(
	"sbq-smallworld-jobs",
	"peek_lock")

_for message _over receiver.receive_messages(1, 50).fast_elements()
_loop
	write(message.content_type())
	write(message.body())
	receiver.complete(message)
_endloop

receiver.close()
```

`"peek_lock"` allows `complete()`, `abandon()`, `defer()`, and `dead_letter()`.
`"receive_and_delete"` permanently consumes a received message and does not
support settlement operations.
`message.content_type()` returns the MIME content type, such as
`"application/json"` or `"application/xml"`, or `_unset` if the sender did not
set one.

Abandon a message to make it available for redelivery:

```
receiver.abandon(message)
```

Dead-letter a message with a reason and description:

```
receiver.dead_letter(
	message,
	"InvalidOrder",
	"The order failed business validation.")
```

Receive the dead-letter subqueue for a queue:

```
_global dlq << service_bus.create_queue_receiver(
	"sbq-smallworld-jobs",
	"peek_lock",
	"dead_letter")
```

The transfer dead-letter subqueue is available with `"transfer_dead_letter"`.
For topics and subscriptions, dead-letter subqueues use the same subqueue
argument with `create_subscription_receiver()`.

Peek without settlement:

```
_for message _over receiver.peek_messages(10).fast_elements()
_loop
	write(message.body())
_endloop
```

Defer a message and receive it later by sequence number:

```
receiver.defer(message)
_global deferred << receiver.receive_deferred_message(
	message.sequence_number())
```

Renew a peek-lock or session lock when processing may exceed the configured
lock duration:

```
receiver.renew_message_lock(message)
receiver.renew_session_lock()
```

## Batches and scheduled delivery

Send several texts as individual operations:

```
sender.send_texts({"one", "two", "three"})
```

Create a transport-sized or size-limited batch:

```
sender.send_batch({"one", "two", "three"}, 256)
```

When no maximum size is required, omit the optional size argument:

```
sender.send_batch({"one", "two", "three"})
```

Schedule a message for later delivery using an ISO 8601 timestamp:

```
_global sequence_number << sender.schedule_text(
	"delayed order",
	"2026-12-29T14:00:00Z")

sender.cancel_scheduled_message(sequence_number)
```

## Sessions

Messages with a session ID are ordered and processed as a session. Create a
session receiver and accept a known session or the next available session:

```
_global session_receiver << service_bus.create_queue_session_receiver(
	"sbq-smallworld-jobs",
	"peek_lock")

_global session << session_receiver.accept_session("order-123")
```

Or acquire the next available session:

```
_global session << session_receiver.accept_next_session()
```

The returned session receiver is an ordinary `azure_service_bus_receiver`;
use `receive_messages()`, settlement, deferral, dead-letter, and lock renewal
methods on it. Close both the session receiver and accepted receiver when done.

## Topics and subscriptions

Send a JSON message to a topic:

```
_global topic_sender << service_bus.create_topic_sender("sbt-smallworld-events")
topic_sender.send_json("{\"event\":\"order-created\"}")
topic_sender.close()
```

The smoke test sends this message object to the same topic:

```
_global topic_sender << service_bus.create_topic_sender("sbt-smallworld-events")
_global json_string << json_encoder.new().generate_string(
	hash_table.new_with(:id, 0, :event, "Hello World"))
_global message << azure_service_bus_message.new_json(json_string)
topic_sender.send(message)
topic_sender.close()
```

Receive from a subscription:

```
_global subscription << service_bus.create_subscription_receiver(
	"sbt-smallworld-events",
	"sbts-acounting",
	"peek_lock")

_for message _over subscription.receive_messages(1, 50).fast_elements()
_loop
	subscription.complete(message)
_endloop
```

Subscription filters and rules are provisioned and maintained by Service Bus
administrators. This module only sends to topics and receives from
preconfigured subscriptions; configure each subscription's rules outside the
application.

## Administration (administrator or deployment tooling)

Queues, topics, and subscriptions must be provisioned and configured by
administrators or deployment tooling. The optional administration client
exposes entity existence checks and queue or subscription message counts for
operational monitoring:

```
_global administration << service_bus.create_administration_client()

write(administration.queue_exists?("sbq-smallworld-jobs"))
write(administration.topic_exists?("sbt-smallworld-events"))
write(administration.subscription_exists?("sbt-smallworld-events", "sbts-acounting"))
write(administration.get_queue_active_message_count("sbq-smallworld-jobs"))
write(administration.get_queue_dead_letter_message_count("sbq-smallworld-jobs"))
write(administration.get_subscription_active_message_count("sbt-smallworld-events", "sbts-acounting"))
write(administration.get_subscription_dead_letter_message_count("sbt-smallworld-events", "sbts-acounting"))

administration.close()
```

The administration client requires namespace management permissions.
Auto-delete, TTL, forwarding, duplicate detection, partitioning, lock duration,
and status settings can be configured with Azure portal or management tooling
before using the corresponding clients.

