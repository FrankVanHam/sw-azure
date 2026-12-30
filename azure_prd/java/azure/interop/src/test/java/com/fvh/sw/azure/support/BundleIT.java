package com.fvh.sw.azure.support;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import org.junit.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.Constants;
import org.osgi.framework.launch.Framework;
import org.osgi.framework.launch.FrameworkFactory;
import org.osgi.framework.wiring.BundleWiring;
import org.osgi.framework.wiring.FrameworkWiring;

public class BundleIT {
	@Test
	public void interopScanAndEngineDelegation() throws Exception {
		Path interopJar = Path.of(System.getProperty("interop.bundle")).toAbsolutePath();
		Path engineJar = Path.of(System.getProperty("engine.bundle")).toAbsolutePath();
		try (JarFile jar = new JarFile(interopJar.toFile())) {
			assertFalse(jar.stream().anyMatch(entry -> entry.getName().endsWith(".jar")
				|| entry.getName().endsWith("module-info.class")));
		}

		Map<String, String> config = new HashMap<>();
		config.put(Constants.FRAMEWORK_STORAGE, Path.of("target", "osgi-test-cache").toAbsolutePath().toString());
		config.put(Constants.FRAMEWORK_STORAGE_CLEAN, Constants.FRAMEWORK_STORAGE_CLEAN_ONFIRSTINIT);
		config.put(Constants.FRAMEWORK_SYSTEMPACKAGES_EXTRA,
			"com.gesmallworld.magik.interop;version=1.0.0,"
			+ "com.gesmallworld.magik.commons.interop.annotations;version=1.0.0");
		Framework framework = ServiceLoader.load(FrameworkFactory.class).findFirst().orElseThrow().newFramework(config);
		framework.start();
		try {
			Bundle engine = framework.getBundleContext().installBundle(engineJar.toUri().toString());
			Bundle interop = framework.getBundleContext().installBundle(interopJar.toUri().toString());
			assertTrue(framework.adapt(FrameworkWiring.class).resolveBundles(List.of(engine, interop)));
			BundleWiring wiring = interop.adapt(BundleWiring.class);
			Set<String> classes = wiring.listResources("/", "*.class",
				BundleWiring.LISTRESOURCES_LOCAL | BundleWiring.LISTRESOURCES_RECURSE).stream()
				.collect(Collectors.toSet());
			assertEquals(Set.of(
				"com/fvh/sw/azure/support/AzureBlobClient.class",
				"com/fvh/sw/azure/support/AzureBlobContainerClient.class",
				"com/fvh/sw/azure/support/AzureBlobItem.class",
				"com/fvh/sw/azure/support/AzureBlobServiceClient.class",
				"com/fvh/sw/azure/support/AzureCertificateClient.class",
				"com/fvh/sw/azure/support/AzureCredential.class",
				"com/fvh/sw/azure/support/AzureAppConfigurationClient.class",
				"com/fvh/sw/azure/support/AzureAppConfigurationSetting.class",
				"com/fvh/sw/azure/support/AzureRedisClient.class",
				"com/fvh/sw/azure/support/AzureRedisSubscription.class",
				"com/fvh/sw/azure/support/AzureSecretClient.class",
				"com/fvh/sw/azure/support/AzureServiceBusAdministrationClient.class",
				"com/fvh/sw/azure/support/AzureServiceBusClient.class",
				"com/fvh/sw/azure/support/AzureServiceBusMessage.class",
				"com/fvh/sw/azure/support/AzureServiceBusReceivedMessage.class",
				"com/fvh/sw/azure/support/AzureServiceBusReceiverClient.class",
				"com/fvh/sw/azure/support/AzureServiceBusSenderClient.class",
				"com/fvh/sw/azure/support/AzureServiceBusSessionReceiverClient.class"), classes);
			for (String path : classes) {
				Class.forName(path.substring(0, path.length() - 6).replace('/', '.'), false, wiring.getClassLoader());
			}
			Class<?> credential = interop.loadClass("com.fvh.sw.azure.support.AzureCredential");
			assertNotNull(credential.getMethod("_newWithManagedIdentity", Object.class).invoke(null, new Object()));
			var interactiveBrowser = credential.getMethod("_newForInteractiveBrowser",
				Object.class, Object.class, Object.class, Object.class, Object.class);
			assertEquals("new_for_interactive_browser()",
				interactiveBrowser.getAnnotation(MagikMethod.class).value());
			assertTrue(interactiveBrowser.getParameters()[4].isAnnotationPresent(Optional.class));
			Class<?> serviceBusAdministration =
				interop.loadClass("com.fvh.sw.azure.support.AzureServiceBusAdministrationClient");
			assertEquals("queue_exists?()", serviceBusAdministration
				.getMethod("queueExists", Object.class)
				.getAnnotation(MagikMethod.class).value());
			assertEquals("topic_exists?()", serviceBusAdministration
				.getMethod("topicExists", Object.class)
				.getAnnotation(MagikMethod.class).value());
			assertEquals("subscription_exists?()", serviceBusAdministration
				.getMethod("subscriptionExists", Object.class, Object.class)
				.getAnnotation(MagikMethod.class).value());
			Class<?> redisClient = interop.loadClass("com.fvh.sw.azure.support.AzureRedisClient");
			assertEquals("exists?()", redisClient.getMethod("exists", Object.class)
				.getAnnotation(MagikMethod.class).value());
			assertEquals("acquire_lock?()", redisClient.getMethod("acquireLock", Object.class, Object.class)
				.getAnnotation(MagikMethod.class).value());
			assertEquals("renew_lock?()", redisClient.getMethod("renewLock", Object.class, Object.class)
				.getAnnotation(MagikMethod.class).value());
			assertEquals("release_lock?()", redisClient.getMethod("releaseLock", Object.class)
				.getAnnotation(MagikMethod.class).value());
			Class<?> redisSubscription = interop.loadClass("com.fvh.sw.azure.support.AzureRedisSubscription");
			assertEquals("is_stopped?()", redisSubscription.getMethod("isStopped")
				.getAnnotation(MagikMethod.class).value());
			Class<?> credentialEngine = engine.loadClass("com.fvh.sw.azure.engine.AzureCredentialEngine");
			Object engineCredential = credentialEngine.getMethod("managedIdentity").invoke(null);
			for (String name : List.of("AzureSecretClientEngine", "AzureCertificateClientEngine",
					"AzureBlobServiceClientEngine")) {
				Class<?> clientEngine = engine.loadClass("com.fvh.sw.azure.engine." + name);
				assertNotNull(clientEngine.getMethod("create", credentialEngine, String.class)
					.invoke(null, engineCredential, "example"));
			}
		} finally {
			framework.stop();
			framework.waitForStop(10000);
		}
	}
}
