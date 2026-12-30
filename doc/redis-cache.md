# Azure Cache for Redis

The `azure_redis` module provides runtime cache operations for Azure Cache for
Redis. It supports string and binary values, expiration, counters, atomic
get-or-set, key namespaces, distributed short-lived locks and pub/sub.

Load the module:

```
sw_module_manager.load_module(:azure_redis)
```

Preparation:
* Create Azure Managed Redis `amr-sw-dev` with host
  `amr-sw-dev.germanynorth.redis.azure.net`, TLS port `10000`.
* setup IAM to allow access through you user group and managed instances
* do not forget to setup user authorisation for each user and managed identity that requires access. It feels like double work, but it is required.

Create a Redis client for the cache host and port shown in Azure. For
Microsoft Entra authentication, add the identity to the cache's Microsoft
Entra authentication users and supply its `azure_credential`. The module
requests renewable tokens for the Azure Redis scope and derives the Redis
username from the token's Entra `oid` claim, so neither the username nor a
Redis password needs to be stored in application configuration. Azure Cache
for Redis commonly uses port `6380` with TLS; Azure Managed Redis uses the
endpoint and port configured for that cache.

```
_global cred << azure_credential.new_with_managed_identity()
_global redis << azure_redis_client.new(
	cred,
	"amr-sw-dev.germanynorth.redis.azure.net",
	10000,
	_true)
```

For local development, create `cred` with
`azure_credential.new_with_default_identity()`. The token's `oid` must
correspond to an identity configured as a user on the cache. In Azure Managed
Redis, add the user, service principal, or managed identity under the cache's
**Authentication > Microsoft Entra Authentication > User or service
principal** settings. The credential chain may select an identity other than
the one expected, so verify which principal actually obtained the token.

An access-key constructor is also available for caches configured for
password authentication. Retrieve the key from Key Vault rather than
embedding it in source code:

```
_global redis << azure_redis_client.new_with_access_key(
	"amr-sw-dev.germanynorth.redis.azure.net",
	10000,
	_true,
	_unset,
	access_key)
```

Close the client when it is no longer needed. This also stops token refresh:

```
redis.close()
```

Azure Cache for Redis role assignments, authentication mode, and network
access must be provisioned outside the desktop application.

## Strings and expiration

These examples write to and delete keys in the live cache. Use a dedicated test
cache or coordinate with other users before running them.

Set and retrieve the smoke-test value with a 60-second expiration:

```
redis.set_string(
	"smoketest-key",
	"smoketest-value",
	60)

write(redis.get_string(
	"smoketest-key"))
```

Set a value for a limited time:

```
redis.set_string(
	"smallworld:api:address-search:abc",
	"{\"result\":\"cached\"}",
	300)
```

Check for a key and delete it:

```
write(redis.exists?("smoketest-key"))
redis.delete("smoketest-key")
```

The optional expiration argument is in seconds.

## Binary values

Binary values are passed as Base64 strings. This keeps the Magik API text-safe
while preserving the original bytes:

```
_global bytes_in << byte_vector.new_with(123, 12, 22)
_global encoder << sw:base64_converter.new_binary_to_text()
redis.set_bytes("smallworld:payload:123", encoder.translate(bytes_in), 3600)

_global base64 << redis.get_bytes("smallworld:payload:123")
_global decoder << sw:base64_converter.new_text_to_binary()
_global bytes_out << decoder.translate(base64)
write(bytes_in.eq?(bytes_out))
```

As in the smoke test, the encoded value is decoded back to a byte vector.

## Counters and atomic get-or-set

Increment or decrement a cached counter:

```
write(redis.increment("smallworld:api:searches", 1))
write(redis.decrement("smallworld:api:searches", 1))
```

The amount is optional and defaults to `1`.

Read an existing value or create it with an expiration:

```
_global value << redis.get_or_set_string(
	"smallworld:api:address:cached",
	"{\"status\":\"new\"}",
	60)
```

Use Redis as a cache, not as the only copy of persistent data. Redis outages
must fall back to the application's source data or a local cache.

## Deleting application namespaces

Delete keys for an application namespace:

```
_global deleted << redis.delete_by_prefix(
	"smallworld:desktop:user:123:")
write(deleted)
```

`delete_by_prefix(prefix)` deletes matching keys and returns the number
deleted. Applications must use unique prefixes and should not delete Redis
keys outside their own namespace.

## Distributed short-lived locks

Acquire a lock for a short operation:

```
_if redis.acquire_lock(
	"smallworld:job:report:123",
	30)
_then
	# perform the short operation
	redis.renew_lock("smallworld:job:report:123", 30)
	redis.release_lock("smallworld:job:report:123")
_endif
```

The lock is valid only for the requested expiration period. Renew a lock while
ownership is still valid, and release it when the operation is complete.

## Pub/sub notifications

Publish a lightweight application message:

```
redis.publish(
	"smallworld:cache-invalidation",
	"map-settings")
```

Subscribe and receive application messages:

```
_global subscription << redis.subscribe(
	"smallworld:cache-invalidation")

_global message << subscription.receive()
_if message _isnt _unset
_then
	write(message)
_endif

subscription.unsubscribe()
```

Pub/sub notifications are transient and do not guarantee durable delivery.
Use Service Bus or persistent storage when delivery must survive a receiver
being offline.

Redis provisioning, firewall and access rules, data persistence and cache
administration are infrastructure operations and are not exposed by this
module.

