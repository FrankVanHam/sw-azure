package com.fvh.sw.azure.support;

import java.io.IOException;
import java.util.ArrayList;

import com.fvh.sw.azure.engine.AzureSecretClientEngine;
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
	private final AzureSecretClientEngine _secretClient;

	AzureSecretClient(AzureSecretClientEngine secretClient) {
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
		var credentials = ((AzureCredential) oAzureCredential).getCredential();
		var secretClient = AzureSecretClientEngine.create(credentials, vaultName);
		return new AzureSecretClient(secretClient);
	}
	 
	// Return the secret stored at name oName
	@MagikMethod("get_secret()")
	public final Object getSecret(Object oName) {
		var name = MagikInteropUtils.fromMagikString(oName);
		var secret = _secretClient.getSecret(name);
		return MagikInteropUtils.toMagikString(secret);
    }
	
	// Return the secret stored at name oName with version oVersion
	@MagikMethod("get_secret_with_version()")
	public final Object getSecretWithVersion(Object oName, Object oVersion) {
		var name = MagikInteropUtils.fromMagikString(oName);
		var version = oVersion != null ? MagikInteropUtils.fromMagikString(oVersion): null;
		var secret = _secretClient.getSecret(name, version);
		return MagikInteropUtils.toMagikString(secret);
    }
	
	// List all secrets
	@MagikMethod("list_secrets()")
	public final Object[] listSecrets() {
	var list = new ArrayList<Object>();
	 for (String[] secret : _secretClient.listSecrets()) {
		 var name = secret[0];
		 var mName = MagikInteropUtils.toMagikString(name);
		 var version = secret[1];
		 var mVersion = (version != null) ? MagikInteropUtils.toMagikString(version): null;
		 list.add(new Object[] {mName, mVersion});
	 }
	 return list.toArray();
	}

	// Download Full Certificate + Private Key
	@MagikMethod("download_certificate()")
	public final Object downloadCertificate(Object oName, Object oDirectory, Object oFileName) throws IOException {
		var name = MagikInteropUtils.fromMagikString(oName);
		var directory = MagikInteropUtils.fromMagikString(oDirectory);
		var fileName = MagikInteropUtils.fromMagikString(oFileName);
		return MagikInteropUtils.toMagikString(_secretClient.downloadCertificate(name, directory, fileName));
	}

		// Return the content type of the certificate stored at name oName
	@MagikMethod("get_certificate_content_type()")
	public final Object getCertificateContentType(Object oName) {
		var name = MagikInteropUtils.fromMagikString(oName);
		String contentType = _secretClient.getCertificateContentType(name);
		return MagikInteropUtils.toMagikString(contentType);
	}
}
