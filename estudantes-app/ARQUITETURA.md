# 🏛️ Arquitetura do Projeto — CRUD de Estudantes

> **Como ver os diagramas como imagem:** os diagramas abaixo usam **Mermaid**.
> Eles aparecem renderizados automaticamente no **GitHub** e no **VS Code**
> (instale a extensão *"Markdown Preview Mermaid Support"* e abra o preview com
> `Ctrl+Shift+V`). Os diagramas em "caixinhas" (ASCII) aparecem em qualquer editor.

---

## 1. Visão geral em uma frase

> Uma aplicação **Jakarta EE** empacotada como **`.war`**, publicada no **WildFly**,
> que expõe uma **API REST** (JAX-RS) para fazer CRUD de estudantes, guardando os
> dados no **MySQL** através do **JPA/Hibernate**.

```
   VOCÊ (Postman / navegador / curl)
              │  HTTP + JSON
              ▼
   ┌──────────────────────────┐
   │        WildFly 40        │   ← o servidor de aplicação
   │  ┌────────────────────┐  │
   │  │   estudantes.war   │  │   ← a SUA aplicação
   │  └────────────────────┘  │
   └──────────────────────────┘
              │  SQL
              ▼
        ┌───────────┐
        │   MySQL   │   ← banco de dados (estudantes_db)
        └───────────┘
```

---

## 2. Árvore de arquivos (o que é cada coisa)

```
estudantes-app/
│
├── pom.xml                      ← 📦 "receita" do Maven: o que baixar e como gerar o .war
│
├── ARQUITETURA.md               ← 📄 este documento
├── COMO-RODAR.md                ← 📄 passo a passo para executar
├── wildfly-setup.cli            ← ⚙️  script que liga o WildFly ao MySQL
│
└── src/main/                    ← 💻 todo o código-fonte fica aqui dentro
    │
    ├── java/com/lab/estudantes/ ← ☕ classes Java (a lógica)
    │   ├── RestApplication.java     ← 🚪 PORTA: ativa o REST no caminho /api
    │   ├── EstudanteResource.java   ← 🌐 CONTROLLER: recebe as chamadas HTTP
    │   ├── EstudanteRepository.java ← 🗄️  DAO: conversa com o banco (JPA)
    │   └── Estudante.java           ← 🧱 ENTIDADE: o "molde" da tabela
    │
    ├── resources/META-INF/
    │   └── persistence.xml      ← 🔌 configura a conexão JPA → datasource
    │
    └── webapp/
        ├── WEB-INF/
        │   └── beans.xml        ← 🫛 liga o CDI (injeção de dependência)
        └── swagger/
            └── index.html       ← 📖 página interativa do Swagger UI
```

> 💡 O `pom.xml` também ganhou as dependências **`swagger-jaxrs2-jakarta`**
> (gera o documento OpenAPI a partir das anotações) e **`swagger-ui`** (os
> arquivos da página interativa). Ambas viajam dentro do `.war`.

### Tabela de responsabilidades

| Arquivo | Camada | Responsabilidade | Anotações-chave |
|---------|--------|------------------|-----------------|
| `RestApplication.java` | Configuração | Define o prefixo `/api` de todas as rotas | `@ApplicationPath` |
| `EstudanteResource.java` | Apresentação (Controller) | Mapeia URLs/verbos HTTP → métodos Java; devolve JSON | `@Path` `@GET` `@POST` `@PUT` `@DELETE` |
| `EstudanteRepository.java` | Persistência (DAO) | Salva, busca, atualiza e remove no banco | `@ApplicationScoped` `@Transactional` `@PersistenceContext` |
| `Estudante.java` | Domínio (Modelo) | Representa uma linha da tabela `estudante` | `@Entity` `@Id` `@GeneratedValue` |
| `swagger/index.html` | Documentação | Página interativa que consome o documento OpenAPI | — |
| `persistence.xml` | Configuração | Diz qual datasource usar e que o Hibernate crie a tabela | — |
| `beans.xml` | Configuração | Habilita injeção de dependências (CDI) | — |
| `pom.xml` | Build | Define dependências e empacotamento `war` | — |

---

## 3. As camadas (arquitetura em "andares")

Cada andar só conversa com o de baixo. Isso mantém o código organizado:
mexer no banco não quebra a API, e vice-versa.

