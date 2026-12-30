# APIM
The module azure_apim does not contain magik code, it loads the core Smallworld HTTPS module.
Details of how to connect to you Azure API management system should be provided by your Azure admin.

Preparation:
* Create API management service
* create an Azure function (for example a caluclator API)
* Create an App registration for the calculation
* Add your user group and managed identities with the required approle
* add the function to the API as https://apim-sw-dev-gwc-01.azure-api.net/calculator/ and protect it with a policy requiring a certain approle
* add the function to the API as https://apim-sw-dev-gwc-01.azure-api.net/calculator-easy/ and protect it with a an subscription key and store it in the key vault


Examples:
## Access using app roles
Note that we require an interactive browser login to authorise as an Azure app.
Use the api resource id to request delegated acccess to the API.
The API resource must include the permission at the end: use `/.default` when
no named permission is known, or a named permission such as
`/Calculator.Access`. The permission is mandatory and is not appended
automatically.
```
_pragma(classify_level=restricted, topic={testing})
_method azure_smoke_test.run_apim_app_role_tests(p_cred)
	##
	_local api_resource << "api://83b35f89-26d3-4806-8958-206af45ce186/Calculator.Access"
	_local accessToken << p_cred.get_access_token(api_resource)
	_local hses << http.new("https://apim-sw-dev-gwc-01.azure-api.net/calculator/Calculate?a=1&b=1&operation=add")
	_local json_string << hses.get({"Authorization", "Bearer "+ accessToken})
	_local json << json_decoder.new().parse_string(json_string)
    write("1 + 1 = ", json[:result])
_endmethod
$
```

## Access using simple subscription token
```
_pragma(classify_level=restricted, topic={testing})
_method azure_smoke_test.run_apim_subscription_tests(secret_client)
	# retrieving a secret from Key Vault and using it to call the APIM endpoint
    # The secret was provided by your Azure admin
	_local subscription_id << secret_client.get_secret("subs-calculate")
	_local hses << http.new("https://apim-sw-dev-gwc-01.azure-api.net/calculator-easy/Calculate?a=1&b=1&operation=add")
	_local json_string << hses.get({"Ocp-Apim-Subscription-Key", subscription_id})
	_local json << json_decoder.new().parse_string(json_string)
	_write("1 + 1 = ", json[:result])
_endmethod
$
```

