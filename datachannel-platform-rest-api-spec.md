# DataChannel Platform
# REST API Specification

**Document Version:** 1.0  
**Status:** Initial API Contract  
**Backend:** Java / Spring Boot  
**API Style:** REST  
**Data Format:** JSON  
**Authentication:** JWT Bearer Token  
**Base URL:** `/api/v1`

---

# 1. API Overview

## 1.1 Purpose

This document defines the REST API contract for the DataChannel Platform.

The APIs enable administrators, publishers and subscribers to:

- Manage users and roles.
- Create and manage DataChannels.
- Assign channel permissions.
- Publish data and metadata.
- Subscribe to DataChannels.
- Receive publishing notifications.
- Retrieve metadata.
- Download published data.
- Track publishing and processing status.

## 1.2 API Base URL

Local development:

`http://localhost:8080/api/v1`

Azure deployment:

`https://<datachannel-api-domain>/api/v1`

## 1.3 Common HTTP Headers

| Header | Required | Description |
|---|---|---|
| Content-Type | Yes for JSON requests | application/json |
| Accept | Recommended | application/json |
| Authorization | Yes for protected APIs | Bearer JWT token |
| X-Correlation-ID | Optional | Request correlation identifier |

Example:

```http
Content-Type: application/json
Authorization: Bearer <JWT_TOKEN>
X-Correlation-ID: 7d8c1a2b-1234-4567-8901-123456789abc
```

## 1.4 User Roles

| Role | Permissions |
|---|---|
| ADMIN | Manage users, channels and channel permissions |
| PUBLISHER | Publish data to authorized channels |
| SUBSCRIBER | Subscribe, retrieve metadata and download authorized data |

A user may have more than one role if explicitly configured.

---

# 2. Common API Response Structure

## 2.1 Successful Response

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-14T10:30:00Z",
  "correlationId": "7d8c1a2b-1234-4567-8901-123456789abc"
}
```

## 2.2 Error Response

```json
{
  "success": false,
  "message": "Validation failed",
  "errorCode": "VALIDATION_ERROR",
  "details": [
    {
      "field": "channelName",
      "message": "Channel name is required"
    }
  ],
  "timestamp": "2026-12-14T10:30:00Z",
  "correlationId": "7d8c1a2b-1234-4567-8901-123456789abc"
}
```

## 2.3 HTTP Status Codes

| HTTP Status | Description |
|---|---|
| 200 | OK |
| 201 | Created |
| 202 | Accepted for asynchronous processing |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Resource Not Found |
| 409 | Conflict |
| 413 | Payload Too Large |
| 415 | Unsupported Media Type |
| 422 | Business Rule Validation Failed |
| 429 | Too Many Requests |
| 500 | Internal Server Error |
| 503 | Service Unavailable |

---

# 3. Authentication APIs

## API-AUTH-001: User Login

**Purpose:** Authenticate a user and generate a JWT access token.

| Attribute | Value |
|---|---|
| Method | POST |
| Endpoint | `/auth/login` |
| Authentication | Not Required |
| Content-Type | application/json |

### Request Payload

```json
{
  "username": "publisher1",
  "password": "Password@123"
}
```

### Response – 200 OK

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": "USR-1001",
    "username": "publisher1",
    "displayName": "Publisher One",
    "roles": [
      "PUBLISHER"
    ],
    "accessToken": "<JWT_ACCESS_TOKEN>",
    "tokenType": "Bearer",
    "expiresIn": 3600
  }
}
```

### Error Responses

- 401 – Invalid username or password.
- 403 – User account is inactive.

---

## API-AUTH-002: Get Current User

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/auth/me` |
| Authentication | Required |

### Response – 200 OK

```json
{
  "success": true,
  "data": {
    "userId": "USR-1001",
    "username": "publisher1",
    "displayName": "Publisher One",
    "email": "publisher@example.com",
    "roles": [
      "PUBLISHER"
    ],
    "status": "ACTIVE"
  }
}
```

---

# 4. User Management APIs

All user management APIs require ADMIN authorization.

## API-USER-001: Create User

| Attribute | Value |
|---|---|
| Method | POST |
| Endpoint | `/users` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "username": "publisher2",
  "displayName": "Publisher Two",
  "email": "publisher2@example.com",
  "password": "Password@123",
  "roles": [
    "PUBLISHER"
  ]
}
```

### Response – 201 Created

