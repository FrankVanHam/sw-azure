package com.fvh.sw.azure.support;

import java.util.List;

import com.fvh.sw.azure.engine.AzureAppConfigurationClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import com.gesmallworld.magik.interop.MagikVectorUtils;

@MagikExemplar(@Name(value = "az_app_configuration_client", pkg = "user"))
public class AzureAppConfigurationClient {
	private final AzureAppConfigurationClientEngine client;

	public AzureAppConfigurationClient(AzureAppConfigurationClientEngine client) {
		this.client = client;
	}

	@ExemplarInstance
	public static AzureAppConfigurationClient initialiseExemplar() {
		return new AzureAppConfigurationClient(null);
	}

	@MagikMethod("new()")
	public static AzureAppConfigurationClient _new(Object self, Object credential, Object endpoint) {
		AzureCredential azureCredential = (AzureCredential) credential;
		String endpointValue = MagikInteropUtils.fromMagikString(endpoint);
		return new AzureAppConfigurationClient(AzureAppConfigurationClientEngine.create(
			azureCredential.getCredential(), endpointValue));
	}

	@MagikMethod("get_setting()")
	public final AzureAppConfigurationSetting getSetting(Object key, @Optional Object label) {
		String keyValue = MagikInteropUtils.fromMagikString(key);
		String labelValue = label == null ? null : MagikInteropUtils.fromMagikString(label);
		com.fvh.sw.azure.engine.AzureAppConfigurationSetting setting = labelValue == null
			? client.getSetting(keyValue)
			: client.getSetting(keyValue, labelValue);
		return new AzureAppConfigurationSetting(setting);
	}

	@MagikMethod("list_settings()")
	public final Object listSettings(@Optional Object label, @Optional Object keyPrefix) {
		String labelValue = label == null ? null : MagikInteropUtils.fromMagikString(label);
		String prefixValue = keyPrefix == null ? null : MagikInteropUtils.fromMagikString(keyPrefix);
		List<com.fvh.sw.azure.engine.AzureAppConfigurationSetting> settings =
			client.listSettings(labelValue, prefixValue);
		Object[] values = new Object[settings.size()];
		for (int i = 0; i < settings.size(); i++) {
			values[i] = new AzureAppConfigurationSetting(settings.get(i));
		}
		return MagikVectorUtils.createMagikVector(values);
	}

	@MagikMethod("refresh()")
	public final Object refresh(@Optional Object label, @Optional Object keyPrefix) {
		return listSettings(label, keyPrefix);
	}

	@MagikMethod("get_cached_setting()")
	public final AzureAppConfigurationSetting getCachedSetting(Object key, @Optional Object label) {
		String keyValue = MagikInteropUtils.fromMagikString(key);
		String labelValue = label == null ? null : MagikInteropUtils.fromMagikString(label);
		com.fvh.sw.azure.engine.AzureAppConfigurationSetting setting =
			client.getCachedSetting(keyValue, labelValue);
		return setting == null ? null : new AzureAppConfigurationSetting(setting);
	}
}
