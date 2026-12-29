package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureCredentialEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikDocumentation;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.MagikPragma;
import com.gesmallworld.magik.commons.interop.annotations.MagikPragma.ClassifyLevel;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * The Credential to establish identity. 
 */
@MagikExemplar(@Name("az_credential"))
public class AzureCredential {
	private final AzureCredentialEngine _credential;
	
	AzureCredential(AzureCredentialEngine credential) {
		_credential = credential;
	}

	@ExemplarInstance
	public static AzureCredential initialiseExemplar() {
		return new AzureCredential(null);
	}
	
	AzureCredentialEngine getCredential() {
		return _credential;
	}	

	// This method returns a new managed identity azure credential
	@MagikMethod("new_with_managed_identity()")
	public static AzureCredential _newWithManagedIdentity(Object self) {
		return new AzureCredential(AzureCredentialEngine.managedIdentity());
	}

	// This method returns a new default identity azure credential
	@MagikMethod("new_with_default_identity()")
	public static AzureCredential _newWithDefaultIdentity(Object self) {
		return new AzureCredential(AzureCredentialEngine.defaultIdentity());
	}
	
	// This method returns a new azure credential based on client-id
	@MagikMethod("new_with_client_id()")
	public static AzureCredential _newWithClientId(Object self, Object oID) {
		var ID = MagikInteropUtils.fromMagikString(oID);
		return new AzureCredential(AzureCredentialEngine.managedIdentity(ID));
	}

	@MagikMethod("new_for_interactive_browser()")
	@MagikPragma(classifyLevel = ClassifyLevel.ADVANCED, topics = {"auth"})
	@MagikDocumentation(documentation = "Creates an interactive browser credential. CLIENT_ID and TENANT_ID "
		+ "are strings identifying the application and tenant. REDIRECT_URL is a string containing the registered "
		+ "redirect URI. Optional TOKEN_CACHE_NAME enables a persistent Java token cache with that name. "
		+ "Returns an AzureCredential; cached authentication is used when available, and browser interaction occurs "
		+ "only when required.")
	public static AzureCredential _newForInteractiveBrowser(
			Object self, Object oClientId, Object oTenantId, Object oRedirectUrl,
			@Optional Object oTokenCacheName) {
		var clientId = MagikInteropUtils.fromMagikString(oClientId);
		var tenantId = MagikInteropUtils.fromMagikString(oTenantId);
		var redirectUrl = MagikInteropUtils.fromMagikString(oRedirectUrl);
		var tokenCacheName = oTokenCacheName == null
			? null : MagikInteropUtils.fromMagikString(oTokenCacheName);
		return new AzureCredential(AzureCredentialEngine.interactiveBrowser(
			clientId, tenantId, redirectUrl, tokenCacheName));
	}

	@MagikMethod("get_access_token()")
	@MagikPragma(classifyLevel = ClassifyLevel.ADVANCED, topics = {"auth"})
	@MagikDocumentation(documentation = "Requests an access token for the API identified by API_RESOURCE, "
		+ "a scope such as api://<application-id>/.default or api://<application-id>/Calculator.Access. "
		+ "A permission is mandatory and must follow a slash at the end of the resource. The caller must not "
		+ "append /.default or another permission when the resource is passed to this method. "
		+ "Use /.default when no named application permission is known. Returns the access-token string; "
		+ "authentication failures are raised as java_error.")
	public final Object getAccessToken(Object oApiResource) {
		var apiResource = MagikInteropUtils.fromMagikString(oApiResource);
		var accessToken = _credential.getAccessToken(apiResource);
		return MagikInteropUtils.toMagikString(accessToken);
	}
}
