package com.fvh.sw.azure.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.azure.security.keyvault.certificates.CertificateClient;
import com.azure.security.keyvault.certificates.CertificateClientBuilder;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * The CertificateClient class connects to a vault linked to the compute resource it is running on. 
 */
@MagikExemplar(@Name("az_certificate_client"))
public class AzureCertificateClient {
	private final CertificateClient _certClient;

	public AzureCertificateClient(CertificateClient certClient) {
		_certClient = certClient;
	}

	@ExemplarInstance
	public static AzureCertificateClient initialiseExemplar() {
		return new AzureCertificateClient(null);
	}

	// This method returns a new instance of the secret client on the vault named oVaultName
	@MagikMethod("new()")
	public static AzureCertificateClient _new(Object self, Object oAzureCredential, Object oVaultName) {
		var vaultName = MagikInteropUtils.fromMagikString(oVaultName);
		String keyVaultUri = "https://" + vaultName + ".vault.azure.net";
		var credentials = ((AzureCredential) oAzureCredential).getCredential();
		var certClient = new CertificateClientBuilder()
			.vaultUrl(keyVaultUri)
			.credential(credentials)
			.buildClient();
		return new AzureCertificateClient(certClient);
	}
	 
	// Download the public certificate (.cer) oName as a file oFilename
	// Fetch the public X.509 bytes and write them directly to disk
	@MagikMethod("download_certificate()")
	public final void downloadCertificate(Object oName, Object oFileName) throws IOException {
		var name = MagikInteropUtils.fromMagikString(oName);
		var fileName = MagikInteropUtils.fromMagikString(oFileName);
		byte[] publicBytes = _certClient.getCertificate(name).getCer();
		Files.write(Path.of(fileName), publicBytes);
    }

}
