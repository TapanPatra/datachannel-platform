# DataChannel Platform – Architecture Design

**Version:** 1.0  
**Architecture style:** Modular Monolith (initial), evolving towards Microservices  
**Cloud platform:** Microsoft Azure  
**Backend:** Java, Spring Boot  
**Frontend:** React  
**Database:** MySQL  
**Messaging:** Apache Kafka  
**File storage:** Azure Blob Storage  

---

# 1. Application Architecture

## 1.1 High-Level Application Architecture

This diagram shows the major application components and how they communicate.

```mermaid
flowchart TB
    USERS["Users and External Applications"]

    subgraph CLIENT["Presentation Layer"]
        WEB["React Web Application"]
        API_CLIENT["External REST API Clients"]
        AI_CLIENT["AI Agents / MCP Clients"]
    end

    subgraph SECURITY["Security Layer"]
        AUTH["Spring Security"]
        JWT["JWT Authentication"]
        RBAC["Role-Based Access Control"]
        PERM["Channel-Level Permissions"]
    end

    subgraph APP["DataChannel Backend – Spring Boot Modular Monolith"]
        API["REST Controllers"]

        subgraph MODULES["Business Modules"]
            USER["User Management"]
            CHANNEL["Channel Management"]
            PUBLISH["Publishing Management"]
            SUB["Subscription Management"]
            META["Metadata Management"]
            NOTIFY["Notification Management"]
            SEARCH["Metadata Search"]
            AUDIT["Audit Management"]
        end

        SERVICE["Business Services"]
        VALIDATION["Validation and Exception Handling"]
    end

    subgraph INFRA["Application Infrastructure Layer"]
        REPO["Spring Data JPA / Repositories"]
        STORAGE["File Storage Service"]
        KAFKA_PRODUCER["Kafka Producer"]
        KAFKA_CONSUMER["Kafka Consumers"]
        MCP["MCP Server – Future"]
        AI["AI / RAG Service – Future"]
    end

    subgraph DATA["Data Layer"]
        MYSQL[("MySQL Database")]
        BLOB[("Azure Blob Storage")]
        KAFKA[("Kafka Topics")]
        VECTOR[("Vector Database – Future")]
    end

    USERS --> WEB
    USERS --> API_CLIENT
    USERS --> AI_CLIENT

    WEB --> API
    API_CLIENT --> API
    AI_CLIENT --> MCP
    MCP --> API
    MCP -.-> AI

    API --> AUTH
    AUTH --> JWT
    AUTH --> RBAC
    AUTH --> PERM
    AUTH --> MODULES

    MODULES --> SERVICE
    SERVICE --> VALIDATION
    SERVICE --> REPO
    SERVICE --> STORAGE
    SERVICE --> KAFKA_PRODUCER

    REPO --> MYSQL
    STORAGE --> BLOB
    KAFKA_PRODUCER --> KAFKA
    KAFKA --> KAFKA_CONSUMER
    KAFKA_CONSUMER --> NOTIFY

    AI -.-> VECTOR
    SEARCH --> MYSQL
    AUDIT --> MYSQL
```

## 1.2 Application Component Responsibilities

| Component | Responsibility |
|---|---|
| React Web Application | User interface for administrators, publishers and subscribers |
| REST API | Exposes application functionality through HTTP endpoints |
| Spring Security | Authenticates users and protects APIs |
| JWT | Carries authenticated user identity and claims |
| RBAC | Controls broad application capabilities |
| Channel Permissions | Controls PUBLISH, SUBSCRIBE, READ_METADATA and DOWNLOAD_DATA access |
| User Management | Creates and manages users and roles |
| Channel Management | Creates channels and configures channel properties |
| Publishing Management | Creates acknowledgement IDs and manages publishing lifecycle |
| Subscription Management | Manages subscriber registrations |
| Metadata Management | Stores and exposes published file metadata |
| Notification Management | Sends and tracks subscriber notifications |
| Search | Searches metadata using filters and pagination |
| Audit Management | Tracks important user and application operations |
| Storage Service | Uploads, retrieves and manages published files |
| Kafka | Enables asynchronous event-driven communication |
| MCP Server | Exposes selected DataChannel capabilities to AI clients |
| AI / RAG Service | Enables natural-language search and intelligent insights |

## 1.3 Core Publishing Workflow

The following diagram describes the most important business workflow.