```json
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "userId": "USR-1002",
    "username": "publisher2",
    "displayName": "Publisher Two",
    "email": "publisher2@example.com",
    "roles": [
      "PUBLISHER"
    ],
    "status": "ACTIVE",
    "createdAt": "2026-12-14T10:30:00Z"
  }
}
```

## API-USER-002: Get All Users

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/users?page=0&size=20&sort=createdAt,desc` |
| Authorization | ADMIN |

### Response – 200 OK

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "userId": "USR-1001",
        "username": "publisher1",
        "displayName": "Publisher One",
        "roles": ["PUBLISHER"],
        "status": "ACTIVE"
      },
      {
        "userId": "USR-1002",
        "username": "publisher2",
        "displayName": "Publisher Two",
        "roles": ["PUBLISHER"],
        "status": "ACTIVE"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 2,
    "totalPages": 1
  }
}
```

## API-USER-003: Get User By ID

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/users/{userId}` |
| Authorization | ADMIN |

### Example

`GET /users/USR-1001`

### Response

```json
{
  "success": true,
  "data": {
    "userId": "USR-1001",
    "username": "publisher1",
    "displayName": "Publisher One",
    "email": "publisher@example.com",
    "roles": ["PUBLISHER"],
    "status": "ACTIVE"
  }
}
```

## API-USER-004: Update User

| Attribute | Value |
|---|---|
| Method | PUT |
| Endpoint | `/users/{userId}` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "displayName": "Updated Publisher",
  "email": "updated@example.com",
  "roles": [
    "PUBLISHER",
    "SUBSCRIBER"
  ],
  "status": "ACTIVE"
}
```

### Response

```json
{
  "success": true,
  "message": "User updated successfully",
  "data": {
    "userId": "USR-1001",
    "displayName": "Updated Publisher",
    "roles": [
      "PUBLISHER",
      "SUBSCRIBER"
    ],
    "status": "ACTIVE"
  }
}
```

## API-USER-005: Deactivate User

| Attribute | Value |
|---|---|
| Method | PATCH |
| Endpoint | `/users/{userId}/status` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "status": "INACTIVE"
}
```

### Response

```json
{
  "success": true,
  "message": "User deactivated successfully"
}
```

---

# 5. DataChannel Management APIs

## API-CHANNEL-001: Create DataChannel

**Purpose:** Allow administrators to create a new DataChannel.

| Attribute | Value |
|---|---|
| Method | POST |
| Endpoint | `/channels` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "channelName": "Engineering",
  "description": "Engineering data exchange channel",
  "dataFormat": "JSON",
  "maxFileSizeMB": 100,
  "metadataSchema": {
    "projectId": "string",
    "documentType": "string",
    "version": "string"
  }
}
```

### Response – 201 Created

```json
{
  "success": true,
  "message": "DataChannel created successfully",
  "data": {
    "channelId": "CH-1001",
    "channelName": "Engineering",
    "description": "Engineering data exchange channel",
    "dataFormat": "JSON",
    "status": "ACTIVE",
    "createdBy": "USR-1000",
    "createdAt": "2026-12-14T10:30:00Z"
  }
}
```

## API-CHANNEL-002: Get All DataChannels

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/channels?page=0&size=20` |
| Authorization | ADMIN: All channels; other users: authorized channels |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "channelId": "CH-1001",
        "channelName": "Engineering",
        "description": "Engineering data exchange channel",
        "status": "ACTIVE"
      },
      {
        "channelId": "CH-1002",
        "channelName": "ProjectDocuments",
        "description": "Project document exchange",
        "status": "ACTIVE"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 2,
    "totalPages": 1
  }
}
```

## API-CHANNEL-003: Get DataChannel Details

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/channels/{channelId}` |
| Authorization | ADMIN or authorized channel user |

### Response

```json
{
  "success": true,
  "data": {
    "channelId": "CH-1001",
    "channelName": "Engineering",
    "description": "Engineering data exchange channel",
    "dataFormat": "JSON",
    "status": "ACTIVE",
    "createdBy": "USR-1000",
    "createdAt": "2026-12-14T10:30:00Z"
  }
}
```

## API-CHANNEL-004: Update DataChannel

| Attribute | Value |
|---|---|
| Method | PUT |
| Endpoint | `/channels/{channelId}` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "channelName": "EngineeringData",
  "description": "Updated engineering data channel",
  "dataFormat": "JSON",
  "maxFileSizeMB": 200
}
```

### Response

