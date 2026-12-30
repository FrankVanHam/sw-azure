package com.fvh.sw.azure.engine;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.azure.data.appconfiguration.ConfigurationClient;
import com.azure.data.appconfiguration.ConfigurationClientBuilder;
import com.azure.data.appconfiguration.models.ConfigurationSetting;
import com.azure.data.appconfiguration.models.FeatureFlagConfigurationSetting;
import com.azure.data.appconfiguration.models.FeatureFlagFilter;
import com.azure.data.appconfiguration.models.SecretReferenceConfigurationSetting;
import com.azure.data.appconfiguration.models.SettingSelector;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;

public class AzureAppConfigurationClientEngine {
	private final ConfigurationClient client;
	private final AzureCredentialEngine credential;
	private final Map<String, AzureAppConfigurationSetting> cache = new ConcurrentHashMap<>();
	private final Map<String, SecretClient> secretClients = new ConcurrentHashMap<>();

	AzureAppConfigurationClientEngine(ConfigurationClient client, AzureCredentialEngine credential) {
		this.client = client;
		this.credential = credential;
	}

	public static AzureAppConfigurationClientEngine create(AzureCredentialEngine credential, String endpoint) {
		ConfigurationClient client = new ConfigurationClientBuilder()
			.endpoint(endpoint)
			.credential(credential.credential())
			.buildClient();
		return new AzureAppConfigurationClientEngine(client, credential);
	}

	AzureAppConfigurationClientEngine(ConfigurationClient client, AzureCredentialEngine credential,
			Map<String, AzureAppConfigurationSetting> cache) {
		this.client = client;
		this.credential = credential;
		this.cache.putAll(cache);
	}

	public AzureAppConfigurationSetting getSetting(String key, String label) {
		String cacheKey = cacheKey(key, label);
		try {
			ConfigurationSetting setting = client.getConfigurationSetting(key, label);
			AzureAppConfigurationSetting result = toSetting(setting, false);
			cache.put(cacheKey, result);
			return result;
		} catch (RuntimeException exception) {
			AzureAppConfigurationSetting cached = cache.get(cacheKey);
			if (cached != null) {
				return new AzureAppConfigurationSetting(cached.getKey(), cached.getLabel(), cached.getValue(),
					cached.getContentType(), cached.isFeatureFlag(), cached.getFeatureId(),
					cached.isFeatureEnabled(), true, cached.getFeatureConditions());
			}
			throw exception;
		}
	}

	public AzureAppConfigurationSetting getSetting(String key) {
		return getSetting(key, null);
	}

	public List<AzureAppConfigurationSetting> listSettings(String label, String keyPrefix) {
		SettingSelector selector = new SettingSelector();
		if (label != null) {
			selector.setLabelFilter(label);
		}
		if (keyPrefix != null) {
			selector.setKeyFilter(keyPrefix + "*");
		}

		try {
			List<AzureAppConfigurationSetting> result = new ArrayList<>();
			for (ConfigurationSetting setting : client.listConfigurationSettings(selector)) {
				AzureAppConfigurationSetting converted = toSetting(setting, false);
				result.add(converted);
				cache.put(cacheKey(converted.getKey(), converted.getLabel()), converted);
			}
			return result;
		} catch (RuntimeException exception) {
			List<AzureAppConfigurationSetting> fallback = new ArrayList<>();
			for (AzureAppConfigurationSetting setting : cache.values()) {
				boolean labelMatches = label == null || label.equals(setting.getLabel());
				boolean prefixMatches = keyPrefix == null || setting.getKey().startsWith(keyPrefix);
				if (labelMatches && prefixMatches) {
					fallback.add(new AzureAppConfigurationSetting(setting.getKey(), setting.getLabel(),
						setting.getValue(), setting.getContentType(), setting.isFeatureFlag(),
						setting.getFeatureId(), setting.isFeatureEnabled(), true,
						setting.getFeatureConditions()));
				}
			}
			if (!fallback.isEmpty()) {
				return fallback;
			}
			throw exception;
		}
	}

	public List<AzureAppConfigurationSetting> refresh(String label, String keyPrefix) {
		return listSettings(label, keyPrefix);
	}

	public AzureAppConfigurationSetting getCachedSetting(String key, String label) {
		AzureAppConfigurationSetting cached = cache.get(cacheKey(key, label));
		if (cached == null) {
			return null;
		}
		return new AzureAppConfigurationSetting(cached.getKey(), cached.getLabel(), cached.getValue(),
			cached.getContentType(), cached.isFeatureFlag(), cached.getFeatureId(),
			cached.isFeatureEnabled(), true, cached.getFeatureConditions());
	}

	private AzureAppConfigurationSetting toSetting(ConfigurationSetting setting, boolean fromCache) {
		String value = setting.getValue();
		boolean featureFlag = setting instanceof FeatureFlagConfigurationSetting;
		String featureId = null;
		boolean featureEnabled = false;
		List<String> featureConditions = new ArrayList<>();

		if (featureFlag) {
			FeatureFlagConfigurationSetting flag = (FeatureFlagConfigurationSetting) setting;
			featureId = flag.getFeatureId();
			featureEnabled = flag.isEnabled();
			for (FeatureFlagFilter filter : flag.getClientFilters()) {
				featureConditions.add(filter.getName());
			}
		} else if (setting instanceof SecretReferenceConfigurationSetting) {
			value = resolveSecretReference((SecretReferenceConfigurationSetting) setting);
		}

		return new AzureAppConfigurationSetting(setting.getKey(), setting.getLabel(), value,
			setting.getContentType(), featureFlag, featureId, featureEnabled, fromCache,
			featureConditions);
	}

	private String resolveSecretReference(SecretReferenceConfigurationSetting reference) {
		URI secretUri = URI.create(reference.getSecretId());
		String vaultUrl = secretUri.getScheme() + "://" + secretUri.getAuthority();
		String path = secretUri.getPath();
		String[] segments = path.split("/");
		if (segments.length < 3 || !"secrets".equalsIgnoreCase(segments[1])) {
			throw new IllegalArgumentException("Invalid Key Vault secret reference: " + reference.getSecretId());
		}
		String secretName = segments[2];
		String secretVersion = segments.length > 3 ? segments[3] : null;

		SecretClient secretClient = secretClients.computeIfAbsent(vaultUrl,
			url -> new SecretClientBuilder().vaultUrl(url).credential(credential.credential()).buildClient());
		return secretVersion == null
			? secretClient.getSecret(secretName).getValue()
			: secretClient.getSecret(secretName, secretVersion).getValue();
	}

	private String cacheKey(String key, String label) {
		return key + "\n" + (label == null ? "" : label);
	}
}
