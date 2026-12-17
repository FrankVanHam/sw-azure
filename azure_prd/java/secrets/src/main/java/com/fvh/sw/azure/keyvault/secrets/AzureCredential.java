package com.fvh.sw.azure.keyvault.secrets;

import com.azure.core.credential.TokenCredential;
import com.azure.identity.ManagedIdentityCredentialBuilder;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * The Credential to establish identity. 
 */
@MagikExemplar(@Name("az_credential"))
public class AzureCredential {
	private final TokenCredential _credential;
	
	public AzureCredential(TokenCredential credential) {
		_credential = credential;
	}

	@ExemplarInstance
	public static AzureCredential initialiseExemplar() {
		return new AzureCredential(null);
	}
	
	public TokenCredential getCredential() {
		return _credential;
	}	

	// This method returns a new managed identity azure credential
	@MagikMethod("new_with_managed_identity()")
	public static AzureCredential _newWithManagedIdentity(Object self) {
		var credential = new ManagedIdentityCredentialBuilder().
				build();
		return new AzureCredential(credential);
	}

	// This method returns a new default identity azure credential
	@MagikMethod("new_with_default_identity()")
	public static AzureCredential _newWithDefaultIdentity(Object self) {
		var credential = new DefaultAzureCredentialBuilder().
				build();
		return new AzureCredential(credential);
	}
	
	// This method returns a new azure credential based on client-id
	@MagikMethod("new_with_client_id()")
	public static AzureCredential _newWithClientId(Object self, Object oID) {
		var ID = MagikInteropUtils.fromMagikString(oID);
		var credential = new ManagedIdentityCredentialBuilder()
				.clientId(ID)
				.build();
		return new AzureCredential(credential);
	}
}