```json
{
  "success": true,
  "message": "DataChannel updated successfully",
  "data": {
    "channelId": "CH-1001",
    "channelName": "EngineeringData",
    "status": "ACTIVE"
  }
}
```

## API-CHANNEL-005: Deactivate DataChannel

| Attribute | Value |
|---|---|
| Method | PATCH |
| Endpoint | `/channels/{channelId}/status` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "status": "INACTIVE"
}
```

### Response

```json
{
  "success": true,
  "message": "DataChannel deactivated successfully"
}
```

---

# 6. Channel Permission Management APIs

## API-PERM-001: Assign Channel Permissions

**Purpose:** Allow administrators to grant users publishing or subscription permissions.

| Attribute | Value |
|---|---|
| Method | POST |
| Endpoint | `/channels/{channelId}/permissions` |
| Authorization | ADMIN |

### Request Payload

```json
{
  "userId": "USR-1001",
  "permissions": [
    "PUBLISH",
    "SUBSCRIBE",
    "READ_METADATA",
    "DOWNLOAD_DATA"
  ]
}
```

### Response – 201 Created

```json
{
  "success": true,
  "message": "Channel permissions assigned successfully",
  "data": {
    "channelId": "CH-1001",
    "userId": "USR-1001",
    "permissions": [
      "PUBLISH",
      "SUBSCRIBE",
      "READ_METADATA",
      "DOWNLOAD_DATA"
    ]
  }
}
```

## API-PERM-002: Get Channel Permissions

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/channels/{channelId}/permissions` |
| Authorization | ADMIN |

### Response

```json
{
  "success": true,
  "data": [
    {
      "userId": "USR-1001",
      "username": "publisher1",
      "permissions": [
        "PUBLISH",
        "READ_METADATA"
      ]
    },
    {
      "userId": "USR-1002",
      "username": "subscriber1",
      "permissions": [
        "SUBSCRIBE",
        "READ_METADATA",
        "DOWNLOAD_DATA"
      ]
    }
  ]
}
```

## API-PERM-003: Remove Channel Permissions

| Attribute | Value |
|---|---|
| Method | DELETE |
| Endpoint | `/channels/{channelId}/permissions/{userId}` |
| Authorization | ADMIN |

### Response

HTTP `204 No Content`.

---

# 7. Data Publishing APIs

## 7.1 Publishing Workflow

The publishing workflow will support two stages:

1. Create a publishing request and receive an acknowledgement ID.
2. Upload the actual data using the acknowledgement ID.

This separates publishing metadata from the actual data transfer.

## API-PUB-001: Create Publishing Request

| Attribute | Value |
|---|---|
| Method | POST |
| Endpoint | `/channels/{channelId}/publish` |
| Authorization | PUBLISHER with channel permission |

### Request Payload

```json
{
  "fileName": "equipment-data.json",
  "contentType": "application/json",
  "fileSize": 2048,
  "metadata": {
    "projectId": "PROJECT-001",
    "documentType": "EQUIPMENT",
    "version": "1.0",
    "description": "Equipment information"
  }
}
```

### Response – 202 Accepted

```json
{
  "success": true,
  "message": "Publishing request accepted",
  "data": {
    "acknowledgementId": "ACK-100001",
    "channelId": "CH-1001",
    "fileName": "equipment-data.json",
    "status": "CREATED",
    "uploadUrl": "/api/v1/publish/ACK-100001/content",
    "createdAt": "2026-12-14T10:30:00Z"
  }
}
```

The acknowledgement ID uniquely identifies the publishing request.

## API-PUB-002: Upload Published Data

| Attribute | Value |
|---|---|
| Method | PUT |
| Endpoint | `/publish/{acknowledgementId}/content` |
| Authorization | Original publisher or authorized service |
| Content-Type | application/octet-stream |

### Request

Binary file content in the HTTP request body.

Example:

```http
PUT /api/v1/publish/ACK-100001/content

Content-Type: application/octet-stream
Authorization: Bearer <JWT_TOKEN>
```

### Response – 202 Accepted

```json
{
  "success": true,
  "message": "File uploaded successfully",
  "data": {
    "acknowledgementId": "ACK-100001",
    "status": "UPLOADED",
    "fileName": "equipment-data.json",
    "uploadedAt": "2026-12-14T10:35:00Z"
  }
}
```

