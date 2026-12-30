package com.fvh.sw.azure.engine;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import com.azure.core.credential.AccessToken;
import redis.clients.authentication.core.IdentityProvider;
import redis.clients.authentication.core.IdentityProviderConfig;
import redis.clients.authentication.core.Token;
import redis.clients.authentication.core.TokenAuthConfig;
import redis.clients.authentication.entraid.JWToken;
import redis.clients.jedis.authentication.AuthXManager;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.params.SetParams;
import redis.clients.jedis.JedisPubSub;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;

public class AzureRedisClientEngine {
	private static final String REDIS_SCOPE = "https://redis.azure.com/.default";
	private final JedisPooled client;
	private final AuthXManager authXManager;
	private final Map<String, String> lockOwners = new ConcurrentHashMap<>();

	public AzureRedisClientEngine(JedisPooled client) {
		this(client, null);
	}

	private AzureRedisClientEngine(JedisPooled client, AuthXManager authXManager) {
		this.client = client;
		this.authXManager = authXManager;
	}

	public static AzureRedisClientEngine create(String host, int port, boolean tls,
			String username, String password) {
		String user = username == null || username.isEmpty() ? null : username;
		DefaultJedisClientConfig.Builder builder = DefaultJedisClientConfig.builder()
			.ssl(tls);
		if (user != null) {
			builder.user(user);
		}
		if (password != null && !password.isEmpty()) {
			builder.password(password);
		}
		JedisPooled pooled = new JedisPooled(
			new HostAndPort(host, port),
			builder.build());
		return new AzureRedisClientEngine(pooled);
	}

	public static AzureRedisClientEngine createWithCredential(AzureCredentialEngine credential,
			String host, int port, boolean tls) {
		if (credential == null) {
			throw new IllegalArgumentException("Azure credential is required for Redis token authentication");
		}

		AuthXManager tokenManager = createAuthXManager(credential);
		tokenManager.start();
		try {
			DefaultJedisClientConfig config = DefaultJedisClientConfig.builder()
				.ssl(tls)
				.authXManager(tokenManager)
				.build();
			JedisPooled pooled = new JedisPooled(new HostAndPort(host, port), config);
			return new AzureRedisClientEngine(pooled, tokenManager);
		} catch (RuntimeException exception) {
			tokenManager.stop();
			throw exception;
		}
	}

	static AuthXManager createAuthXManager(AzureCredentialEngine credential) {
		IdentityProviderConfig identityProviderConfig = new IdentityProviderConfig() {
			@Override
			public IdentityProvider getProvider() {
				return new IdentityProvider() {
					@Override
					public Token requestToken() {
						AccessToken accessToken = credential.getToken(REDIS_SCOPE);
						return new JWToken(accessToken.getToken());
					}
				};
			}
		};

		TokenAuthConfig tokenAuthConfig = TokenAuthConfig.builder()
			.expirationRefreshRatio(0.75f)
			.lowerRefreshBoundMillis(120_000)
			.tokenRequestExecTimeoutInMs(10_000)
			.maxAttemptsToRetry(5)
			.delayInMsToRetry(100)
			.identityProviderConfig(identityProviderConfig)
			.build();
		return new AuthXManager(tokenAuthConfig);
	}

	public void setString(String key, String value) {
		client.set(key, value);
	}

	public void setString(String key, String value, int expirationSeconds) {
		client.setex(key, expirationSeconds, value);
	}

	public String getString(String key) {
		return client.get(key);
	}

	public void deleteString(String key) {
		client.del(key);
	}

	public void setBytes(String key, byte[] value) {
		client.set(key.getBytes(StandardCharsets.UTF_8), value);
	}

	public void setBytes(String key, byte[] value, int expirationSeconds) {
		client.setex(key.getBytes(StandardCharsets.UTF_8), expirationSeconds, value);
	}

	public byte[] getBytes(String key) {
		return client.get(key.getBytes(StandardCharsets.UTF_8));
	}

	public boolean exists(String key) {
		return client.exists(key);
	}

	public long increment(String key, long amount) {
		return client.incrBy(key, amount);
	}

	public long decrement(String key, long amount) {
		return client.decrBy(key, amount);
	}

	public String getOrSetString(String key, String value, int expirationSeconds) {
		String existing = client.get(key);
		if (existing != null) {
			return existing;
		}
		SetParams params = expirationSeconds > 0
			? SetParams.setParams().nx().ex(expirationSeconds)
			: SetParams.setParams().nx();
		String result = client.set(key, value, params);
		return "OK".equals(result) ? value : client.get(key);
	}

	public long deleteByPrefix(String prefix) {
		List<String> keys = new ArrayList<>();
		for (String key : client.keys(prefix + "*")) {
			keys.add(key);
		}
		return keys.isEmpty() ? 0 : client.del(keys.toArray(new String[0]));
	}

	public boolean acquireLock(String key, int expirationSeconds) {
		String owner = UUID.randomUUID().toString();
		SetParams params = SetParams.setParams().nx().ex(expirationSeconds);
		boolean acquired = "OK".equals(client.set(key, owner, params));
		if (acquired) {
			lockOwners.put(key, owner);
		}
		return acquired;
	}

	public boolean renewLock(String key, int expirationSeconds) {
		String owner = lockOwners.get(key);
		return owner != null && owner.equals(client.get(key))
			&& client.expire(key, expirationSeconds) == 1;
	}

	public boolean releaseLock(String key) {
		String owner = lockOwners.get(key);
		if (owner == null || !owner.equals(client.get(key))) {
			return false;
		}
		boolean released = client.del(key) == 1;
		if (released) {
			lockOwners.remove(key);
		}
		return released;
	}

	public void publish(String channel, String message) {
		client.publish(channel, message);
	}

	public void close() {
		try {
			client.close();
		} finally {
			if (authXManager != null) {
				authXManager.stop();
			}
		}
	}

	public RedisSubscription subscribe(String channel) {
		RedisSubscription subscription = new RedisSubscription();
		new Thread(() -> client.subscribe(subscription.pubSub(), channel), "azure-redis-subscribe").start();
		return subscription;
	}

	public static class RedisSubscription {
		private final List<String> messages = new ArrayList<>();
		private volatile boolean stopped;
		private JedisPubSub pubSub;

		RedisSubscription() {
			pubSub = new JedisPubSub() {
				@Override
				public void onMessage(String channel, String message) {
					synchronized (messages) {
						messages.add(message);
						messages.notifyAll();
					}
				}
			};
		}

		JedisPubSub pubSub() {
			return pubSub;
		}

		public String receive() {
			synchronized (messages) {
				return messages.isEmpty() ? null : messages.remove(0);
			}
		}

		public void unsubscribe() {
			stopped = true;
			pubSub.unsubscribe();
		}

		public boolean isStopped() {
			return stopped;
		}
	}
}
