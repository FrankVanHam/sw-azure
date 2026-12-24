package com.fvh.sw.azure.engine;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.models.KeyVaultSecret;
import com.azure.storage.blob.BlobContainerClient;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AzureEngineTest {
	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void secretOperationsKeepValuesAndCertificateFiles() throws Exception {
		SecretClient client = mock(SecretClient.class);
		KeyVaultSecret secret = new KeyVaultSecret("name", "certificate");
		secret.getProperties().setContentType("application/x-pem-file");
		when(client.getSecret("name")).thenReturn(secret);
		when(client.getSecret("name", "version")).thenReturn(secret);
		AzureSecretClientEngine engine = new AzureSecretClientEngine(client);

		assertEquals("certificate", engine.getSecret("name"));
		assertEquals("certificate", engine.getSecret("name", "version"));
		assertEquals("application/x-pem-file", engine.getCertificateContentType("name"));
		var path = engine.downloadCertificate("name", temporaryFolder.getRoot().toString(), "cert");
		assertArrayEquals("certificate".getBytes(StandardCharsets.UTF_8), Files.readAllBytes(java.nio.file.Path.of(path)));
		assertThrows(IllegalArgumentException.class,
			() -> engine.downloadCertificate("name", temporaryFolder.getRoot().toString(), "../cert"));
	}

	@Test
	public void blobHierarchyNormalizesDirectoryBeforeCallingSdk() {
		BlobContainerClient client = mock(BlobContainerClient.class);
		when(client.listBlobsByHierarchy("folder/")).thenReturn(new com.azure.core.http.rest.PagedIterable<>(
			() -> new com.azure.core.http.rest.PagedResponseBase<>(
				null, 200, null, java.util.Collections.emptyList(), null, null)));
		AzureBlobContainerClientEngine engine = new AzureBlobContainerClientEngine(client);
		assertEquals(0, engine.listBlobsByHierarchy("folder").size());
		verify(client).listBlobsByHierarchy("folder/");
	}
}