## API-PUB-003: Get Publishing Status

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/publish/{acknowledgementId}/status` |
| Authorization | Original publisher or authorized administrator |

### Response

```json
{
  "success": true,
  "data": {
    "acknowledgementId": "ACK-100001",
    "channelId": "CH-1001",
    "fileName": "equipment-data.json",
    "status": "COMPLETED",
    "createdAt": "2026-12-14T10:30:00Z",
    "uploadedAt": "2026-12-14T10:35:00Z",
    "processedAt": "2026-12-14T10:36:00Z",
    "errorMessage": null
  }
}
```

### Publishing Status Values

| Status | Description |
|---|---|
| CREATED | Publishing request created |
| UPLOADED | File successfully uploaded |
| PROCESSING | Platform is processing the file |
| COMPLETED | Publishing successfully completed |
| FAILED | Publishing or processing failed |

## API-PUB-004: Get Publishing History

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/channels/{channelId}/publishings?page=0&size=20` |
| Authorization | Authorized publisher or administrator |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "acknowledgementId": "ACK-100001",
        "fileName": "equipment-data.json",
        "status": "COMPLETED",
        "publishedBy": "USR-1001",
        "createdAt": "2026-12-14T10:30:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

---

# 8. Subscription Management APIs

## API-SUB-001: Subscribe to DataChannel

| Attribute | Value |
|---|---|
| Method | POST |
| Endpoint | `/channels/{channelId}/subscriptions` |
| Authorization | SUBSCRIBER with channel permission |

### Request Payload

```json
{
  "notificationPreference": "EVENT"
}
```

### Response – 201 Created

```json
{
  "success": true,
  "message": "Subscribed successfully",
  "data": {
    "subscriptionId": "SUB-100001",
    "channelId": "CH-1001",
    "userId": "USR-1002",
    "status": "ACTIVE",
    "notificationPreference": "EVENT",
    "subscribedAt": "2026-12-14T10:40:00Z"
  }
}
```

## API-SUB-002: Unsubscribe from DataChannel

| Attribute | Value |
|---|---|
| Method | DELETE |
| Endpoint | `/channels/{channelId}/subscriptions/me` |
| Authorization | SUBSCRIBER |

### Response

HTTP `204 No Content`.

## API-SUB-003: Get My Subscriptions

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/subscriptions/me?page=0&size=20` |
| Authorization | SUBSCRIBER |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "subscriptionId": "SUB-100001",
        "channelId": "CH-1001",
        "channelName": "Engineering",
        "status": "ACTIVE",
        "subscribedAt": "2026-12-14T10:40:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

---

# 9. Metadata Retrieval APIs

## API-META-001: Get Channel Metadata

**Purpose:** Retrieve published metadata without downloading the actual data files.

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/channels/{channelId}/metadata?page=0&size=20` |
| Authorization | READ_METADATA permission |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "metadataId": "META-100001",
        "acknowledgementId": "ACK-100001",
        "channelId": "CH-1001",
        "fileName": "equipment-data.json",
        "contentType": "application/json",
        "fileSize": 2048,
        "metadata": {
          "projectId": "PROJECT-001",
          "documentType": "EQUIPMENT",
          "version": "1.0"
        },
        "publishedAt": "2026-12-14T10:36:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

## API-META-002: Get Metadata by ID

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/metadata/{metadataId}` |
| Authorization | READ_METADATA permission |

### Response

```json
{
  "success": true,
  "data": {
    "metadataId": "META-100001",
    "acknowledgementId": "ACK-100001",
    "channelId": "CH-1001",
    "fileName": "equipment-data.json",
    "metadata": {
      "projectId": "PROJECT-001",
      "documentType": "EQUIPMENT",
      "version": "1.0"
    },
    "publishedAt": "2026-12-14T10:36:00Z"
  }
}
```

---

# 10. Data Download APIs

## API-DATA-001: Download Published Data

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/data/{acknowledgementId}/download` |
| Authorization | DOWNLOAD_DATA permission |
| Response Content-Type | Original file content type |

### Example Request

```http
GET /api/v1/data/ACK-100001/download
Authorization: Bearer <JWT_TOKEN>
```

### Response – 200 OK

The response body contains the original binary file.

Example for a JSON file:

```json
{
  "equipmentId": "EQ-1001",
  "equipmentName": "Pump-001",
  "projectId": "PROJECT-001"
}
```

For downloads, the API should return the original file as binary content and use appropriate HTTP headers:

```http
Content-Type: application/json
Content-Disposition: attachment; filename="equipment-data.json"
```

For large files, the API may support streaming or time-limited download URLs.

---

# 11. Notification APIs

