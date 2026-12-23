# Certiflow

Certiflow é uma API REST para gerenciamento de cursos e matrículas. O projeto oferece autenticação com JWT, controle de acesso por perfis, gerenciamento de cursos e inscrições de estudantes.

## Funcionalidades

- Cadastro, autenticação e atualização de tokens de usuários.
- Perfis `ROLE_STUDENT`, `ROLE_INSTRUCTOR` e `ROLE_ADMIN`.
- Promoção de usuários para instrutor por administradores.
- Criação, consulta, edição, ativação e exclusão de cursos.
- Pesquisa e paginação de cursos por nome e categoria.
- Matrícula de estudantes em cursos ativos.
- Consulta de matrículas pelo proprietário.
- Documentação interativa com Swagger/OpenAPI.

## Tecnologias

- Java 17
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA
- Spring Security
- PostgreSQL 18
- Auth0 Java JWT
- SpringDoc OpenAPI
- Lombok
- Maven
- Docker Compose

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/io/github/guilhermemessias/certiflow/
│   │   ├── exceptions/       # Exceções e tratamento HTTP
│   │   ├── modules/
│   │   │   ├── user/         # Usuários e autenticação
│   │   │   ├── Instructor/   # Promoção de instrutores
│   │   │   ├── course/       # Cursos
│   │   │   └── enrollment/   # Matrículas
│   │   └── security/         # JWT e configuração de segurança
│   └── resources/
│       └── application.properties
└── test/                     # Testes unitários e de integração
```

## Pré-requisitos

- Java 17
- Docker e Docker Compose
- Git

## Executando o projeto

### 1. Clonar o repositório

```bash
git clone https://github.com/guilherme-messias/certiflow.git
cd certiflow
```

### 2. Iniciar o PostgreSQL

```bash
docker compose up -d
```

O banco ficará disponível em `localhost:5432` com os seguintes dados locais:

| Configuração | Valor |
|---|---|
| Banco | `certiflow` |
| Usuário | `admin` |
| Senha | `password` |

### 3. Executar a API

Windows:

```bat
mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Por padrão, a aplicação será iniciada em `http://localhost:8080`.

## Configuração

As configurações de banco e JWT estão em `src/main/resources/application.properties`. Para uso fora de um ambiente local, recomenda-se externalizar `spring.datasource.*` e `jwt.secret` por variáveis de ambiente ou um gerenciador de configuração.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/certiflow
spring.datasource.username=admin
spring.datasource.password=password

jwt.secret=<secret-de-ao-menos-32-caracteres>
```

## Documentação da API

Com a aplicação em execução, acesse:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints

### Autenticação

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/auth/register` | Público | Cadastra um usuário estudante |
| `POST` | `/auth/login` | Público | Autentica e gera os tokens JWT |
| `POST` | `/auth/refresh` | Público | Renova o access token |

Exemplo de cadastro:

```json
{
  "name": "Maria Silva",
  "email": "maria@example.com",
  "password": "Senha@123"
}
```

As senhas devem ter entre 8 e 64 caracteres e conter letras maiúsculas, minúsculas, número e caractere especial.

### Cursos

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/cursos` | Admin ou instrutor | Cria um curso |
| `GET` | `/cursos/{id}` | Admin ou instrutor | Consulta um curso por ID |
| `GET` | `/cursos` | Público | Lista cursos, com filtros e paginação |
| `PATCH` | `/cursos/{id}` | Dono ou admin | Atualiza nome, categoria ou instrutor |
| `PATCH` | `/cursos/{id}/active` | Admin | Ativa ou desativa um curso |
| `DELETE` | `/cursos/{id}` | Admin | Remove um curso |

Filtros disponíveis em `GET /cursos`:

- `name`: busca parcial pelo nome.
- `category`: filtro exato por categoria.
- `page`: número da página, começando em `0`.
- `size`: quantidade de itens por página.
- `sort`: campo e direção, por exemplo `sort=name,asc`.

Usuários não autenticados e estudantes recebem apenas cursos ativos. Administradores e instrutores podem listar cursos ativos e inativos.

Exemplo de criação:

```json
{
  "name": "Spring Boot na Prática",
  "category": "Backend",
  "instructorId": "00000000-0000-0000-0000-000000000000"
}
```

### Matrículas

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/cursos/{id}/matricular` | Estudante | Matricula o usuário autenticado no curso |
| `GET` | `/matriculas/{id}` | Estudante | Consulta uma matrícula própria |

Um estudante não pode se matricular duas vezes no mesmo curso.

### Instrutores

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/instrutores/promover` | Admin | Promove um usuário a instrutor |

```json
{
  "userId": "00000000-0000-0000-0000-000000000000"
}
```

## Autenticação Bearer

Envie o access token retornado pelo login ou refresh em todas as rotas protegidas:

```http
Authorization: Bearer <access-token>
```

No Swagger UI, use o botão **Authorize** e informe o token no esquema `bearer-key`.

## Testes

Execute toda a suíte de testes com:

```bash
./mvnw test
```

No Windows:

```bat
mvnw.cmd test
```
