# Diagrammes – Phase 1 (S1 : Demandes de bourses)

## Architecture et responsabilités

```mermaid
flowchart LR
    Client["Client HTTP (cmd / curl)"] -->|"POST / GET JSON"| A["Ministère A : Enseignement Supérieur\nJava 17 / JAX-RS (port 8080)"]
    A -->|"GET /api/v1/eligibilites/{ref}"| B["Ministère B : Affaires Sociales\nPython 3.11 (port 8081)"]
    A -->|"POST /api/v1/engagements"| C["Ministère C : Finances\nNode.js 22 (port 8082)"]
```

## Séquence nominale (T2)

```mermaid
sequenceDiagram
    participant Client
    participant A as Ministère A (8080)
    participant B as Ministère B (8081)
    participant C as Ministère C (8082)

    Client->>A: POST /api/v1/demandes-bourses (ETU-001, SOC-001)
    A->>B: GET /api/v1/eligibilites/SOC-001
    B-->>A: 200 OK (eligible: true)
    A->>C: POST /api/v1/engagements (DOS-001, 5000 MRU)
    C-->>A: 201 Created (ENG-001)
    A-->>Client: 201 Created (DOS-001, ACCEPTEE, ENG-001)
```
