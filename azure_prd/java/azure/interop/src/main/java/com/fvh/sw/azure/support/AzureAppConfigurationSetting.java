package com.fvh.sw.azure.support;

import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import com.gesmallworld.magik.interop.MagikVectorUtils;

@MagikExemplar(@Name(value = "az_app_configuration_setting", pkg = "user"))
public class AzureAppConfigurationSetting {
	private final com.fvh.sw.azure.engine.AzureAppConfigurationSetting setting;

	public AzureAppConfigurationSetting(com.fvh.sw.azure.engine.AzureAppConfigurationSetting setting) {
		this.setting = setting;
	}

	@ExemplarInstance
	public static AzureAppConfigurationSetting initialiseExemplar() {
		return new AzureAppConfigurationSetting(null);
	}

	@MagikMethod("key()")
	public final Object getKey() {
		return setting == null ? null : MagikInteropUtils.toMagikString(setting.getKey());
	}

	@MagikMethod("label()")
	public final Object getLabel() {
		return setting == null || setting.getLabel() == null ? null
			: MagikInteropUtils.toMagikString(setting.getLabel());
	}

	@MagikMethod("value()")
	public final Object getValue() {
		return setting == null || setting.getValue() == null ? null
			: MagikInteropUtils.toMagikString(setting.getValue());
	}

	@MagikMethod("content_type()")
	public final Object getContentType() {
		return setting == null || setting.getContentType() == null ? null
			: MagikInteropUtils.toMagikString(setting.getContentType());
	}

	@MagikMethod("is_feature_flag?")
	public final Object isFeatureFlag() {
		return MagikInteropUtils.toMagikBoolean(setting != null && setting.isFeatureFlag());
	}

	@MagikMethod("feature_id()")
	public final Object getFeatureId() {
		return setting == null || setting.getFeatureId() == null ? null
			: MagikInteropUtils.toMagikString(setting.getFeatureId());
	}

	@MagikMethod("feature_enabled?")
	public final Object isFeatureEnabled() {
		return MagikInteropUtils.toMagikBoolean(setting != null && setting.isFeatureEnabled());
	}

	@MagikMethod("from_cache?")
	public final Object isFromCache() {
		return MagikInteropUtils.toMagikBoolean(setting != null && setting.isFromCache());
	}

	@MagikMethod("feature_conditions()")
	public final Object getFeatureConditions() {
		if (setting == null) {
			return MagikVectorUtils.createMagikVector(new Object[0]);
		}
		Object[] conditions = new Object[setting.getFeatureConditions().size()];
		for (int i = 0; i < setting.getFeatureConditions().size(); i++) {
			conditions[i] = MagikInteropUtils.toMagikString(setting.getFeatureConditions().get(i));
		}
		return MagikVectorUtils.createMagikVector(conditions);
	}
}