```mermaid
sequenceDiagram
    actor Publisher
    participant API as DataChannel REST API
    participant Auth as Security Service
    participant DB as MySQL
    participant Storage as Blob Storage
    participant Kafka
    participant Notify as Notification Service
    actor Subscriber

    Publisher->>API: POST /channels/{id}/publish
    API->>Auth: Validate JWT and permissions
    Auth-->>API: Authorized

    API->>DB: Create publishing record
    DB-->>API: Acknowledgement ID

    API-->>Publisher: ACK ID + Upload URL

    Publisher->>API: PUT /publish/{ackId}/content
    API->>Storage: Upload file
    Storage-->>API: Upload successful

    API->>DB: Update publishing status
    API->>Kafka: Publish DATA_PUBLISHED event

    Kafka->>Notify: Consume publishing event
    Notify->>DB: Find channel subscribers
    Notify-->>Subscriber: Metadata notification

    Subscriber->>API: GET /channels/{id}/metadata
    API-->>Subscriber: Metadata only

    Subscriber->>API: GET /data/{ackId}/download
    API->>Storage: Retrieve file
    Storage-->>API: File content
    API-->>Subscriber: Original file
```

## 1.4 Application Architecture Evolution

| Stage | Architecture | Implementation |
|---|---|---|
| Initial | Modular Monolith | One Spring Boot application with separate business modules |
| Intermediate | Event-Driven Application | Kafka producers and consumers |
| Advanced | Microservices | Independent User, Channel, Publishing, Notification and Storage services |
| Cloud Native | Containerized Services | Docker and Kubernetes |
| AI Enabled | MCP + RAG + Agents | AI clients interact with DataChannel through controlled tools and APIs |

**Important:** Keep the first implementation as a modular monolith. Introduce microservices only when independent deployment, scaling or ownership provides a real benefit.

---

# 2. Azure Infrastructure Deployment Architecture

## 2.1 Initial Azure Deployment – App Service Architecture

This is the recommended starting deployment for the first working version of DataChannel.

```mermaid
flowchart TB
    USER["Users / External Applications"]

    subgraph AZURE["Microsoft Azure"]
        DNS["Azure DNS"]
        FRONT["Azure Front Door – Optional"]
        WAF["Web Application Firewall – Optional"]

        subgraph RG["Resource Group: rg-datachannel-dev"]
            subgraph NETWORK["Network and Security"]
                VNET["Virtual Network – If required"]
                NSG["Network Security Groups"]
                PRIVATE["Private Endpoints – Where supported"]
            end

            subgraph APP["Application Hosting"]
                STATIC["Azure Static Web Apps<br/>React Frontend"]
                APPSERVICE["Azure App Service<br/>Spring Boot REST API"]
                CONFIG["App Settings / Environment Configuration"]
            end

            subgraph DATA["Data Services"]
                MYSQL["Azure Database for MySQL"]
                BLOB["Azure Blob Storage"]
            end

            subgraph MESSAGING["Messaging"]
                EVENT["Azure Event Hubs / Kafka-Compatible Option<br/>or Managed Kafka"]
            end

            subgraph SECURITY["Identity and Secrets"]
                ENTRA["Microsoft Entra ID – Optional"]
                KV["Azure Key Vault"]
                MI["Managed Identity"]
            end

            subgraph MONITOR["Monitoring and Operations"]
                APPINSIGHTS["Application Insights"]
                MONITOR["Azure Monitor"]
                LOGS["Log Analytics Workspace"]
                ALERT["Azure Alerts"]
            end
        end
    end

    USER --> DNS
    DNS --> FRONT
    FRONT --> WAF
    WAF --> STATIC
    STATIC --> APPSERVICE

    USER --> APPSERVICE

    APPSERVICE --> CONFIG
    APPSERVICE --> MYSQL
    APPSERVICE --> BLOB
    APPSERVICE --> EVENT

    APPSERVICE --> MI
    MI --> KV
    MI --> BLOB

    APPSERVICE --> APPINSIGHTS
    APPINSIGHTS --> MONITOR
    MONITOR --> LOGS
    MONITOR --> ALERT

    VNET -.-> PRIVATE
    PRIVATE -.-> MYSQL
    PRIVATE -.-> BLOB
    NSG -.-> VNET
    ENTRA -.-> APPSERVICE
```

### Azure Resource Responsibilities

