# App Configuration

The `azure_app_configuration` module provides runtime read access to Azure App
Configuration settings. It supports environment labels, key prefixes, feature
flags and Azure Key Vault references.

Load the module:

```
sw_module_manager.load_module(:azure_app_configuration)
```

Preparation:
* Create App Configuration `appcs-sw-dev-gwc-001` at
  `https://appcs-sw-dev-gwc-001.azconfig.io`.
* Create the unlabelled setting `smallworld/database/settings` containing
  JSON with a `cache_memory` property.
* Create and enable the unlabelled feature flag `use-meridian-api`.

The labelled settings and other keys below are illustrative and require
separate preparation.

Create an App Configuration credential and client. In a production Azure VM,
use managed identity. For development environments, default identity can use
the Azure CLI login:

```
_global cred << azure_credential.new_with_managed_identity()
_global app_config << azure_app_configuration_client.new(
	cred,
	"https://appcs-sw-dev-gwc-001.azconfig.io")
```

The Azure admin must grant the application identity permission to read
configuration settings and, if Key Vault references are used, permission to
read the referenced secrets.

## Reading one setting

Read a setting without a label:

```
_global setting << app_config.get_setting("smallworld/database/settings")
write(setting.value())
```

Read a setting for an environment label. Note that the unique identifier for a value
is the key combined with the label. So multiple values can be stored with the same 
key, asl long as they have different labels.

```
_global setting << app_config.get_setting(
	"smallworld/database/url",
	"v1")
write(setting.value())
write(setting.label())
write(setting.content_type())
```

`setting.value()` returns the setting value as a string. `setting.label()`
returns the label or `_unset` where no label is available.
`setting.content_type()` returns the content type or `_unset`.
`setting.from_cache?` indicates whether the returned value came from the
last successfully cached result because Azure was unavailable.

## Listing settings

List settings with a key prefix and optional label:

```
_for setting _over app_config.list_settings(
	"v1",
	"smallworld/database/").fast_elements()
_loop
	write(setting.key(), " = ", setting.value())
_endloop
```

The key prefix is optional. To list all settings for one label, pass the label
and omit the prefix:

```
_global production_settings << app_config.list_settings("v2")
```

To list all settings in the application prefix, omit the label:

```
_global settings << app_config.list_settings(
	_unset,
	"smallworld/")
```

## Labels and environments

Use labels for variants such as `v1`, `v2`. Request the label appropriate to the current VM or application
deployment.

A common key structure is a hierarchy based on forward slashes /

```
smallworld/database/url
smallworld/database/properties
```

The application should use the same key prefix and label consistently during
startup and refresh operations.

## Key Vault references

When a setting uses App Configuration's Key Vault reference content type, the
module resolves the secret through the configured Azure credential and returns
the secret value as `setting.value()`. The application should not store the
secret in source code or configuration files.

The Key Vault reference requires both read access to the App Configuration
setting and read access to the referenced Key Vault secret.

## Feature flags

Read feature flag information using a setting whose key starts with
`.appconfig.featureflag/`:

```
_global flag << app_config.get_setting(
	".appconfig.featureflag/use-meridian-api")

_if flag.feature_flag? _andif flag.feature_enabled?
_then
	write("Meridian API is enabled")
_endif

write(flag.feature_id())
_for condition _over flag.feature_conditions().fast_elements()
_loop
	write(condition)
_endloop
```

`feature_flag?` reports whether the setting is a feature flag.
`feature_enabled?` reports the flag's enabled state.
`feature_id()` returns the feature ID, and `feature_conditions()` returns the
names of configured feature filters. You can use these to apply the feature flag only to clients that meet some condition you agree (for example, only clients in zealand area) to perform some A/B testing.

## Refresh and cached values

Refresh settings manually, or repeat the operation on an application timer:

```
_global refreshed << app_config.refresh(
	"production",
	"smallworld/production/")
```

The module keeps the last successfully read setting values in memory. If a
single-setting read fails, `get_setting()` returns the matching cached setting
and marks it with `from_cache? = _true`. If a list or refresh operation
fails, it returns matching cached settings in the same way. If no matching
cached setting exists, Azure and network errors propagate as Java errors.

Retrieve an existing cached setting without contacting Azure:

```
_global cached << app_config.get_cached_setting(
	"smallworld/database/url",
	"v1")
```

App Configuration provision, labels, revisions and setting updates are
administrative operations and are not exposed by this module.

