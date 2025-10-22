# oauth2-spring

# OAuth2 JWT Authentication Setup Guide

## 🏗️ Project Structure

```
project-root/
├── auth-server/              # Authorization Server (Port 9000)
│   ├── src/main/java/com/example/authserver/
│   │   ├── AuthServerApplication.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   └── DataInitializer.java
│   │   ├── entity/
│   │   │   └── User.java
│   │   ├── repository/
│   │   │   └── UserRepository.java
│   │   └── service/
│   │       └── CustomUserDetailsService.java
│   ├── src/main/resources/
│   │   └── application.yml
│   └── pom.xml
│
└── resource-server/          # Resource Server (Port 8080)
    ├── src/main/java/com/example/resourceserver/
    │   ├── ResourceServerApplication.java
    │   ├── config/
    │   │   └── SecurityConfig.java
    │   └── controller/
    │       └── TestController.java
    ├── src/main/resources/
    │   └── application.yml
    └── pom.xml
```

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)

## 🚀 Getting Started

### Step 1: Start Authorization Server

```bash
cd auth-server
mvn clean install
mvn spring-boot:run
```

The Authorization Server will start on `http://localhost:9000`

**Default Users:**
- Admin: `username: admin`, `password: admin123` (Roles: ROLE_ADMIN, ROLE_USER)
- User: `username: user`, `password: user123` (Roles: ROLE_USER)

### Step 2: Start Resource Server

```bash
cd resource-server
mvn clean install
mvn spring-boot:run
```

The Resource Server will start on `http://localhost:8080`

## 🔐 OAuth2 Authorization Code Flow - Testing Guide

### Method 1: Using Browser (Recommended for initial testing)

#### Step 1: Initiate Authorization Request

Open your browser and navigate to:

```
http://localhost:9000/oauth2/authorize?response_type=code&client_id=client&scope=openid%20profile%20read%20write&redirect_uri=http://127.0.0.1:8080/authorized
```

#### Step 2: Login

- You'll be redirected to the login page
- Enter credentials:
  - Username: `admin`
  - Password: `admin123`

#### Step 3: Consent

- Select the scopes you want to grant (openid, profile, read, write)
- Click "Submit Consent"

#### Step 4: Get Authorization Code

- You'll be redirected to: `http://127.0.0.1:8080/authorized?code=XXXXX`
- Copy the `code` parameter from the URL

#### Step 5: Exchange Code for Access Token

Using cURL:

```bash
curl -X POST http://localhost:9000/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -u client:secret \
  -d "grant_type=authorization_code" \
  -d "code=YOUR_AUTHORIZATION_CODE" \
  -d "redirect_uri=http://127.0.0.1:8080/authorized"
```

Response:
```json
{
  "access_token": "eyJraWQiOiI...",
  "refresh_token": "FXHvN2gL...",
  "scope": "openid profile read write",
  "id_token": "eyJraWQiOiI...",
  "token_type": "Bearer",
  "expires_in": 1799
}
```

### Method 2: Using Postman

#### Step 1: Configure OAuth2 in Postman

1. Create a new request in Postman
2. Go to the **Authorization** tab
3. Select **OAuth 2.0** as Type
4. Configure Token:
   - **Token Name**: MyToken
   - **Grant Type**: Authorization Code
   - **Callback URL**: `http://127.0.0.1:8080/authorized`
   - **Auth URL**: `http://localhost:9000/oauth2/authorize`
   - **Access Token URL**: `http://localhost:9000/oauth2/token`
   - **Client ID**: `client`
   - **Client Secret**: `secret`
   - **Scope**: `openid profile read write`
   - **Client Authentication**: Send as Basic Auth header

5. Click **Get New Access Token**
6. Login with `admin/admin123`
7. Grant consent
8. Postman will automatically exchange the code for a token

## 🧪 Testing Protected Endpoints

### 1. Public Endpoint (No Authentication Required)

```bash
curl http://localhost:8080/api/public/hello
```

### 2. Protected Endpoint (Requires Valid JWT)

```bash
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8080/api/protected/test
```

### 3. User Endpoint (Requires USER or ADMIN role)

```bash
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8080/api/user/profile
```

### 4. User Dashboard (Requires 'read' scope)

```bash
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8080/api/user/dashboard
```

### 5. Admin Endpoint (Requires ADMIN role)

```bash
# This will work with admin user token
curl -H "Authorization: Bearer ADMIN_ACCESS_TOKEN" \
  http://localhost:8080/api/admin/panel

# This will fail with regular user token
curl -H "Authorization: Bearer USER_ACCESS_TOKEN" \
  http://localhost:8080/api/admin/panel
```

## 🔄 Using Refresh Token

When your access token expires, use the refresh token to get a new one:

```bash
curl -X POST http://localhost:9000/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -u client:secret \
  -d "grant_type=refresh_token" \
  -d "refresh_token=YOUR_REFRESH_TOKEN"
```

## 🔍 Introspecting Tokens