| Azure Service | Purpose |
|---|---|
| Resource Group | Groups all DataChannel Azure resources |
| Azure Static Web Apps | Hosts the React frontend |
| Azure App Service | Hosts the Spring Boot REST API |
| Azure Database for MySQL | Stores users, channels, subscriptions, metadata and publishing records |
| Azure Blob Storage | Stores published files |
| Event Hubs / Managed Kafka | Supports event-driven communication; choose a Kafka-compatible service for Kafka protocol compatibility |
| Azure Key Vault | Stores secrets, certificates and sensitive configuration |
| Managed Identity | Provides passwordless access to supported Azure services |
| Application Insights | Collects application telemetry and distributed traces |
| Azure Monitor | Monitors Azure resources and application health |
| Log Analytics | Centralizes and queries logs |
| Azure Alerts | Notifies operators about failures and performance issues |
| Azure Front Door | Optional global entry point, routing and acceleration |
| WAF | Optional web traffic protection |

**Networking note:** App Service VNet integration provides outbound connectivity; private inbound access to services requires the appropriate private endpoint and DNS configuration. Use TLS, least-privilege access and network restrictions.

## 2.2 Target Azure Deployment – Container and AKS Architecture

This is the future cloud-native architecture for the advanced stages of the project.

```mermaid
flowchart TB
    USERS["Users / External Applications"]

    subgraph AZURE["Microsoft Azure"]
        FRONT["Azure Front Door"]
        WAF["Web Application Firewall"]

        subgraph PLATFORM["Azure Kubernetes Service – AKS"]
            INGRESS["NGINX / Application Gateway Ingress"]

            subgraph NS["Kubernetes Namespace: datachannel"]
                WEB["Frontend Container"]
                GATEWAY["API Gateway"]

                USER_SVC["User Service"]
                CHANNEL_SVC["Channel Service"]
                PUBLISH_SVC["Publishing Service"]
                SUB_SVC["Subscription Service"]
                NOTIFY_SVC["Notification Service"]
                STORAGE_SVC["Storage Service"]
                MCP_SVC["MCP Server"]
            end

            HPA["Horizontal Pod Autoscaler"]
        end

        subgraph MANAGED["Azure Managed Services"]
            MYSQL["Azure Database for MySQL"]
            BLOB["Azure Blob Storage"]
            KAFKA["Managed Kafka / Event Hubs"]
            REDIS["Azure Cache for Redis – Optional"]
            VECTOR["Vector Database – Future"]
        end

        subgraph SECURITY["Security"]
            AAD["Microsoft Entra ID"]
            KV["Azure Key Vault"]
            ACR["Azure Container Registry"]
        end

        subgraph OBS["Observability"]
            AI["Application Insights"]
            AM["Azure Monitor"]
            LAW["Log Analytics"]
        end

        subgraph AI_PLATFORM["AI Platform – Future"]
            LLM["Azure OpenAI"]
            RAG["RAG Service"]
        end
    end

    USERS --> FRONT
    FRONT --> WAF
    WAF --> INGRESS
    INGRESS --> WEB
    WEB --> GATEWAY

    GATEWAY --> USER_SVC
    GATEWAY --> CHANNEL_SVC
    GATEWAY --> PUBLISH_SVC
    GATEWAY --> SUB_SVC
    GATEWAY --> NOTIFY_SVC
    GATEWAY --> MCP_SVC

    PUBLISH_SVC --> STORAGE_SVC
    STORAGE_SVC --> BLOB

    USER_SVC --> MYSQL
    CHANNEL_SVC --> MYSQL
    PUBLISH_SVC --> MYSQL
    SUB_SVC --> MYSQL
    NOTIFY_SVC --> MYSQL

    PUBLISH_SVC --> KAFKA
    KAFKA --> NOTIFY_SVC

    GATEWAY -.-> REDIS
    MCP_SVC --> RAG
    RAG --> VECTOR
    RAG --> LLM

    ACR -.-> NS
    KV -.-> NS
    AAD -.-> GATEWAY

    NS --> AI
    AI --> AM
    AM --> LAW
    HPA -.-> NS
```

### AKS Architecture Components

| Component | Responsibility |
|---|---|
| Azure Kubernetes Service | Runs and orchestrates containerized application services |
| Azure Container Registry | Stores Docker images |
| Ingress Controller | Routes external HTTP/HTTPS traffic into the cluster |
| API Gateway | Central API routing, authentication integration and rate limiting |
| Kubernetes Pods | Run application service instances |
| Horizontal Pod Autoscaler | Scales pod replicas based on configured metrics |
| Azure Database for MySQL | Managed relational database |
| Azure Blob Storage | Persistent file storage |
| Managed Kafka / Event Hubs | Asynchronous event communication |
| Azure Key Vault | Secure configuration and secrets |
| Azure Monitor | Cluster and infrastructure monitoring |
| Application Insights | Application performance and distributed tracing |
| Azure OpenAI | Provides LLM capabilities |
| RAG Service | Retrieves relevant knowledge before generating AI responses |

