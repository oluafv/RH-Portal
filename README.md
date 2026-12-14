# Portal de RH Corporativo — EMS Oracle

Sistema Full-Stack de Gestão de Recursos Humanos (**Funcionários, Departamentos, Auditoria Salarial e Solicitações de Férias/Licenças**) desenvolvido com **Java 17**, **Spring Boot**, **Oracle Database (SQL & PL/SQL)**, **Spring Security + JWT**, **HTML5/CSS3/JavaScript Puro** e **Docker**.

---

## Arquitetura do Sistema

```mermaid
flowchart LR
    UI["Frontend Web\n(HTML5 + CSS3 + Vanilla JS)"] -->|"REST JSON\nAuthorization: Bearer JWT"| SEC["Spring Security\n(JwtAuthFilter + RBAC)"]
    SEC --> CTRL["Controllers REST\n(@Valid + Pageable)"]
    CTRL --> SVC["Camada de Serviço\n(@Transactional + Regras)"]
    SVC --> REPO["Spring Data JPA & JDBC\n(@EntityGraph + SimpleJdbcCall)"]
    REPO --> ORA[("Oracle Database\nTabelas + Sequences +\nProcedure & Trigger PL/SQL")]
```

---

## Principais Funcionalidades e Destaques Técnicos

* **Autenticação e Autorização Stateless (Spring Security + JWT):**
  * Senhas criptografadas com `BCryptPasswordEncoder` e semeadura inicial automática (`DataSeeder`).
  * Controle de acesso baseado em perfis (**RBAC**):
    * `ROLE_USER`: consulta departamentos/funcionários e registra novas solicitações de férias (`POST /api/leaves`).
    * `ROLE_ADMIN`: acesso completo (criação, edição, exclusão de funcionários, reajuste salarial em lote e aprovação/rejeição de férias).
* **Integração Avançada com Oracle Database & PL/SQL:**
  * Geração de chaves primárias via **Oracle Sequences** (`dept_seq`, `emp_seq`, `audit_seq`, `user_seq`, `leave_seq`) mapeadas no Hibernate com `@SequenceGenerator`.
  * **Consultas Analíticas:** Painel de métricas por departamento utilizando `LEFT JOIN`, `COUNT(e.emp_id)` e `ROUND(NVL(AVG(e.salary), 0), 2)` para contemplar departamentos sem funcionários alocados.
  * **Stored Procedure (`give_dept_raise`):** Reajuste salarial percentual em lote por departamento, retornando o total de registros afetados via `SQL%ROWCOUNT` (`OUT` parameter consumido com `SimpleJdbcCall`).
  * **Trigger de Auditoria (`trg_audit_salary`):** Trigger `AFTER UPDATE OF salary ON employees FOR EACH ROW` que registra automaticamente `:OLD.salary` e `:NEW.salary` na tabela `salary_audit_log` sempre que ocorre alteração salarial.
* **Performance, Paginação e Padronização REST:**
  * Paginação e ordenação server-side com `Page<T>` e `Pageable` (`@PageableDefault`), combinadas com `@EntityGraph` para prevenir o problema de consultas **N+1**.
  * Uso de **DTOs imutáveis (`record`)**, `BigDecimal` para valores monetários e validação declarativa com **Jakarta Bean Validation (`@Valid`)**.
  * Tratamento centralizado de erros com `@RestControllerAdvice` (`GlobalExceptionHandler`), retornando payloads padronizados (`400`, `404`, `409`).
* **Frontend Responsivo sem Frameworks Pesados:**
  * Consumo assíncrono via `fetch()` (`async`/`await`) com injeção automática do token JWT e tratamento de expiração (`401`) e permissão (`403`).
  * Busca dinâmica com **Debounce (`setTimeout` 300ms)**, paginação com `URLSearchParams`, prevenção contra **XSS** via `textContent` e **Event Delegation** no DOM.
* **Qualidade e Infraestrutura:**
  * Testes unitários isolados da camada de serviço com **JUnit 5**, **Mockito** e **`ArgumentCaptor`**.
  * Conteinerização com **`Dockerfile` Multi-Stage** (build com Maven/JDK 17 e runtime enxuto com JRE 17) e **`docker-compose.yml`**.

---

## Tecnologias Utilizadas

| Camada | Tecnologias |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot, Spring Web MVC, Spring Data JPA / Hibernate, Spring JDBC, Bean Validation, Lombok |
| **Segurança** | Spring Security (Stateless), JSON Web Token (`jjwt 0.12.6`), BCrypt |
| **Banco de Dados** | Oracle Database (XE / Free), Oracle SQL, PL/SQL (Stored Procedures & Triggers), `ojdbc17` |
| **Frontend** | HTML5 Semântico, CSS3, JavaScript Moderno (ES6+, Fetch API, DOM Event Delegation) |
| **Testes & DevOps** | JUnit 5, Mockito, Maven, Git (Feature Branch Workflow), Docker & Docker Compose |

---

## Estrutura de Pastas

