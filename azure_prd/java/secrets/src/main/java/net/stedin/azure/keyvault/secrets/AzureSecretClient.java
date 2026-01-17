package net.stedin.azure.keyvault.secrets;

import java.util.ArrayList;

import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.azure.security.keyvault.secrets.models.KeyVaultSecret;
import com.azure.security.keyvault.secrets.models.SecretProperties;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * The SecretClient class connects to a vault linked to the compute resource it is running on. 
 */
@MagikExemplar(@Name("az_secret_client"))
public class AzureSecretClient {
	private final SecretClient _secretClient;

	public AzureSecretClient(SecretClient secretClient) {
		_secretClient = secretClient;
	}

	@ExemplarInstance
	public static AzureSecretClient initialiseExemplar() {
		return new AzureSecretClient(null);
	}

	// This method returns a new instance of the secret client on the vault named oVaultName
	@MagikMethod("new()")
	public static AzureSecretClient _new(Object self, Object oAzureCredential, Object oVaultName) {
		var vaultName = MagikInteropUtils.fromMagikString(oVaultName);
		String keyVaultUri = "https://" + vaultName + ".vault.azure.net";
		var credentials = ((AzureCredential) oAzureCredential).getCredential();
		var secretClient = new SecretClientBuilder()
			.vaultUrl(keyVaultUri)
			.credential(credentials)
			.buildClient();
		return new AzureSecretClient(secretClient);
	}
	 
	// Return the secret stored at name oName
	@MagikMethod("get_secret()")
	public final Object getSecret(Object oName) {
		var name = MagikInteropUtils.fromMagikString(oName);
		KeyVaultSecret retrievedSecret = _secretClient.getSecret(name);
		var secret = retrievedSecret.getValue();
		return MagikInteropUtils.toMagikString(secret);
    }
	
	// Return the secret stored at name oName with version oVersion
	@MagikMethod("get_secret_with_version()")
	public final Object getSecretWithVersion(Object oName, Object oVersion) {
		var name = MagikInteropUtils.fromMagikString(oName);
		var version = oVersion != null ? MagikInteropUtils.fromMagikString(oVersion): null;
		KeyVaultSecret retrievedSecret = _secretClient.getSecret(name, version);
		var secret = retrievedSecret.getValue();
		return MagikInteropUtils.toMagikString(secret);
    }
	
	// List all secrets
	@MagikMethod("list_secrets()")
	public final Object[] listSecrets() {
	var list = new ArrayList<Object>();
	 for (SecretProperties secret : _secretClient.listPropertiesOfSecrets()) {
		 var name = secret.getName();
		 var mName = MagikInteropUtils.toMagikString(name);
		 var version = secret.getVersion();
		 var mVersion = (version != null) ? MagikInteropUtils.toMagikString(version): null;
		 list.add(new Object[] {mName, mVersion});
	 }
	 return list.toArray();
	}
}
