# Identity

Azure services require an identity for authentication and the assigned roles or permissions determine authorization.
The `azure_credential` module provides credentials for Azure-hosted workloads and developer environments.

The following credential types are available:

* **Managed identity**: Uses the identity assigned to an Azure compute resource, such as a virtual machine, App Service, Function App, Cloud Shell, or AKS environment. This identity can be system-assigned or user-assigned.
* **Default identity**: Uses `DefaultAzureCredential` to select the first available identity. It can use environment variables or a managed identity, and it can fall back to developer credentials, including Azure CLI authentication through `az login`. The signed-in user or its group memberships may determine authorization. This credential works with Blob Storage, Key Vault, and APIM subscription-based authorization, but not with APIM app-role authorization.
* **Interactive app identity**: Uses an Azure App registration and interactive browser authentication. The credential identifies an Azure Application (representing your application) and delegates access to the signed-in user. This supports APIM authorization by app role as well as other delegated authorization scenarios.

## which one to use?
The general advice is that your sourcecode should detect if it is running in a VM server environment or in a local development environment.  
If you are running in a VM environment you should use **Managed identity**. In some companies even the developers work on a VM server, in that case this managed identity is all you need.  
If you are running in a development environment, that has no managed identity, then you could try to use **Default identity** and ask the Azure admin to assign appropriate rights for your group to access the resource in the development environment. If that works, fine. If security is more tight using app roles for fine authentication control, then you have ask the Azure admin to register an App in Azure for your application and set it up so you get delegated the roles and authentication you need.   
This document is not a Azure guideline document, so we trust your Azure admin to know how to handle this.

Typical use:
### System Managed Identity
Preparation: 
* In Azure create a VM.
* on the VM activate the system assigned managed identity
```
_global cred << azure_credential.new_with_managed_identity()
```

### User Managed Identity
Preparation:
* Create a user managed identity: id-sw-dev-gwc-001
* note the client id: e.g. "4f4297be-ae63-49ed-86cf-ac98d953a158"
* Add the user managed identity to the VM
```
cred << azure_credential.new_with_client_id("4f4297be-ae63-49ed-86cf-ac98d953a158")
```
### Developer Managed Identity (Default)
The default identity uses a chain of different ways to retrieve the identity, including a System Managed Identity. That means that during development the developer can provide their own credentials and when deployed the system managed identity will be used.  
Preparation:
* In Azure create a group e.g.: sg-sw-dev-smallworld-dev
* Add yourself to that group
* open command prompt
* login using the Azure cli:
1) "az login" or
2) "az login --username johndoe@contoso.com --password "VerySecret" or  
3) "az login --help" for assistance
* you can close the command prompt. The identity is stored in the windows session until you logoff

```
_global cred << azure_credential.new_with_default_identity()
```
### Interactive App Identity
The interactive app identity will popup a browser and let you use MFA and SSO to authenticate and further authorise as an Azure app that is representing your Smallworld application. 
Preparation:
* In Azure create an App registration for your Smallworld application.
* Assign your user (better, your group) to it
* Assign delegation and user impersonations ar required
* For the smoke-test environment, use the app registration with client ID
  `ae6033dc-6a0f-4db6-8a39-1283e8656929` in tenant
  `b5bff123-50e8-475c-962d-a3a7cd0e9791`, configured with redirect URL
  `http://localhost`. The registration's name is not specified in the smoke test.

```
_global cred << azure_credential.new_for_interactive_browser(
		"ae6033dc-6a0f-4db6-8a39-1283e8656929",
		"b5bff123-50e8-475c-962d-a3a7cd0e9791",
		"http://localhost",
		"SWTokenCache")
```
The token cache is optional. You could use it if you find that the browser authentication pops up too much during development.