```mermaid
flowchart TD
    Cliente["🧑 Cliente<br/>(Postman / curl / navegador)"]
    subgraph WAR["📦 estudantes.war (dentro do WildFly)"]
        direction TB
        App["🚪 RestApplication<br/><i>@ApplicationPath('/api')</i>"]
        Res["🌐 EstudanteResource<br/><i>camada REST / Controller</i>"]
        Repo["🗄️ EstudanteRepository<br/><i>camada de acesso a dados</i>"]
        Ent["🧱 Estudante<br/><i>entidade JPA</i>"]
    end
    DB[("🐬 MySQL<br/>estudantes_db")]

    Cliente -->|"HTTP + JSON"| App
    App --> Res
    Res -->|"chama métodos"| Repo
    Repo -->|"usa o molde"| Ent
    Repo -->|"SQL via Hibernate"| DB

    classDef cli fill:#fde68a,stroke:#b45309,color:#000;
    classDef ctrl fill:#bfdbfe,stroke:#1d4ed8,color:#000;
    classDef dao fill:#bbf7d0,stroke:#15803d,color:#000;
    classDef db fill:#e9d5ff,stroke:#7e22ce,color:#000;
    class Cliente cli;
    class App,Res ctrl;
    class Repo,Ent dao;
    class DB db;
```

---

## 4. O que acontece numa requisição (passo a passo)

Exemplo: **criar um estudante** com `POST /api/estudantes`.

```mermaid
sequenceDiagram
    autonumber
    participant C as 🧑 Cliente
    participant W as 🟥 WildFly (JAX-RS)
    participant R as 🌐 EstudanteResource
    participant D as 🗄️ EstudanteRepository
    participant H as ♻️ Hibernate (JPA)
    participant M as 🐬 MySQL

    C->>W: POST /estudantes/api/estudantes<br/>{ "nome": "Ana", ... }
    W->>R: converte JSON → objeto Estudante
    R->>D: criar(estudante)
    D->>H: em.persist(estudante)
    H->>M: INSERT INTO estudante (...)
    M-->>H: id gerado = 1
    H-->>D: estudante com id
    D-->>R: estudante salvo
    R-->>W: objeto → JSON
    W-->>C: 201 Created<br/>{ "id": 1, "nome": "Ana", ... }
```

**Em palavras:**
1. O cliente manda JSON via HTTP.
2. O WildFly (JAX-RS) transforma o JSON num objeto `Estudante`.
3. O `Resource` (controller) recebe e chama o `Repository`.
4. O `Repository` usa o JPA (`EntityManager`) para persistir.
5. O Hibernate gera o `INSERT` e o MySQL executa.
6. A resposta volta convertida em JSON com status HTTP `201 Created`.

---

## 5. Mapa de endpoints (a API completa)

URL base: **`http://localhost:8080/estudantes/api/estudantes`**

```mermaid
flowchart LR
    subgraph API["🌐 /api/estudantes"]
        L["GET /<br/>📋 listar todos"]
        G["GET /{id}<br/>🔍 buscar um"]
        P["POST /<br/>➕ criar"]
        U["PUT /{id}<br/>✏️ atualizar"]
        D["DELETE /{id}<br/>🗑️ remover"]
    end
    L --> R[(estudante)]
    G --> R
    P --> R
    U --> R
    D --> R
```

| Verbo | Caminho | Ação | Sucesso | Erro |
|-------|---------|------|---------|------|
| `GET` | `/api/estudantes` | Lista todos | `200 OK` | — |
| `GET` | `/api/estudantes/{id}` | Busca um | `200 OK` | `404` se não existe |
| `POST` | `/api/estudantes` | Cria | `201 Created` | — |
| `PUT` | `/api/estudantes/{id}` | Atualiza | `200 OK` | `404` se não existe |
| `DELETE` | `/api/estudantes/{id}` | Remove | `204 No Content` | `404` se não existe |

---

## 6. 📖 Swagger / OpenAPI (documentação interativa)

O projeto inclui **Swagger**, que dá uma página web onde você **vê e testa** todos
os endpoints sem precisar de Postman ou curl.

### Endereços

| Recurso | URL |
|---------|-----|
| 🖥️ **Página interativa (Swagger UI)** | `http://localhost:8080/estudantes/swagger/index.html` |
| 📄 Documento OpenAPI (JSON) | `http://localhost:8080/estudantes/api/openapi.json` |
| 📄 Documento OpenAPI (YAML) | `http://localhost:8080/estudantes/api/openapi.yaml` |

### Como funciona por baixo

O Swagger tem **duas partes** que trabalham juntas:

