# API REST de Clientes com Integração ViaCEP

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Cloud OpenFeign](https://img.shields.io/badge/Spring_Cloud-OpenFeign-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![H2](https://img.shields.io/badge/H2-In--Memory-0052CC?style=for-the-badge&logo=databricks&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=for-the-badge&logoColor=white)

## Introdução

Este projeto foi inspirado no desafio de **Padrões de Projeto com Spring** da **DIO** (API REST de cadastro de clientes com consulta automática de endereço pelo CEP via ViaCEP).

A proposta foi ir além da implementação básica do desafio, transformando o projeto em uma base mais **escalável, reutilizável e desacoplada**. Para isso, foram aplicadas boas práticas de arquitetura (**SOLID** e **Ports & Adapters / Arquitetura em Camadas**), separação entre **Domínio**, **Aplicação**, **Infraestrutura** e **Entidades JPA**, uso de **Java Records** para DTOs, suporte a múltiplos perfis de banco de dados (**H2** e **MySQL** via **Docker**) e proteção de credenciais locais com `.gitignore` e arquivo `.example`.

---

## Stacks Utilizadas

- **Java 17** (incluindo `record` para DTOs imutáveis)
- **Spring Boot 4.2.1** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Spring Cloud OpenFeign** (`2026.0.1`) — consumo declarativo da API externa [ViaCEP](https://viacep.com.br/)
- **Hibernate / Spring Data JPA** — mapeamento objeto-relacional e criação automática de tabelas (`ddl-auto=update`)
- **MySQL** (`mysql-connector-j`) — banco de dados relacional para execução com **Docker**
- **H2 Database** (`h2` + H2 Console) — banco relacional em memória para testes rápidos sem dependências externas
- **Docker** — ambiente isolado para o banco de dados MySQL (`spring-boot-docker-compose` disponível no projeto)
- **Lombok** — redução de boilerplate em modelos e entidades (`@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@RequiredArgsConstructor`)
- **Maven** — gerenciamento de dependências e build

---

## Arquitetura e Estrutura do Projeto

O projeto segue o padrão **Ports & Adapters (Hexagonal / Clean Architecture)** aliado aos princípios **SOLID** (especialmente *Single Responsibility Principle* e *Dependency Inversion Principle*):

```text
src/main/java/com/example/devnunes/apirestcliente/
├── application/
│   ├── controller/     # Endpoints REST (ClienteController)
│   ├── dto/            # Contratos de entrada/saída em Java record
│   ├── mapper/         # Conversões entre DTO ↔ Domain ↔ Entity (ClienteMapper)
│   └── service/        # Orquestração dos casos de uso (ClienteApplicationService)
├── domain/
│   ├── model/          # Modelos puros em Java (Cliente, Endereco)
│   ├── repository/     # Interfaces/Portas de persistência (ClienteRepository, EnderecoRepository)
│   └── service/        # Interface/Porta de integração externa (ViaCepService)
├── entity/
│   ├── ClienteEntity.java   # Mapeamento JPA da tabela clientes
│   └── EnderecoEntity.java  # Mapeamento JPA da tabela enderecos
└── infrastructure/
    ├── client/         # OpenFeign + Adapter para a API do ViaCEP
    └── repository/     # Spring Data JpaRepository + Adapters que implementam as portas do domain
```

### Principais decisões de design

- **Domínio isolado (`domain/`):** as classes e interfaces do domínio são **Java puro**, sem dependências de Spring, JPA ou JSON. Isso permite evoluir regras de negócio e escrever testes unitários rápidos sem depender de banco de dados.
- **Inversão de dependência (SOLID):** `ClienteApplicationService` depende apenas das **interfaces** `ClienteRepository`, `EnderecoRepository` e `ViaCepService`. As implementações concretas ficam em `infrastructure/` via *Adapters*, facilitando trocar MySQL por CSV, memória (`List`) ou outro banco sem alterar o domínio nem os serviços.
- **DTOs como `record`:** `ClienteRequestDTO`, `ClienteResponseDTO` e `EnderecoDTO` são imutáveis, enxutos e sem boilerplate desnecessário. O `EnderecoDTO` é reaproveitado tanto na resposta do ViaCEP quanto na resposta da API.
- **`ClienteMapper` centralizado:** concentra as conversões entre as três fronteiras (`DTO ↔ Domain ↔ Entity`).
- **Repositório próprio para `Endereco` (`@ManyToOne` + cache de CEP):** vários clientes podem compartilhar o mesmo CEP apontando para uma única linha na tabela `enderecos` (chave primária `cep` e chave estrangeira `endereco_cep` em `clientes`), evitando duplicação de dados e chamadas repetidas ao ViaCEP. Não é usado `cascade` para preservar o ciclo de vida independente do endereço compartilhado.

---

## Fluxograma de Funcionamento

### Cadastro e atualização de cliente (`POST` / `PUT`)

```mermaid
flowchart TD
    A["Cliente HTTP (JSON)"] --> B["ClienteController"]
    B --> C["ClienteApplicationService"]
    C --> D{"CEP já existe no banco?\n(enderecoRepository.findByCep)"}
    D -- "Sim (cache local)" --> E["Reaproveita Endereco\n(domain)"]
    D -- "Não" --> F["ViaCepClientAdapter\n(ViaCepFeignClient)"]
    F --> G["API Externa ViaCEP"]
    G --> H["EnderecoDTO → Endereco\n(ClienteMapper)"]
    H --> I["Salva em enderecos\n(enderecoRepository.save)"]
    I --> E
    E --> J["Monta/Atualiza Cliente\n(domain)"]
    J --> K["ClienteRepositoryAdapter\n(mapper.toEntity → JpaRepository)"]
    K --> L[("MySQL / H2")]
    L --> M["Converte Entity → Domain → ClienteResponseDTO"]
    M --> N["Resposta HTTP (JSON)"]
```

### Consulta de clientes (`GET /clientes` e `GET /clientes/{id}`)

```mermaid
flowchart LR
    A["Cliente HTTP"] --> B["ClienteController"]
    B --> C["ClienteApplicationService"]
    C --> D["ClienteRepositoryAdapter"]
    D --> E["ClienteJpaRepository"]
    E --> F[("MySQL / H2")]
    F --> G["List<ClienteEntity>"]
    G --> H["Mapper: Entity → Domain"]
    H --> I["Mapper: Domain → ClienteResponseDTO"]
    I --> J["Resposta HTTP (JSON)"]
```

---

## Endpoints da API

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/clientes` | Lista todos os clientes cadastrados |
| `GET` | `/clientes/{id}` | Busca um cliente pelo ID (`404` se não existir) |
| `POST` | `/clientes` | Cadastra um novo cliente consultando/reaproveitando o endereço pelo CEP |
| `PUT` | `/clientes/{id}` | Atualiza nome e endereço de um cliente existente (`404` se não existir) |
| `DELETE` | `/clientes/{id}` | Remove um cliente pelo ID (`204 No Content`) |

**Exemplo de requisição (`POST /clientes`):**
```json
{
  "nome": "Maria Silva",
  "cep": "01001000"
}
```

**Exemplo de resposta (`200 OK`):**
```json
{
  "id": 1,
  "nome": "Maria Silva",
  "endereco": {
    "cep": "01001-000",
    "logradouro": "Praça da Sé",
    "complemento": "lado ímpar",
    "bairro": "Sé",
    "localidade": "São Paulo",
    "uf": "SP",
    "ibge": "3550308",
    "gia": "1004",
    "ddd": "11",
    "siafi": "7107"
  }
}
```

---

## Como Rodar o Projeto

### Pré-requisitos
- **Java 17** ou superior
- **Maven** (ou use o wrapper `./mvnw` / `mvnw.cmd` do projeto)
- **Docker** *(opcional — necessário apenas para usar o profile `mysql`)*

### Opção 1 — Rodando com H2 em memória (mais rápido, sem Docker)

1. No arquivo `src/main/resources/application.properties`, defina o profile como `h2`:
   ```properties
   spring.profiles.active=h2
   ```
2. Execute a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(No Windows: `mvnw.cmd spring-boot:run`)*
3. A API ficará disponível em `http://localhost:8080/clientes`.
4. O console web do H2 pode ser acessado em `http://localhost:8080/h2-console` (URL JDBC: `jdbc:h2:mem:bancodeclientes`, usuário: `sa`, senha vazia).

### Opção 2 — Rodando com MySQL (Docker)

1. Suba um container MySQL na porta `3306` com o banco `bancodeclientes` (ou ajuste conforme seu ambiente).
2. Copie o arquivo de exemplo para criar suas credenciais locais (este arquivo é ignorado pelo `.gitignore` e não sobe para o Git):
   ```bash
   cp src/main/resources/application-mysql.properties.example src/main/resources/application-mysql.properties
   ```
3. Preencha `src/main/resources/application-mysql.properties` com sua URL, usuário e senha:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/bancodeclientes
   spring.datasource.username=SEU_USUARIO
   spring.datasource.password=SUA_SENHA
   ```
4. No arquivo `src/main/resources/application.properties`, mantenha:
   ```properties
   spring.profiles.active=mysql
   ```
5. Execute a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
   As tabelas `clientes` e `enderecos` serão criadas automaticamente pelo Hibernate na inicialização.

### Observação para quem usa IntelliJ IDEA
- Ative o processamento de anotações do Lombok em **Build, Execution, Deployment → Compiler → Annotation Processors** (ou clique em *Enable annotation processing* quando a IDE sugerir).
- Na aba **Database**, após rodar a aplicação pela primeira vez, clique em **Refresh** para a IDE sincronizar as tabelas criadas automaticamente pelo Hibernate.

---

## Conclusão — O que este sistema resolve

A aplicação resolve o gerenciamento de clientes com **enriquecimento automático de endereço via CEP**, evitando digitação manual de logradouro, bairro, cidade e estado. Além disso, o **cache local de endereços** reduz chamadas desnecessárias à API externa do ViaCEP e evita duplicação de dados no banco por meio do relacionamento `@ManyToOne`.

Mais do que um CRUD funcional, o projeto demonstra na prática como estruturar uma API Spring Boot de forma **limpa, testável, segura (sem expor credenciais no Git) e pronta para crescer** — seja para adicionar novas regras de negócio, integrar novos clientes HTTP ou trocar a camada de persistência sem reescrever o núcleo da aplicação.
