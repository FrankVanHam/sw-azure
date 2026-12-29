package com.fvh.sw.azure.support;

import java.util.Base64;
import java.math.BigInteger;

import com.fvh.sw.azure.engine.AzureRedisClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

@MagikExemplar(@Name(value = "az_redis_client", pkg = "user"))
public class AzureRedisClient {
	private final AzureRedisClientEngine client;

	public AzureRedisClient(AzureRedisClientEngine client) {
		this.client = client;
	}

	@ExemplarInstance
	public static AzureRedisClient initialiseExemplar() {
		return new AzureRedisClient(null);
	}

	@MagikMethod("new()")
	public static AzureRedisClient _new(Object self, Object host, Object port,
			Object tls, @Optional Object username, @Optional Object password) {
		String hostValue = MagikInteropUtils.fromMagikString(host);
		int portValue = MagikInteropUtils.fromMagikInteger(port);
		boolean tlsValue = MagikInteropUtils.fromMagikBoolean(tls);
		String usernameValue = username == null ? null : MagikInteropUtils.fromMagikString(username);
		String passwordValue = password == null ? null : MagikInteropUtils.fromMagikString(password);
		return new AzureRedisClient(AzureRedisClientEngine.create(
			hostValue, portValue, tlsValue, usernameValue, passwordValue));
	}

	@MagikMethod("set_string()")
	public final void setString(Object key, Object value, @Optional Object expirationSeconds) {
		String keyValue = MagikInteropUtils.fromMagikString(key);
		String valueValue = MagikInteropUtils.fromMagikString(value);
		if (expirationSeconds == null) {
			client.setString(keyValue, valueValue);
		} else {
			client.setString(keyValue, valueValue, MagikInteropUtils.fromMagikInteger(expirationSeconds));
		}
	}

	@MagikMethod("get_string()")
	public final Object getString(Object key) {
		String value = client.getString(MagikInteropUtils.fromMagikString(key));
		return value == null ? null : MagikInteropUtils.toMagikString(value);
	}

	@MagikMethod("delete()")
	public final void delete(Object key) {
		client.deleteString(MagikInteropUtils.fromMagikString(key));
	}

	@MagikMethod("set_bytes()")
	public final void setBytes(Object key, Object base64Value, @Optional Object expirationSeconds) {
		String keyValue = MagikInteropUtils.fromMagikString(key);
		byte[] value = Base64.getDecoder().decode(MagikInteropUtils.fromMagikString(base64Value));
		if (expirationSeconds == null) {
			client.setBytes(keyValue, value);
		} else {
			client.setBytes(keyValue, value, MagikInteropUtils.fromMagikInteger(expirationSeconds));
		}
	}

	@MagikMethod("get_bytes()")
	public final Object getBytes(Object key) {
		byte[] value = client.getBytes(MagikInteropUtils.fromMagikString(key));
		return value == null ? null : MagikInteropUtils.toMagikString(Base64.getEncoder().encodeToString(value));
	}

	@MagikMethod("exists?")
	public final Object exists(Object key) {
		return MagikInteropUtils.toMagikBoolean(client.exists(MagikInteropUtils.fromMagikString(key)));
	}

	@MagikMethod("increment()")
	public final Object increment(Object key, @Optional Object amount) {
		long increment = amount == null ? 1 : MagikInteropUtils.fromMagikLong(amount);
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(
			client.increment(MagikInteropUtils.fromMagikString(key), increment)));
	}

	@MagikMethod("decrement()")
	public final Object decrement(Object key, @Optional Object amount) {
		long decrement = amount == null ? 1 : MagikInteropUtils.fromMagikLong(amount);
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(
			client.decrement(MagikInteropUtils.fromMagikString(key), decrement)));
	}

	@MagikMethod("get_or_set_string()")
	public final Object getOrSetString(Object key, Object value, @Optional Object expirationSeconds) {
		int expiration = expirationSeconds == null ? 0 : MagikInteropUtils.fromMagikInteger(expirationSeconds);
		String result = client.getOrSetString(MagikInteropUtils.fromMagikString(key),
			MagikInteropUtils.fromMagikString(value), expiration);
		return result == null ? null : MagikInteropUtils.toMagikString(result);
	}

	@MagikMethod("delete_by_prefix()")
	public final Object deleteByPrefix(Object prefix) {
		return MagikInteropUtils.toMagikBignum(BigInteger.valueOf(
			client.deleteByPrefix(MagikInteropUtils.fromMagikString(prefix))));
	}

	@MagikMethod("acquire_lock?")
	public final Object acquireLock(Object key, Object expirationSeconds) {
		return MagikInteropUtils.toMagikBoolean(client.acquireLock(
			MagikInteropUtils.fromMagikString(key),
			MagikInteropUtils.fromMagikInteger(expirationSeconds)));
	}

	@MagikMethod("renew_lock?")
	public final Object renewLock(Object key, Object expirationSeconds) {
		return MagikInteropUtils.toMagikBoolean(client.renewLock(
			MagikInteropUtils.fromMagikString(key),
			MagikInteropUtils.fromMagikInteger(expirationSeconds)));
	}

	@MagikMethod("release_lock?")
	public final Object releaseLock(Object key) {
		return MagikInteropUtils.toMagikBoolean(
			client.releaseLock(MagikInteropUtils.fromMagikString(key)));
	}

	@MagikMethod("publish()")
	public final void publish(Object channel, Object message) {
		client.publish(MagikInteropUtils.fromMagikString(channel),
			MagikInteropUtils.fromMagikString(message));
	}

	@MagikMethod("subscribe()")
	public final AzureRedisSubscription subscribe(Object channel) {
		return new AzureRedisSubscription(client.subscribe(MagikInteropUtils.fromMagikString(channel)));
	}
}
