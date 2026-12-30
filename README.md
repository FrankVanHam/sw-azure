# sw-azure
Smallworld Azure integration

This repository contains tools for integrating Smallworld with Azure.
The azure_prd product is the main Smallworld product to load. This product is tested in release 5.3.6.1

## Loading the product
Load the product and modules in the normal Smallworld way:
```
smallworld_product.add_product("C:\Users\beheerder\Documents\GitHub\sw-azure\azure_prd")
sw_module_manager.load_module(:azure_keyvault)
sw_module_manager.load_module(:azure_blob_storage)
sw_module_manager.load_module(:azure_servicebus)
sw_module_manager.load_module(:azure_apim)
sw_module_manager.load_module(:azure_app_configuration)
sw_module_manager.load_module(:azure_redis)
```

The product contains the following modules:
* *azure_credential*: this module contains the code to identify with Azure. This is a base requirement for any interaction with Azure.
* *azure_keyvault*: this module provides support for reading, writing and listing secrets and certificates.
* *azure_blob_storage*: this module provides support for readling, writing and listing blobs (files) in the Azure blob storage.
* *azure_servicebus*: this module provides queue and topic messaging, sessions, dead-letter subqueues, scheduled delivery, subscription rules, and entity administration.
* *azure_apim*: this module enables the java http module enabling access to APIs
* *azure_app_configuration*: this module provides runtime read access to App Configuration settings, labels, feature flags and Key Vault references.
* *azure_redis*: this module provides runtime string, binary, counter, lock, pub/sub and cache operations for Azure Cache for Redis.

## Documentation

## Identity

Provides a consistent way for Smallworld to authenticate to Azure. On an Azure VM, managed identity avoids storing credentials in local files; developers can use their Azure sign-in while developing.

[Read the Identity documentation](doc/identity.md)

## Key-vault integration

Lets Smallworld retrieve secrets and certificates from Azure Key Vault instead of keeping passwords, API keys, or certificate material in plain-text application files.

[Read the Key-vault integration documentation](doc/key-vault.md)

## Storage

Gives Smallworld a managed place to store and retrieve files such as exports, reports, attachments, and other data without relying on local VM disks or shared folders.

[Read the Storage documentation](doc/storage.md)

## Service Bus

Connects Smallworld to queues and topics so it can send work to other systems and process incoming work asynchronously, without tightly coupling desktop actions to backend availability.

[Read the Service Bus documentation](doc/service-bus.md)

## App Configuration

Lets Smallworld read shared, environment-specific settings and feature flags from Azure rather than duplicating configuration across VM files and installations; Key Vault references keep secrets out of settings. You want to use this, for example, for settings that should be managed by others than the developer, settings you want to be able to change without doing a new deployment. A classical example are the feature toggles.

[Read the App Configuration documentation](doc/app-configuration.md)

## Azure Cache for Redis

Provides a shared, fast cache for Smallworld sessions on Azure VMs, reducing repeated database or API reads and enabling short-lived coordination and notifications between application instances.

[Read the Azure Cache for Redis documentation](doc/redis-cache.md)

## APIM

Shows how Smallworld can call APIs through Azure API Management, using centralized access controls rather than embedding service-specific integration logic in every client.

[Read the APIM documentation](doc/apim.md)

## development

Documents developer identity and logging practices for testing Azure integrations from a Smallworld development environment.

[Read the development documentation](doc/development.md)

## building the Java product

Explains how to build and package the Java interop bundles that let Magik call the Azure Java SDKs.

[Read the building the Java product documentation](doc/building-java.md)

## smoketest
in the repo a smoketest magik is added that I use personally to test against a dev Azure environment. A [draw io document](./sw_azure.drawio) shows the 'architecture' of the dev Azure environment.