```text
NewProject/
├── sql/
│   └── schema.sql                 # DDL completo (Sequences, Tabelas, Constraints, Procedure e Trigger PL/SQL)
├── src/
│   ├── main/
│   │   ├── java/br/com/oluaProject/NewProject/
│   │   │   ├── config/            # SecurityConfig e DataSeeder (usuários iniciais BCrypt)
│   │   │   ├── controller/        # Endpoints REST (Auth, Employee, Department, LeaveRequest)
│   │   │   ├── dto/               # Contratos de entrada/saída com Java Records e Projections
│   │   │   ├── entity/            # Entidades JPA e Enums
│   │   │   ├── exception/         # Exceções de negócio e GlobalExceptionHandler (@RestControllerAdvice)
│   │   │   ├── repository/        # Interfaces Spring Data JPA (@Query, @EntityGraph)
│   │   │   ├── security/          # JwtService e JwtAuthFilter (OncePerRequestFilter)
│   │   │   └── service/           # Regras de negócio e controle transacional (@Transactional)
│   │   └── resources/
│   │       ├── static/            # Frontend (index.html, style.css, app.js)
│   │       └── application.properties
│   └── test/                      # Testes unitários (EmployeeServiceTest, LeaveRequestServiceTest)
├── Dockerfile                     # Build Multi-Stage (Maven JDK 17 -> JRE 17)
├── docker-compose.yml             # Orquestração da aplicação com variáveis de ambiente
└── .env.example                   # Modelo de variáveis de ambiente
```

---

## Como Executar o Projeto

### 1. Preparar o Banco de Dados Oracle
Conecte-se à sua instância Oracle (SQL Developer, DBeaver ou SQL*Plus) e execute o script completo:
* `sql/schema.sql` *(cria sequences, tabelas, dados iniciais, procedure `give_dept_raise` e trigger `trg_audit_salary`)*.

### 2. Executar via Docker (Recomendado)
1. Copie o arquivo `.env.example` para `.env` na raiz do projeto e preencha com as credenciais do seu Oracle:
   ```env
   DB_URL=jdbc:oracle:thin:@//host.docker.internal:1521/XEPDB1
   DB_USER=seu_usuario
   DB_PASSWORD=sua_senha
   JWT_SECRET=sua_chave_secreta_com_pelo_menos_32_caracteres
   ```
2. Suba o container:
   ```bash
   docker compose up --build
   ```
3. Acesse no navegador: `http://localhost:8080`

### 3. Executar Localmente via IntelliJ / Maven
1. Crie o arquivo `src/main/resources/application-local.properties` (ignorado pelo Git):
   ```properties
   spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/XEPDB1
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
   spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
   jwt.secret=sua_chave_secreta_com_pelo_menos_32_caracteres
   jwt.expiration-ms=7200000
   ```
2. Execute a classe `NewProjectApplication` pela IDE ou rode `./mvnw spring-boot:run`.
3. Para rodar a suíte de testes unitários:
   ```bash
   ./mvnw test
   ```

---

## Credenciais Padrão para Teste (Criadas pelo `DataSeeder`)

| Usuário | Senha | Perfil | Permissões |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ROLE_ADMIN` | Acesso total (CRUD de funcionários, reajuste salarial PL/SQL, aprovar/rejeitar férias) |
| `user` | `user123` | `ROLE_USER` | Consulta de painéis/listas e abertura de solicitações de férias |

---

## Principais Endpoints da API REST

| Método | Rota | Permissão | Descrição |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Público | Autentica usuário e retorna o token JWT |
| `GET` | `/api/departments` | Autenticado | Lista todos os departamentos |
| `GET` | `/api/departments/stats` | Autenticado | Estatísticas de quadro e média salarial (`LEFT JOIN` + `NVL`) |
| `POST` | `/api/departments/{id}/raise` | `ADMIN` | Aplica reajuste percentual via Stored Procedure PL/SQL |
| `GET` | `/api/employees` | Autenticado | Lista paginada com filtro por `deptId` e `search` (`Pageable`) |
| `GET` | `/api/employees/{id}` | Autenticado | Busca funcionário por ID |
| `GET` | `/api/employees/{id}/salary-history` | Autenticado | Histórico de alterações salariais gravado pela Trigger Oracle |
| `POST` | `/api/employees` | `ADMIN` | Cadastra novo funcionário (`@Valid`) |
| `PUT` | `/api/employees/{id}` | `ADMIN` | Atualiza dados do funcionário |
| `DELETE` | `/api/employees/{id}` | `ADMIN` | Remove funcionário (`204 No Content`) |
| `GET` | `/api/leaves` | Autenticado | Lista paginada de solicitações de férias (filtro opcional `status`) |
| `POST` | `/api/leaves` | `USER` / `ADMIN` | Registra nova solicitação de férias com status `PENDING` |
| `PATCH` | `/api/leaves/{id}/status` | `ADMIN` | Aprova (`APPROVED`) ou rejeita (`REJECTED`) uma solicitação pendente |
