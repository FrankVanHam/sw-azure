package com.fvh.sw.azure.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AzureAppConfigurationSetting {
	private final String key;
	private final String label;
	private final String value;
	private final String contentType;
	private final boolean featureFlag;
	private final String featureId;
	private final boolean featureEnabled;
	private final boolean fromCache;
	private final List<String> featureConditions;

	public AzureAppConfigurationSetting(String key, String label, String value, String contentType,
			boolean featureFlag, String featureId, boolean featureEnabled, boolean fromCache) {
		this(key, label, value, contentType, featureFlag, featureId, featureEnabled, fromCache,
			Collections.emptyList());
	}

	public AzureAppConfigurationSetting(String key, String label, String value, String contentType,
			boolean featureFlag, String featureId, boolean featureEnabled, boolean fromCache,
			List<String> featureConditions) {
		this.key = key;
		this.label = label;
		this.value = value;
		this.contentType = contentType;
		this.featureFlag = featureFlag;
		this.featureId = featureId;
		this.featureEnabled = featureEnabled;
		this.fromCache = fromCache;
		this.featureConditions = new ArrayList<>(featureConditions);
	}

	public String getKey() {
		return key;
	}

	public String getLabel() {
		return label;
	}

	public String getValue() {
		return value;
	}

	public String getContentType() {
		return contentType;
	}

	public boolean isFeatureFlag() {
		return featureFlag;
	}

	public String getFeatureId() {
		return featureId;
	}

	public boolean isFeatureEnabled() {
		return featureEnabled;
	}

	public boolean isFromCache() {
		return fromCache;
	}

	public List<String> getFeatureConditions() {
		return Collections.unmodifiableList(featureConditions);
	}
}
