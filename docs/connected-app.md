# Configuring a Connected App for the JWT Bearer flow

This tool authenticates with Salesforce using the OAuth 2.0 **JWT Bearer** flow,
which is the recommended grant type for server-to-server integrations: there is
no interactive browser step, no client secret on disk, and no refresh-token
storage to worry about.

You will create one Connected App per org you want to talk to (typically two:
the source org and the target org).

## 1. Generate an RSA key pair

```bash
openssl genrsa -out server.key 2048
openssl req -new -x509 -key server.key -out server.crt -days 3650 \
    -subj "/CN=org-migrator"
```

Keep `server.key` private — it stays on the machine running the migrator.
You upload only `server.crt` to Salesforce.

## 2. Create the Connected App

1. **Setup → App Manager → New Connected App**
2. Name it (for example) `Org Migrator`.
3. Enable **OAuth Settings**.
4. Callback URL: anything valid (the JWT flow does not use it), e.g.
   `https://login.salesforce.com/`.
5. Scopes: at minimum
   - `Manage user data via APIs (api)`
   - `Perform requests at any time (refresh_token, offline_access)`
6. **Use digital signatures** → upload `server.crt`.
7. Save. Wait ~10 minutes for Salesforce to propagate the app.
8. Copy the **Consumer Key** — that is your `client-id`.

## 3. Pre-authorise the integration user

JWT Bearer requires that the user has *pre-approved* the Connected App:

1. **Setup → Manage Connected Apps → Org Migrator → Edit Policies**
2. **Permitted Users** → `Admin approved users are pre-authorized`.
3. Assign a **Profile** or **Permission Set** that includes the Connected App,
   then assign that profile/permission set to the integration user.

## 4. Configure the migrator

In `application.yml` (or environment variables), point each org at its key:

```yaml
migrator:
  orgs:
    - alias: source
      login-url: https://login.salesforce.com   # use https://test.salesforce.com for sandboxes
      client-id: ${SOURCE_CLIENT_ID}
      username: integration.user@example.com
      private-key-path: /secrets/source.key
    - alias: target
      login-url: https://login.salesforce.com
      client-id: ${TARGET_CLIENT_ID}
      username: integration.user@example.com
      private-key-path: /secrets/target.key
```

Then verify connectivity:

```bash
./mvnw -B -pl migrator-app -am spring-boot:run \
    -Dspring-boot.run.arguments="describe --org source"
```

A list of queryable SObjects means OAuth, JWT signing and the REST API call all
work end-to-end.

## Troubleshooting

| Error | Likely cause |
|---|---|
| `invalid_client_id` | Connected App not yet propagated, or wrong Consumer Key |
| `invalid_grant: user hasn't approved this consumer` | Step 3 missed: pre-authorise via profile or permission set |
| `invalid_grant: audience invalid` | Wrong `login-url` (sandbox vs production) |
| `invalid_app_access` | Connected App is restricted to specific IP ranges |

## Why JWT Bearer over Username-Password or Web Server flow

- **Username-Password**: deprecated by Salesforce; cannot run with MFA enforced.
- **Web Server**: needs a browser interaction, unsuitable for headless tools.
- **JWT Bearer**: works with MFA-enforced orgs, no secrets to rotate beyond the
  RSA key pair, and the access token is fetched fresh per session.
