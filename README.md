# Asterion Nexus — Japan Operations (CP70055E Coursework 2)

**Module:** CP70055E — Mobile Web Component Development (University of West London)  
**Assessment:** Coursework 2 — Component-Based Software Implementation  
**Student:** Jay Mangukiya (ID: 34175407)  
**Architecture Baseline:** Coursework 1 Component Model Specification (OMG UML 2.5.1 / Cheesman & Daniels)

---

## 1. Overview & Alignment with Coursework 1

**Asterion Nexus (Japan Operations)** is a four-tier, component-based mobile web Progressive Web Application (PWA) and Spring Boot REST backend built directly from the Coursework 1 UML Component Model. It implements all **10 Use Cases (UC-01 to UC-10)**, **5 Business Component Packages**, **18 Type Model Classes** (`<<core>>` and `<<type>>`), **5 System Interfaces**, **5 Business Interfaces**, **12 OCL Business Rules (BR-01 to BR-12)**, and **4 Hexagonal External Corporate System Simulators**, anchored to Asterion Global's **Japan regional operations** (Tokyo HQ, Osaka Kansai Hub, Yokohama Maritime Yard, and Nagoya Industrial Corridor).

### Architecture Tiers
| Tier | Implementation | Responsibility |
| :--- | :--- | :--- |
| **Tier 1: Presentation (Mobile Web PWA)** | React 18 + TypeScript + Vite + Service Worker + IndexedDB (`frontend/`) | Responsive mobile-first client (`NexusPWAWebClient`), offline inspection packages, HTML5 client signature pad, UUIDv4 idempotent sync queue, 7-actor role switcher |
| **Tier 2: System Facades (REST Controllers)** | Spring Boot `@RestController` (`IKnowledgeWorkflowSys`, `IAllocationSys`, `IFieldInspectionSys`, `IIdentityAccessSys`, `IGovernanceAnalyticsSys`) | Stateless HTTPS/JSON endpoints, request validation, HTTP status mapping (`200`, `201`, `202`, `403`, `409`, `422`) |
| **Tier 3: Core Business Components** | Spring `@Service` (`IKnowledgeAssetMgr`, `ISpecialistBookingMgr`, `IInspectionEvidenceMgr`, `IIdentityBarrierMgr`, `IMetricsLedgerMgr`) | Enforcement of all 12 OCL business invariants (BR-01 to BR-12) and cross-cutting ABAC/Ethical Wall controls |
| **Tier 4: Persistence & External Adapters** | PostgreSQL 16 (with `BEFORE UPDATE OR DELETE` append-only triggers) + JPA `@Version` + Deterministic Simulators (`HR`, `Corp Project`, `Client Auth`, `Access & Travel GW`) | Immutable evidence ledger, optimistic concurrency locking, and swappable hexagonal enterprise ports |

---

## 2. Quick Start (Docker — Recommended)

```bash
git clone https://github.com/<your-username>/asterion-nexus-japan-cw2.git
cd asterion-nexus-japan-cw2
docker compose up --build
```

Once running:
- **Mobile Web PWA (Frontend):** `http://localhost:5173`
- **Spring Boot REST API (Backend):** `http://localhost:8080/api`
- **Health & Status Endpoint:** `http://localhost:8080/actuator/health`
- **PostgreSQL Database:** `localhost:5432` (`asterion_nexus` / `nexus_user` / `nexus_pass`)

---

## 3. Local Development Without Docker

### Backend (Java 21 + Maven)
```bash
cd backend
# Runs immediately with embedded H2 in PostgreSQL compatibility mode (or set SPRING_PROFILES_ACTIVE=postgres)
mvn spring-boot:run
```

### Frontend (Node 20+ + React/TypeScript PWA)
```bash
cd frontend
npm install
npm run dev
```

---

## 4. REST API Endpoints (Mapping CW1 System Interfaces)

| System Interface | Base Path | Key Operations | Covered Use Cases & Rules |
| :--- | :--- | :--- | :--- |
| `IKnowledgeWorkflowSys` | `/api/knowledge` | `GET /assets`, `POST /versions`, `POST /reviews`, `POST /variants`, `POST /sections/{id}/withdraw` | UC-01, UC-02, UC-07; BR-01, BR-02, BR-03 |
| `IAllocationSys` | `/api/allocations` | `GET /specialists`, `GET /bookings`, `POST /bookings`, `PUT /bookings/{id}/substitute` | UC-03; BR-04, BR-05, BR-06 |
| `IFieldInspectionSys` | `/api/inspections` | `GET /offline-package/{projectId}`, `POST /exceptions`, `POST /sync`, `POST /reconcile`, `GET /all` | UC-04, UC-05, UC-08; BR-08, BR-09 |
| `IIdentityAccessSys` | `/api/auth-audit` | `POST /evaluate`, `GET /identities`, `GET /workspaces`, `POST /feeds/simulate`, `GET /evidence/{inspectionId}` | UC-09, UC-10; BR-07, BR-10, BR-11 |
| `IGovernanceAnalyticsSys` | `/api/metrics` | `GET /governance`, `POST /snapshots/freeze`, `GET /lineage` | UC-06; BR-12 |

---

## 5. Automated Verification Suite

```bash
cd backend
mvn test
```

Verifies all 12 OCL business invariants including Separation of Duties (BR-02), concurrent booking lock conflict `409` (BR-04), mid-slot certification expiry `422` (BR-05), substitution revocation cascade (BR-06), idempotent offline retry `200 OK` (BR-09), authority precedence & outage fail-closed (BR-10/11), and k-anonymity suppression `k >= 5` (BR-12).