```mermaid
flowchart LR
    subgraph WAR["📦 estudantes.war"]
        ANN["🏷️ Anotações na API<br/>@Operation, @Tag,<br/>@OpenAPIDefinition"]
        GEN["⚙️ swagger-jaxrs2<br/>(lê as anotações)"]
        DOC["📄 /api/openapi.json<br/>(documento gerado)"]
        UI["📖 /swagger/index.html<br/>(Swagger UI)"]
    end
    Browser["🧑 Navegador"]

    ANN --> GEN
    GEN --> DOC
    Browser -->|"1. abre a página"| UI
    UI -->|"2. baixa o documento"| DOC
    UI -->|"3. mostra os botões<br/>'Try it out'"| Browser

    classDef gen fill:#bbf7d0,stroke:#15803d,color:#000;
    classDef ui fill:#bfdbfe,stroke:#1d4ed8,color:#000;
    class ANN,GEN,DOC gen;
    class UI,Browser ui;
```

1. **Geração do documento:** a biblioteca `swagger-jaxrs2` lê as anotações
   (`@Operation`, `@Tag`, `@OpenAPIDefinition`) das suas classes JAX-RS e monta
   o documento OpenAPI, servido em `/api/openapi.json`.
2. **A página visual:** o `swagger/index.html` carrega o **Swagger UI** (vindo do
   webjar) e aponta para esse documento — gerando a tela com o botão
   **"Try it out"** para disparar requisições reais na sua API.

> ✅ Tudo embutido no `.war`: nada precisa ser configurado no WildFly para o
> Swagger funcionar.

---

## 7. De onde a URL vem (como o endereço é montado)

A URL final é a soma de **3 pedaços** definidos em lugares diferentes:

```
http://localhost:8080 / estudantes / api / estudantes / 1
└─────────┬─────────┘   └────┬───┘  └┬─┘  └────┬────┘ └┬┘
       servidor          contexto    │      recurso    id
     (WildFly)              │         │         │
                           │         │         └─ @Path("/estudantes")  ← EstudanteResource
                           │         └─────────── @ApplicationPath("/api") ← RestApplication
                           └───────────────────── nome do .war (finalName=estudantes no pom.xml)
```

---

## 8. Como o `.war` é construído (build)

```mermaid
flowchart LR
    SRC["📁 src/main/...<br/>(código + configs)"] --> MVN["⚙️ mvn package"]
    POM["📦 pom.xml"] --> MVN
    MVN --> WAR["📦 target/estudantes.war"]
    WAR -->|"copiar para"| DEP["📂 standalone/deployments/"]
    DEP -->|"WildFly detecta e publica"| RUN["🚀 App no ar!"]
```

**Comando:**
```bash
mvn clean package
copy target\estudantes.war ..\standalone\deployments\
```

---

## 9. Como o WildFly fala com o MySQL

A aplicação **não** tem a senha do banco. Ela apenas pede um *datasource* pelo
nome (`EstudantesDS`); quem guarda os dados de conexão é o **WildFly**.

```mermaid
flowchart TD
    PU["persistence.xml<br/><i>jta-data-source =<br/>java:jboss/datasources/EstudantesDS</i>"]
    DS["⚙️ Datasource EstudantesDS<br/>(configurado no WildFly via wildfly-setup.cli)"]
    DRV["🔌 Driver MySQL<br/>(módulo com.mysql)"]
    DB[("🐬 MySQL<br/>localhost:3306/estudantes_db")]

    PU -->|"procura pelo nome (JNDI)"| DS
    DS -->|"usa"| DRV
    DRV -->|"conecta"| DB
```

**Por que assim?** Separar a senha do código é mais seguro e permite trocar o
banco (ex.: dev → produção) sem recompilar a aplicação.

---

## 10. Glossário rápido

| Termo | O que é |
|-------|---------|
| **WildFly** | Servidor de aplicação que roda apps Jakarta EE (ex-JBoss) |
| **`.war`** | *Web ARchive* — o pacote único com a sua aplicação web |
| **Jakarta EE** | Conjunto de padrões Java para apps corporativas |
| **JAX-RS** | Padrão para criar APIs REST (os endpoints HTTP) |
| **JPA** | Padrão para mapear objetos Java ↔ tabelas do banco |
| **Hibernate** | A implementação do JPA que o WildFly usa |
| **CDI** | Injeção de dependência (o `@Inject` que conecta as classes) |
| **Datasource** | Configuração de conexão com o banco, guardada no servidor |
| **JNDI** | "Lista telefônica" do servidor; acha o datasource pelo nome |
| **Entidade** | Classe Java que representa uma tabela |
| **DAO / Repository** | Classe que isola o acesso ao banco |
| **OpenAPI** | Padrão para descrever uma API REST num documento (JSON/YAML) |
| **Swagger UI** | Página web que lê um documento OpenAPI e permite testar a API |
| **webjar** | Biblioteca de arquivos web (CSS/JS) empacotada como um `.jar` |
```