---

# 3. CI/CD Deployment Architecture

The application and infrastructure should be deployed through automated pipelines.

```mermaid
flowchart LR
    DEV["Developer"]
    GIT["GitHub Repository"]

    subgraph CI["Continuous Integration"]
        BUILD["Build – Maven"]
        TEST["JUnit / Mockito Tests"]
        SCAN["Code and Dependency Scan"]
        DOCKER["Docker Build"]
    end

    subgraph ARTIFACTS["Artifact Storage"]
        IMAGE["Azure Container Registry"]
        PACKAGE["Build Artifacts"]
    end

    subgraph CD["Continuous Deployment"]
        TERRAFORM["Terraform – Infrastructure"]
        DEPLOY["Deploy Application"]
        SMOKE["Smoke Tests"]
    end

    subgraph TARGET["Azure Environments"]
        DEV_ENV["Development"]
        TEST_ENV["Test / QA"]
        PROD_ENV["Production"]
    end

    DEV --> GIT
    GIT --> BUILD
    BUILD --> TEST
    TEST --> SCAN
    SCAN --> PACKAGE
    SCAN --> DOCKER
    DOCKER --> IMAGE

    GIT --> TERRAFORM
    PACKAGE --> DEPLOY
    IMAGE --> DEPLOY
    TERRAFORM --> DEPLOY

    DEPLOY --> DEV_ENV
    DEV_ENV --> SMOKE
    SMOKE --> TEST_ENV
    TEST_ENV --> PROD_ENV
```

## 3.1 CI/CD Tools

| Activity | Tool |
|---|---|
| Source Code Management | GitHub |
| Build | Maven |
| Unit Testing | JUnit 5, Mockito |
| API Testing | Postman / RestAssured |
| Code Quality | SonarQube or equivalent |
| Dependency Security | Dependabot / dependency scanning |
| Containerization | Docker |
| Image Registry | Azure Container Registry |
| Infrastructure as Code | Terraform |
| CI/CD | GitHub Actions |
| Initial Hosting | Azure App Service |
| Advanced Hosting | Azure Kubernetes Service |
| Monitoring | Azure Monitor, Application Insights |

---

# 4. Recommended Deployment Roadmap

| Project Stage | Deployment Architecture | Learning Outcome |
|---|---|---|
| Phase 1–8 | Local development | Build and test working application |
| Phase 9 | GitHub + Azure DevOps Boards | Agile project management |
| Phase 10 | Azure Static Web Apps + App Service | Deploy frontend and backend |
| Phase 11 | Azure Monitor + Application Insights | Monitoring, logging and reliability |
| Phase 12 | Docker + Docker Compose | Containerize application |
| Phase 13 | AKS + ACR | Kubernetes deployment and orchestration |
| Phase 14 | MCP Server | AI client integration |
| Phase 15 | Agentic Engineering | Multi-agent development workflow |
| Phase 16 | RAG + Vector Database | Knowledge retrieval |
| Phase 17 | Azure OpenAI + DataChannel Insights | AI-powered analytics |

# 5. Key Architecture Decisions

1. Start with a modular monolith rather than microservices.
2. Keep business logic separate from REST controllers and persistence.
3. Use MySQL for transactional data and Blob Storage for actual files.
4. Store metadata separately from file content.
5. Use acknowledgement IDs to track the publishing lifecycle.
6. Use Kafka-compatible messaging for asynchronous notifications.
7. Enforce JWT authentication, global roles and channel-level permissions.
8. Use managed identities and Key Vault instead of hardcoding secrets.
9. Use Terraform to provision Azure infrastructure.
10. Introduce Docker and AKS after the App Service deployment is understood.
11. Introduce MCP and RAG as separate capabilities, not as replacements for the REST API.
12. Add monitoring, auditing, backups and recovery planning before production deployment.

**Architecture recommendation:** Build the initial application with Spring Boot, React, MySQL and Azure App Service. Keep the architecture modular so that Kafka, Blob Storage, MCP, RAG and eventually microservices can be added without rewriting the core business logic.
