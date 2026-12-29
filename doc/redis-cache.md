# Azure Cache for Redis

The `azure_redis` module provides runtime cache operations for Azure Cache for
Redis. It supports string and binary values, expiration, counters, atomic
get-or-set, key namespaces, distributed short-lived locks and pub/sub.

Load the module:

```
sw_module_manager.load_module(:azure_redis)
```

Create a Redis client for the cache host and port shown in Azure. Azure Cache
for Redis commonly uses port `6380` with TLS. Retrieve the access key through
Key Vault or other approved configuration rather than embedding it in source
code:

```
_global redis << azure_redis_client.new(
	"example.redis.cache.windows.net",
	6380,
	_true,
	_unset,
	"access-key")
```

Supply a username when required by the Redis authentication configuration.
Azure Cache for Redis role and network access must be provisioned outside the
desktop application.

## Strings and expiration

Set and retrieve a namespaced value:

```
redis.set_string(
	"smallworld:desktop:user:123:map",
	"eu-west")

write(redis.get_string(
	"smallworld:desktop:user:123:map"))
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
write(redis.exists?("smallworld:desktop:user:123:map"))
redis.delete("smallworld:desktop:user:123:map")
```

The optional expiration argument is in seconds.

## Binary values

Binary values are passed as Base64 strings. This keeps the Magik API text-safe
while preserving the original bytes:

```
redis.set_bytes(
	"smallworld:export:job:123",
	"AAEC/w==",
	3600)

_global base64 << redis.get_bytes(
	"smallworld:export:job:123")
```

The application can use `base64` to reconstruct a byte array or file payload.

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
_if redis.acquire_lock?(
	"smallworld:job:report:123",
	30)
_then
	# perform the short operation
	redis.renew_lock?("smallworld:job:report:123", 30)
	redis.release_lock?("smallworld:job:report:123")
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

