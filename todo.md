Ranked usefulness for a Smallworld desktop application
Managed Identity and Microsoft Entra credential support

Best foundation for Azure VM-hosted applications.
Already implemented by azure_credential; avoid embedded passwords and service-principal secrets.
Add certificate-based and user-assigned managed identities if several identities are used.
Azure Key Vault

Retrieve database credentials, API subscriptions, certificates and external-service secrets.
Use managed identity for access instead of storing values in Smallworld configuration.
Already supported by azure_keyvault.
Azure Blob Storage

Store documents, exports, attachments, basemaps, rasters, large reports and software assets.
Valuable for user-specific or project-specific file collections.
Already supported by azure_blob_storage.
Azure App Configuration

Central feature flags and operational settings.
Replaces machine-specific configuration and enables immediate or managed configuration refresh.
More suitable for application configuration than Key Vault secrets.
Azure Service Bus

Integrate with asynchronous workflows such as work orders, network changes, notifications and data exchange.
Use sessions for ordered work and dead-letter queues for failed messages.
Already supported, including queues, topics, subscriptions and administration, in azure_servicebus.
Azure SQL, PostgreSQL or Cosmos DB

Azure SQL is particularly useful for structured operational data and geospatial database integration.
Cosmos DB is useful for flexible documents and high-scale APIs.
Prefer a controlled application API or backend service; do not expose database credentials directly to every desktop client.
Azure API Management and REST HTTP access

Securely expose application APIs rather than allowing the desktop client to call many services directly.
Add Entra app-role authorization, subscription keys and rate limiting centrally.
The repository already includes HTTP/APIM support through azure_apim.
Azure Monitor and Application Insights

Capture Smallworld desktop telemetry, exceptions, operation timings and Azure dependency failures.
Useful for production diagnostics across both desktop sessions and backend services.
Prefer OpenTelemetry-compatible telemetry for portable, structured logging.
Azure Cache for Redis

Cache frequently requested reference data, API results, geometry metadata or session data.
Most valuable behind an application service rather than accessed directly by every Smallworld session.
Azure Event Grid

Receive resource, workflow or domain events that should trigger application notifications or refreshes.
Useful for loosely coupled publication of events such as job completion or data publication.
Azure Event Hubs
High-volume telemetry, sensor feeds or change-event streaming.
More specialized than Service Bus; use it only when the application requires event-stream ingestion.
Azure Storage Queues
A lightweight alternative to Service Bus for simple background tasks.
Service Bus is generally preferable where ordering, sessions, duplicate detection or richer subscriptions are required.
Azure Files
Mount shared SMB file storage for legacy applications or shared office-style files.
Blob Storage is usually better for application-specific data and APIs.
Azure Maps
Geocoding, routing, location search and map tiles.
Useful for desktop navigation, address validation and field-planning workflows.
Access through an application backend or controlled API key in production.
Azure Functions
Invoke lightweight serverless operations for exports, transformations and scheduled work.
Use HTTP/APIM or Service Bus rather than embedding direct function-specific logic in the desktop client.
Azure Resource Graph and resource-management APIs
Discover Azure resources, tags, inventories and compliance information.
Useful for administration tools, but not for normal desktop application operations.
Azure Backup and Recovery Services
Protect application and VM state.
Better managed by infrastructure configuration than called directly from Smallworld code.
Recommended first three additions
For maximum value, add App Configuration, Application Insights, and a small backend API secured with managed identity, with Cosmos DB or Azure SQL behind it. The existing Key Vault, Blob Storage, Service Bus and APIM foundations already provide the major integration building blocks, as shown in engine/pom.xml.