Notifications are primarily delivered asynchronously through Kafka and a subscriber-facing notification mechanism.

## API-NOTIFY-001: Get My Notifications

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/notifications/me?page=0&size=20` |
| Authorization | Authenticated user |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "notificationId": "NOT-100001",
        "eventType": "DATA_PUBLISHED",
        "channelId": "CH-1001",
        "channelName": "Engineering",
        "acknowledgementId": "ACK-100001",
        "metadataId": "META-100001",
        "message": "New data is available",
        "createdAt": "2026-12-14T10:36:00Z",
        "read": false
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

## API-NOTIFY-002: Mark Notification as Read

| Attribute | Value |
|---|---|
| Method | PATCH |
| Endpoint | `/notifications/{notificationId}/read` |
| Authorization | Notification owner |

### Response

```json
{
  "success": true,
  "message": "Notification marked as read"
}
```

---

# 12. Event Contract – Kafka

Kafka is used for asynchronous communication between publishing, subscription and notification services.

## 12.1 Data Published Event

**Topic:** `datachannel.data.published`

### Event Payload

```json
{
  "eventId": "EVT-100001",
  "eventType": "DATA_PUBLISHED",
  "eventVersion": "1.0",
  "timestamp": "2026-12-14T10:36:00Z",
  "correlationId": "CORR-100001",
  "payload": {
    "acknowledgementId": "ACK-100001",
    "channelId": "CH-1001",
    "metadataId": "META-100001",
    "fileName": "equipment-data.json",
    "publishedBy": "USR-1001",
    "status": "COMPLETED"
  }
}
```

## 12.2 Notification Event

**Topic:** `datachannel.notification.requested`

```json
{
  "eventId": "EVT-100002",
  "eventType": "NOTIFICATION_REQUESTED",
  "timestamp": "2026-12-14T10:36:05Z",
  "payload": {
    "channelId": "CH-1001",
    "acknowledgementId": "ACK-100001",
    "metadataId": "META-100001",
    "subscriberIds": [
      "USR-1002"
    ],
    "message": "New data is available"
  }
}
```

## 12.3 Event Processing Requirements

- Events must have unique identifiers.
- Consumers should be idempotent.
- Failed events should support retry.
- Dead-letter handling should be implemented.
- Event versions should support schema evolution.
- Correlation IDs should be propagated across services.

---

# 13. Search and Filtering APIs

## API-SEARCH-001: Search Published Metadata

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/metadata/search` |
| Authorization | READ_METADATA permission |

### Query Parameters

```http
GET /api/v1/metadata/search?channelId=CH-1001&projectId=PROJECT-001&documentType=EQUIPMENT&page=0&size=20
```

Supported filters:

| Parameter | Description |
|---|---|
| channelId | Filter by channel |
| projectId | Filter by project |
| documentType | Filter by document type |
| fileName | Search by file name |
| publishedFrom | Start date |
| publishedTo | End date |
| page | Page number |
| size | Page size |

### Response

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "metadataId": "META-100001",
        "channelId": "CH-1001",
        "fileName": "equipment-data.json",
        "projectId": "PROJECT-001",
        "documentType": "EQUIPMENT",
        "publishedAt": "2026-12-14T10:36:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

---

# 14. Health and Monitoring APIs

## API-HEALTH-001: Application Health

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/actuator/health` |
| Authentication | Configurable; public health exposure should be restricted |

### Response

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP"
    },
    "diskSpace": {
      "status": "UP"
    }
  }
}
```

## API-HEALTH-002: Application Information

| Attribute | Value |
|---|---|
| Method | GET |
| Endpoint | `/actuator/info` |

### Response

```json
{
  "app": {
    "name": "DataChannel",
    "version": "1.0.0"
  }
}
```

Detailed Actuator endpoints should be restricted to authorized operators. Internal infrastructure details must not be exposed publicly.

---

# 15. API Endpoint Summary

