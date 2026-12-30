package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureRedisClientEngine.RedisSubscription;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

@MagikExemplar(@Name(value = "az_redis_subscription", pkg = "user"))
public class AzureRedisSubscription {
	private final RedisSubscription subscription;

	public AzureRedisSubscription(RedisSubscription subscription) {
		this.subscription = subscription;
	}

	@ExemplarInstance
	public static AzureRedisSubscription initialiseExemplar() {
		return new AzureRedisSubscription(null);
	}

	@MagikMethod("receive()")
	public final Object receive() {
		String message = subscription == null ? null : subscription.receive();
		return message == null ? null : MagikInteropUtils.toMagikString(message);
	}

	@MagikMethod("unsubscribe()")
	public final void unsubscribe() {
		if (subscription != null) {
			subscription.unsubscribe();
		}
	}

	@MagikMethod("is_stopped?()")
	public final Object isStopped() {
		return MagikInteropUtils.toMagikBoolean(subscription != null && subscription.isStopped());
	}
}
