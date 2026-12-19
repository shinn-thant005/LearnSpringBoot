# Project Plan: Household Linkage & Local AI Intelligence System


This document provides a visual and functional overview of how our system links household list records, processes natural language queries using a local AI, generates custom hierarchy diagrams, and performs cross-document verification.

## 1. High-Level System Flow

At its core, the system converts static household list documents (e.g., _အိမ်ထောင်စုစာရင်း_) into a searchable **Graph Database** of people and households. A **Local AI** acts as the translator between the user's plain-language prompt and the graph engine.

```mermaid
flowchart TD
    A[Household List Documents] -->|OCR / Data Entry| B[(Structured Graph Database)]
    U[User Natural Language Prompt] --> C[Local AI Engine]
    C -->|Extracts: Intent, Entity, Degree, Attribute| D[Query & Graph Traversal Engine]
    B <--> D
    D --> E{Output Mode}
    E -->|Standard / Filtered| F[Relation Hierarchy Diagram]
    E -->|Attribute Mapping| G[Custom Attribute Hierarchy<br/>Profession, City, etc.]
    E -->|Cross-Check| H[Verification & Anomaly Report]
```

**How to explain this to your teammate:**

1. Data is stored as connected **nodes** (People, Households) and **edges** (Parent of, Spouse of, Lives in).
    
2. Instead of writing complex database queries, the user types a normal sentence.
    
3. The **Local AI** keeps sensitive data private on-device while understanding _who_ the user is asking about, _how far_ to look (1-degree, 2-degree), and _what_ to display or verify.
    

## 2. Feature 1: Standard Household Linkage & Hierarchy

This feature builds the baseline family tree and household-to-household linkage from the database.

```mermaid
graph TD
    H1["Household #101 (Parents)"]
    H2["Household #205 (Son's Family)"]
    
    H1 --- F["Father<br/>NRC: 12/XXX(N)111111"]
    H1 --- M["Mother<br/>NRC: 12/XXX(N)222222"]
    
    F & M -->|Parents of| S["Son<br/>NRC: 12/XXX(N)333333"]
    H2 --- S
    H2 --- W["Wife<br/>NRC: 12/XXX(N)444444"]
    S <-->|Married to| W
    S & W -->|Parents of| C["Child"]
```

- **Key Idea:** Even when a son moves out and registers a new household serial number (`#205`), the system links him back to his parents' household (`#101`) through matching NRC/parental records.
    

## 3. Feature 2: Natural Language Retrieval (Local AI)

The user can filter out noise and generate **only** the diagram they ask for, mapped by specific relations or attributes.

### A. Focused Relation Retrieval (Degree-based)

> **Example Prompt:** _"Show me the 1-degree relation of the person with NRC `12/XXX(N)333333`."_

The AI isolates only the immediate connections (1 step away) and hides grandparents, cousins, or unrelated household members.

```mermaid
graph LR
    F["Father"] -->|1° Parent| Target(("Target Person<br/>NRC: 12/XXX(N)333333"))
    M["Mother"] -->|1° Parent| Target
    Target <-->|1° Spouse| W["Wife"]
    Target -->|1° Child| C["Child"]
    
    style Target fill:#f9f,stroke:#333,stroke-width:2px
```

### B. Custom Attribute Projection: Profession Hierarchy

> **Example Prompt:** _"Show the profession hierarchy of the people connected to this household."_

Instead of displaying names and NRCs as the primary focus, the engine swaps the visual labels to show the requested field (**Profession**).

```mermaid
graph TD
    P1["Father: Teacher"] & P2["Mother: Housewife"] --> P3["Electric Engineer"]
    P3 <-->|Married to| P4["Nurse"]
```

### C. Custom Attribute Projection: Location / Origin Hierarchy

> **Example Prompt:** _"Show the hierarchy of cities where the people in this household are living and originally from."_

This allows tracing migration or geographic patterns across generations using the exact same underlying family graph.

```mermaid
graph TD
    O1["Grandparents/Origin: City A"] --> F["Father: Taung Gyi"]
    O2["Grandparents/Origin: City B"] --> M["Mother: Taung Gyi"]
    F & M --> S["Person: Naypyitaw"]
```

> **Scalability:** Because every person node holds multiple attributes (`Name`, `NRC`, `DOB`, `Profession`, `Ethnicity`, `Religion`, `City`, `Serial No.`), the same query engine can generate hierarchy diagrams for **any** attribute stored in the household list.

## 4. Feature 3: Cross-Document Verification

This feature uses the graph connections to audit data consistency across multiple household documents up to a user-specified degree.

> **Example Prompt:** _"Cross-check Household Serial No. `အိမ်ထောင်စုအမှတ်စဉ်-101` (or NRC `12/XXX(N)333333`) up to 2 degrees of relation."_

```mermaid
flowchart LR
    P["User Prompt:<br/>Serial No. / NRC + Degree (1 or 2)"] --> T["Graph Traversal:<br/>Gather all records within N degrees"]
    T --> V["Local AI Comparator:<br/>Compare overlapping fields"]
    V --> R1["Exact Match ✓"]
    V --> R2["Spelling Mismatch<br/>(e.g., 'U Ba' vs 'U Baa')"]
    V --> R3["Data Conflict / Fraud Flag<br/>(e.g., Different DOB, conflicting parent NRC)"]
```

### What the AI Checks Across Documents

|Check Type|Example Found Across Records|Flag Level|
|---|---|---|
|**Spelling Errors**|Father's name listed as _U Kyaw_ in Household `#101` vs. _U Kyaw Gyi_ / typo in Household `#205`.|Low (Typo Warning)|
|**Data Mismatch**|Person's Date of Birth is `1990-05-12` in one document and `1992-05-12` in another.|Medium (Conflict)|
|**Possible Fraud**|Same NRC number linked to two different sets of parents, or impossible age gap (e.g., parent younger than child).|High (Fraud Alert)|

## 5. Recommended Next Steps for Development

1. **Define the Data Schema:** Agree on the exact fields extracted from each household list (`Serial No.`, `NRC`, `Name`, `Relation`, `DOB`, `Profession`, `Origin/City`).
    
2. **Graph Structure:** Choose a lightweight graph layer (e.g., Neo4j or NetworkX for prototyping) to handle 1-degree and 2-degree traversals cleanly.
    
3. **Local AI Prompt Pipeline:** Build a structured output template so the Local AI always returns clean JSON (e.g., `{"action": "verify", "target": "NRC", "degree": 2, "display_field": "profession"}`).
    
4. **Diagram Renderer:** Render the returned JSON graph directly into the UI using a tool like Mermaid.js, React Flow, or D3.js.