| API ID | Method | Endpoint | Purpose |
|---|---|---|---|
| AUTH-001 | POST | `/auth/login` | User login |
| AUTH-002 | GET | `/auth/me` | Current user |
| USER-001 | POST | `/users` | Create user |
| USER-002 | GET | `/users` | List users |
| USER-003 | GET | `/users/{userId}` | Get user |
| USER-004 | PUT | `/users/{userId}` | Update user |
| USER-005 | PATCH | `/users/{userId}/status` | Update user status |
| CHANNEL-001 | POST | `/channels` | Create channel |
| CHANNEL-002 | GET | `/channels` | List channels |
| CHANNEL-003 | GET | `/channels/{channelId}` | Get channel |
| CHANNEL-004 | PUT | `/channels/{channelId}` | Update channel |
| CHANNEL-005 | PATCH | `/channels/{channelId}/status` | Change channel status |
| PERM-001 | POST | `/channels/{channelId}/permissions` | Assign permissions |
| PERM-002 | GET | `/channels/{channelId}/permissions` | Get permissions |
| PERM-003 | DELETE | `/channels/{channelId}/permissions/{userId}` | Remove permissions |
| PUB-001 | POST | `/channels/{channelId}/publish` | Create publishing request |
| PUB-002 | PUT | `/publish/{acknowledgementId}/content` | Upload data |
| PUB-003 | GET | `/publish/{acknowledgementId}/status` | Get publishing status |
| PUB-004 | GET | `/channels/{channelId}/publishings` | Publishing history |
| SUB-001 | POST | `/channels/{channelId}/subscriptions` | Subscribe |
| SUB-002 | DELETE | `/channels/{channelId}/subscriptions/me` | Unsubscribe |
| SUB-003 | GET | `/subscriptions/me` | Get subscriptions |
| META-001 | GET | `/channels/{channelId}/metadata` | List metadata |
| META-002 | GET | `/metadata/{metadataId}` | Get metadata |
| DATA-001 | GET | `/data/{acknowledgementId}/download` | Download data |
| NOTIFY-001 | GET | `/notifications/me` | Get notifications |
| NOTIFY-002 | PATCH | `/notifications/{notificationId}/read` | Mark notification read |
| SEARCH-001 | GET | `/metadata/search` | Search metadata |
| HEALTH-001 | GET | `/actuator/health` | Health check |
| HEALTH-002 | GET | `/actuator/info` | Application information |

---

# 16. API Design Standards

The following standards apply to all APIs.

## 16.1 Naming Convention

- Use lowercase resource names.
- Use plural nouns for collections.
- Use HTTP methods to indicate operations.
- Avoid verbs in resource URLs except for specific actions.

Examples:

Good:
- `GET /channels`
- `POST /channels`
- `GET /channels/CH-1001`

Avoid:
- `/getChannels`
- `/createChannel`

## 16.2 Validation

- Required fields must be validated.
- Invalid requests must return meaningful errors.
- File size and content type must be validated.
- Duplicate channel names should be handled according to uniqueness rules.
- Unauthorized channel access must be rejected.

## 16.3 Pagination

List APIs should support:

- page
- size
- sort

Example:

`GET /channels?page=0&size=20&sort=createdAt,desc`

## 16.4 Idempotency

Publishing request creation should support an `Idempotency-Key` header to prevent duplicate requests when clients retry after network failures.

Example:

```http
Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000
```

Kafka consumers must also implement idempotent event processing.

## 16.5 Security

- Use HTTPS.
- Never store plain-text passwords.
- Validate JWT tokens.
- Enforce channel-level permissions.
- Validate ownership of publishing acknowledgements.
- Protect file downloads.
- Audit important operations.
- Do not expose internal exception details.

---

# 17. Important Implementation Decisions

The following decisions should be confirmed during detailed design:

| Area | Initial Design Decision |
|---|---|
| Application architecture | Modular monolith initially, microservices later |
| API versioning | `/api/v1` |
| Authentication | JWT |
| User roles | ADMIN, PUBLISHER, SUBSCRIBER |
| Authorization | Role-based plus channel-level permissions |
| Publishing | Two-stage acknowledgement and file upload |
| Metadata | Stored and retrieved independently of file content |
| File storage | Azure Blob Storage in cloud deployment |
| Database | MySQL initially |
| Messaging | Kafka |
| Notifications | Kafka-driven asynchronous processing |
| Large file upload | Streaming initially; resumable upload as a later enhancement |
| API documentation | OpenAPI / Swagger |
| Error format | Standardized JSON error response |
| Observability | Correlation IDs, logs, metrics and traces |

---

# 18. OpenAPI / Swagger Deliverable

All REST endpoints should be documented using the OpenAPI 3.x specification.

Expected Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

Expected deliverables:

1. OpenAPI YAML/JSON file.
2. Swagger UI documentation.
3. Request and response examples.
4. Authentication configuration.
5. API error response definitions.
6. Endpoint-level authorization documentation.
7. Postman collection.
8. Automated API contract tests.

**End of API Specification – Version 1.0**