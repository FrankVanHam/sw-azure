package com.fvh.sw.azure.engine;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.azure.core.credential.AccessToken;
import com.azure.core.credential.TokenCredential;
import com.azure.core.credential.TokenRequestContext;
import com.azure.core.credential.AccessToken;
import com.azure.identity.InteractiveBrowserCredential;
import com.azure.core.util.BinaryData;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.models.KeyVaultSecret;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.data.appconfiguration.ConfigurationClient;
import com.azure.data.appconfiguration.models.ConfigurationSetting;
import com.azure.data.appconfiguration.models.FeatureFlagConfigurationSetting;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.RedisCredentials;
import redis.clients.jedis.authentication.AuthXManager;
import redis.clients.jedis.params.SetParams;
import reactor.core.publisher.Mono;
import org.mockito.ArgumentCaptor;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AzureEngineTest {
	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void accessTokenRequestsDefaultScopeForApiResource() {
		TokenCredential credential = mock(TokenCredential.class);
		when(credential.getToken(any(TokenRequestContext.class)))
			.thenReturn(Mono.just(new AccessToken("access-token", OffsetDateTime.now())));
		AzureCredentialEngine engine = new AzureCredentialEngine(credential);

		assertEquals("access-token", engine.getAccessToken("api://calculator/.default"));

		ArgumentCaptor<TokenRequestContext> contextCaptor = ArgumentCaptor.forClass(TokenRequestContext.class);
		verify(credential).getToken(contextCaptor.capture());
		assertEquals(List.of("api://calculator/.default"), contextCaptor.getValue().getScopes());
	}

	@Test
	public void accessTokenRequestsNamedPermissionForApiResource() {
		TokenCredential credential = mock(TokenCredential.class);
		when(credential.getToken(any(TokenRequestContext.class)))
			.thenReturn(Mono.just(new AccessToken("access-token", OffsetDateTime.now())));
		AzureCredentialEngine engine = new AzureCredentialEngine(credential);

		assertEquals("access-token", engine.getAccessToken("api://calculator/Calculator.Access"));

		ArgumentCaptor<TokenRequestContext> contextCaptor = ArgumentCaptor.forClass(TokenRequestContext.class);
		verify(credential).getToken(contextCaptor.capture());
		assertEquals(List.of("api://calculator/Calculator.Access"), contextCaptor.getValue().getScopes());
	}

	@Test
	public void accessTokenFailsWhenCredentialReturnsNoToken() {
		TokenCredential credential = mock(TokenCredential.class);
		when(credential.getToken(any(TokenRequestContext.class))).thenReturn(Mono.empty());
		AzureCredentialEngine engine = new AzureCredentialEngine(credential);

		assertThrows(IllegalStateException.class, () -> engine.getAccessToken("api://calculator"));
	}

	@Test
	public void interactiveBrowserCredentialUsesInteractiveBrowserProvider() {
		AzureCredentialEngine engine = AzureCredentialEngine.interactiveBrowser(
			"client-id", "tenant-id", "http://localhost");

		assertTrue(engine.credential() instanceof InteractiveBrowserCredential);
	}

	@Test
	public void interactiveBrowserCredentialAcceptsNamedTokenCache() {
		AzureCredentialEngine engine = AzureCredentialEngine.interactiveBrowser(
			"client-id", "tenant-id", "http://localhost", "SmallworldDevTokenCache");

		assertTrue(engine.credential() instanceof InteractiveBrowserCredential);
	}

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

	@Test
	public void createDirectoryUploadsEmptyPlaceholder() {
		BlobContainerClient client = mock(BlobContainerClient.class);
		BlobClient placeholder = mock(BlobClient.class);
		when(client.getBlobClient("folder/sub-folder/.keep")).thenReturn(placeholder);
		AzureBlobContainerClientEngine engine = new AzureBlobContainerClientEngine(client);

		engine.createDirectory("folder/sub-folder");

		verify(client).getBlobClient("folder/sub-folder/.keep");
		ArgumentCaptor<BinaryData> dataCaptor = ArgumentCaptor.forClass(BinaryData.class);
		verify(placeholder).upload(dataCaptor.capture(), eq(true));
		assertEquals(0, dataCaptor.getValue().toBytes().length);
	}

	@Test
	public void blobClientOperationsDelegateToSdk() {
		BlobClient client = mock(BlobClient.class);
		when(client.exists()).thenReturn(true);
		when(client.getVersionId()).thenReturn("version-id");
		AzureBlobClientEngine engine = new AzureBlobClientEngine(client);

		assertTrue(engine.exists());
		assertEquals("version-id", engine.getVersionId());
		engine.delete();

		verify(client).delete();
	}

	@Test
	public void appConfigurationSettingDelegatesAndCachesResult() {
		ConfigurationClient client = mock(ConfigurationClient.class);
		FeatureFlagConfigurationSetting flag = new FeatureFlagConfigurationSetting("network-tools", true)
			.setLabel("production");
		when(client.getConfigurationSetting("network-tools", "production")).thenReturn(flag);
		AzureAppConfigurationClientEngine engine =
			new AzureAppConfigurationClientEngine(client, null);

		AzureAppConfigurationSetting result =
			engine.getSetting("network-tools", "production");

		assertTrue(result.isFeatureFlag());
		assertEquals("network-tools", result.getFeatureId());
		assertTrue(result.isFeatureEnabled());
		assertEquals("network-tools", engine.getCachedSetting(
			"network-tools", "production").getFeatureId());
	}

	@Test
	public void redisStringAndBinaryOperationsDelegateToJedis() {
		JedisPooled jedis = mock(JedisPooled.class);
		when(jedis.get("key")).thenReturn("value");
		when(jedis.exists("key")).thenReturn(true);
		when(jedis.incrBy("counter", 2)).thenReturn(5L);
		AzureRedisClientEngine engine = new AzureRedisClientEngine(jedis);

		engine.setString("key", "value");
		assertEquals("value", engine.getString("key"));
		assertTrue(engine.exists("key"));
		assertEquals(5L, engine.increment("counter", 2));
		engine.setBytes("bytes", new byte[] {1, 2, 3}, 30);

		verify(jedis).set("key", "value");
		verify(jedis).setex(org.mockito.ArgumentMatchers.eq("bytes".getBytes(StandardCharsets.UTF_8)),
			org.mockito.ArgumentMatchers.eq(30L),
			org.mockito.ArgumentMatchers.eq(new byte[] {1, 2, 3}));
	}

	@Test
	public void redisAuthXDerivesEntraUsernameFromAzureAccessToken() {
		String token = JWT.create()
			.withClaim("oid", "identity-object-id")
			.withExpiresAt(Date.from(OffsetDateTime.now().plusHours(1).toInstant()))
			.sign(Algorithm.HMAC256("test-secret"));
		TokenCredential tokenCredential = mock(TokenCredential.class);
		when(tokenCredential.getToken(any(TokenRequestContext.class)))
			.thenReturn(Mono.just(new AccessToken(
				token, OffsetDateTime.now().plusHours(1))));
		AzureCredentialEngine credential = new AzureCredentialEngine(tokenCredential);
		AuthXManager tokenManager = AzureRedisClientEngine.createAuthXManager(credential);

		try {
			tokenManager.start();
			RedisCredentials redisCredentials = tokenManager.get();

			assertEquals("identity-object-id", redisCredentials.getUser());
			assertEquals(token, new String(redisCredentials.getPassword()));
			ArgumentCaptor<TokenRequestContext> contextCaptor =
				ArgumentCaptor.forClass(TokenRequestContext.class);
			verify(tokenCredential).getToken(contextCaptor.capture());
			assertEquals(List.of("https://redis.azure.com/.default"),
				contextCaptor.getValue().getScopes());
		} finally {
			tokenManager.stop();
		}
	}
}