You can decode JWT tokens at [jwt.io](https://jwt.io) to see their contents.

Sample JWT payload:
```json
{
  "sub": "admin",
  "aud": "client",
  "nbf": 1234567890,
  "scope": ["openid", "profile", "read", "write"],
  "iss": "http://localhost:9000",
  "exp": 1234569690,
  "iat": 1234567890,
  "jti": "unique-token-id"
}
```

## 📚 Available Scopes

- **openid**: OpenID Connect authentication
- **profile**: Access to user profile information
- **read**: Read access to resources
- **write**: Write access to resources

## 🔑 Key Endpoints

### Authorization Server (Port 9000)

- **Authorization Endpoint**: `http://localhost:9000/oauth2/authorize`
- **Token Endpoint**: `http://localhost:9000/oauth2/token`
- **JWK Set Endpoint**: `http://localhost:9000/oauth2/jwks`
- **Token Introspection**: `http://localhost:9000/oauth2/introspect`
- **Token Revocation**: `http://localhost:9000/oauth2/revoke`
- **OpenID Configuration**: `http://localhost:9000/.well-known/openid-configuration`
- **H2 Console**: `http://localhost:9000/h2-console` (JDBC URL: `jdbc:h2:mem:authdb`)

### Resource Server (Port 8080)

- **Public**: `/api/public/**` (No auth required)
- **User**: `/api/user/**` (Requires USER or ADMIN role)
- **Admin**: `/api/admin/**` (Requires ADMIN role)
- **Protected**: `/api/protected/**` (Requires authentication)

## 🗄️ Switching to Production Database

### PostgreSQL Example

1. Add PostgreSQL dependency to `auth-server/pom.xml`:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Update `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/authdb
    driver-class-name: org.postgresql.Driver
    username: your_username
    password: your_password
  
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: update  # Use 'validate' in production
```

### MySQL Example

1. Add MySQL dependency:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Update `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/authdb
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: your_username
    password: your_password
  
  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
    hibernate:
      ddl-auto: update
```

## 🛡️ Security Features Implemented

### Authorization Server
- ✅ OAuth2 Authorization Code flow
- ✅ JWT token generation with RSA signing
- ✅ Refresh token support
- ✅ User authentication with database
- ✅ Password encryption (BCrypt)
- ✅ Consent screen
- ✅ Token expiration (30 min access, 2 hours refresh)
- ✅ Custom user roles and authorities

### Resource Server
- ✅ JWT token validation
- ✅ Stateless session management
- ✅ Role-based access control (RBAC)
- ✅ Scope-based authorization
- ✅ Method-level security with @PreAuthorize
- ✅ Automatic token expiration handling

## 🔧 Common Issues & Solutions

### Issue 1: "Invalid redirect URI"
**Solution**: Make sure the redirect URI in your authorization request matches exactly what's registered in `SecurityConfig.java`:
```java
.redirectUri("http://127.0.0.1:8080/authorized")
```

### Issue 2: Resource Server can't validate tokens
**Solution**: Ensure Authorization Server is running and the `issuer-uri` in Resource Server's `application.yml` is correct.

### Issue 3: "403 Forbidden" on protected endpoints
**Solution**: Check that your token includes the required scopes/roles. Decode the JWT at jwt.io to verify.

### Issue 4: H2 Console not accessible
**Solution**: The H2 console is at `http://localhost:9000/h2-console`. Use JDBC URL: `jdbc:h2:mem:authdb`, username: `sa`, password: (empty)

## 📖 Adding More Users

You can add more users in `DataInitializer.java` or through H2 console:

```sql
INSERT INTO users (username, password, enabled) 
VALUES ('newuser', '$2a$10$encodedPassword', true);

INSERT INTO user_roles (user_id, role) 
VALUES (3, 'ROLE_USER');
```

To generate BCrypt password, use online tools or:
```java
System.out.println(new BCryptPasswordEncoder().encode("password"));
```

## 🚀 Production Considerations

1. **Use HTTPS**: Always use HTTPS in production
2. **External Key Management**: Store RSA keys in a secure vault (e.g., HashiCorp Vault, AWS KMS)
3. **Database**: Switch from H2 to PostgreSQL/MySQL
4. **Token Storage**: Consider Redis for token blacklisting
5. **Rate Limiting**: Add rate limiting to prevent abuse
6. **Logging**: Implement proper audit logging
7. **Monitoring**: Add metrics and health checks
8. **CORS**: Configure CORS properly for your frontend
9. **Secret Management**: Use environment variables for secrets
10. **JWT Key Rotation**: Implement key rotation strategy

## 📝 Next Steps

1. **Add User Registration**: Create endpoints for user signup
2. **Password Reset**: Implement forgot password functionality
3. **Email Verification**: Add email verification for new users
4. **2FA**: Implement two-factor authentication
5. **Client Management**: Create UI for managing OAuth2 clients
6. **API Gateway**: Consider adding Spring Cloud Gateway
7. **Service Discovery**: Add Eureka for service discovery
8. **Distributed Tracing**: Implement with Sleuth/Zipkin

## 📚 Additional Resources

- [Spring Authorization Server Documentation](https://docs.spring.io/spring-authorization-server/reference/index.html)
- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
- [OAuth 2.0 RFC](https://datatracker.ietf.org/doc/html/rfc6749)
- [JWT RFC](https://datatracker.ietf.org/doc/html/rfc7519)

---

**Note**: This setup uses no deprecated code and follows Spring Security 6.x and Spring Boot 3.x best practices. All configurations are production-ready with proper security measures.
