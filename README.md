# Sistema de Chamados IFRN

API REST para gerenciamento de chamados de suporte técnico, desenvolvida como projeto acadêmico da disciplina de **Desenvolvimento de Sistemas Corporativos (DSC)**, do curso de Análise e Desenvolvimento de Sistemas do Instituto Federal do Rio Grande do Norte (IFRN).

## Tecnologias utilizadas

- Java 21
- Spring Boot 4.1.1
- Spring Web
- Spring Security
- Spring Data JPA
- Hibernate
- Bean Validation
- PostgreSQL 17
- Flyway
- MapStruct
- JWT (JSON Web Token)
- Maven
- Docker e Docker Compose

## Funcionalidades

- Cadastro e autenticação de usuários.
- Autenticação com JWT.
- Controle de acesso por perfil.
- Gerenciamento de setores.
- Gerenciamento de categorias vinculadas a setores.
- Cadastro, edição e desativação de técnicos.
- Abertura e acompanhamento de chamados.
- Atribuição de chamados aos técnicos.
- Registro de interações.
- Resolução e cancelamento de chamados.
- Consulta de chamados com filtros e paginação.
- Tratamento global de erros e validação de dados.

## Perfis de acesso

O sistema possui três perfis:

| Perfil | Permissões |
|---|---|
| ADMIN | Gerenciar setores, categorias e técnicos; consultar todos os chamados. |
| SOLICITANTE | Abrir chamados, consultar os próprios, interagir e cancelar chamados abertos. |
| TECNICO | Consultar chamados do próprio setor, assumir, interagir e resolver chamados atribuídos a ele. |

### Regras de negócio

- Todo cadastro público cria um usuário do tipo `SOLICITANTE`.
- Apenas o ADMIN pode cadastrar, editar e desativar técnicos.
- Todo técnico deve estar associado a um setor.
- Um técnico só pode consultar e assumir chamados de seu próprio setor.
- Um chamado só pode ser assumido quando estiver com status `ABERTO`.
- Ao assumir um chamado, seu status passa para `EM_ATENDIMENTO`.
- Somente o técnico atribuído pode resolver o chamado.
- A resolução exige o preenchimento da solução.
- O solicitante só pode cancelar seus próprios chamados quando estiverem `ABERTO`.
- Chamados `RESOLVIDO` ou `CANCELADO` não aceitam novas interações.

## Autenticação e segurança

A API utiliza Spring Security e JWT para autenticação e autorização.

O fluxo de autenticação funciona da seguinte maneira:

1. O usuário realiza o cadastro ou efetua login.
2. A API valida os dados informados.
3. Em caso de sucesso, retorna um token JWT.
4. O cliente utiliza o token nas requisições protegidas.
5. O filtro JWT valida o token e identifica o usuário autenticado.
6. O Spring Security verifica se o perfil possui autorização para acessar o recurso.

As rotas `/auth/registrar` e `/auth/login` são públicas. Todas as demais rotas exigem autenticação.

O token possui:
- E-mail do usuário como identificador (`subject`).
- Perfil do usuário (`perfil`).
- Data de emissão.
- Data de expiração.

### Respostas de segurança

| Código HTTP | Significado |
|---|---|
| 401 | Usuário não autenticado ou token inválido. |
| 403 | Usuário autenticado, mas sem permissão para acessar o recurso. |

## Endpoints da API

**URL base:** `http://localhost:8080`

### Autenticação — `/auth`

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/auth/registrar` | Público |
| POST | `/auth/login` | Público |

O cadastro público cria sempre um usuário `SOLICITANTE`.

### Setores — `/setores`

Todos os endpoints exigem o perfil `ADMIN`.

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/setores` | ADMIN |
| GET | `/setores` | ADMIN |
| GET | `/setores/{id}` | ADMIN |
| PUT | `/setores/{id}` | ADMIN |
| DELETE | `/setores/{id}` | ADMIN |

### Categorias — `/categorias`

Todos os endpoints exigem o perfil `ADMIN`.

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/categorias` | ADMIN |
| GET | `/categorias` | ADMIN |
| GET | `/categorias/{id}` | ADMIN |
| PUT | `/categorias/{id}` | ADMIN |
| DELETE | `/categorias/{id}` | ADMIN |

As categorias são vinculadas a um setor.

### Usuários — `/usuarios`

Todos os endpoints exigem o perfil `ADMIN`.

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/usuarios` | ADMIN |
| GET | `/usuarios` | ADMIN |
| GET | `/usuarios/{id}` | ADMIN |
| PUT | `/usuarios/{id}` | ADMIN |
| PATCH | `/usuarios/{id}/desativar` | ADMIN |

O cadastro e a edição por esse módulo permitem apenas usuários do tipo `TECNICO`.

### Chamados — `/chamados`

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/chamados` | SOLICITANTE |
| GET | `/chamados` | ADMIN, SOLICITANTE, TECNICO |
| GET | `/chamados/{id}` | ADMIN, SOLICITANTE, TECNICO |
| PATCH | `/chamados/{id}/assumir` | TECNICO |
| PATCH | `/chamados/{id}/resolver` | TECNICO |
| PATCH | `/chamados/{id}/cancelar` | SOLICITANTE |
| POST | `/chamados/{id}/interacoes` | SOLICITANTE, TECNICO |
| GET | `/chamados/{id}/interacoes` | ADMIN, SOLICITANTE, TECNICO |

As permissões também são verificadas pelas regras de negócio:
- O solicitante só consulta seus próprios chamados.
- O técnico só consulta chamados de seu setor.
- O técnico só pode resolver um chamado que esteja atribuído a ele.
- Para registrar uma interação, o usuário deve ser o solicitante do chamado ou o técnico atribuído.
- O ADMIN pode consultar todos os chamados e suas interações.

### Filtros de chamados

O endpoint `GET /chamados` permite filtrar os resultados pelos seguintes parâmetros:

| Parâmetro | Descrição |
|---|---|
| `status` | Filtra pelo status do chamado. |
| `prioridade` | Filtra pela prioridade. |
| `setorId` | Filtra pelo setor. |
| `categoriaId` | Filtra pela categoria. |
| `solicitanteId` | Filtra pelo solicitante. |
| `tecnicoId` | Filtra pelo técnico atribuído. |
| `dataInicio` | Data e hora inicial de abertura. |
| `dataFim` | Data e hora final de abertura. |
| `page` | Número da página. |
| `size` | Quantidade de registros por página. |

Exemplo:

`GET /chamados?status=ABERTO&prioridade=MEDIA&page=0&size=10`

As datas devem utilizar o formato ISO 8601, por exemplo:

`GET /chamados?dataInicio=2026-12-01T00:00:00&dataFim=2026-12-13T23:59:59`

A paginação utiliza a numeração de páginas iniciada em zero.

## Como executar o projeto

### Pré-requisitos

- Java 21
- Docker
- Docker Compose

### Configuração das variáveis de ambiente

Antes de iniciar os containers, configure as variáveis necessárias no terminal.

Exemplo no PowerShell:

```powershell
$env:DB_PASSWORD = "chamados_dev"
$env:JWT_SECRET = "SUA_CHAVE_BASE64"
$env:ADMIN_PASSWORD = "SUA_SENHA_ADMIN"
```

A variável `JWT_SECRET` deve conter uma chave codificada em Base64 adequada para assinatura JWT.

Variáveis opcionais:

```powershell
$env:ADMIN_EMAIL = "admin@ifrn.edu.br"
$env:ADMIN_MATRICULA = "2026000"
$env:ADMIN_RESET_PASSWORD = "false"
$env:JWT_EXPIRATION_MS = "86400000"
```

Valores padrão do administrador:
- E-mail: `admin@ifrn.edu.br`
- Matrícula: `2026000`
- Nome: `Administrador do Sistema`

A senha do administrador é definida por `ADMIN_PASSWORD` e não possui um valor padrão no projeto.

**Importante:** o administrador é criado automaticamente quando ainda não existe um ADMIN no banco de dados. Se já existir, a inicialização não altera sua senha. Para solicitar a redefinição durante a inicialização, existe a variável `ADMIN_RESET_PASSWORD`, que deve ser utilizada conscientemente.

### Executando com Docker Compose

Na raiz do projeto, execute:

```powershell
docker compose up --build -d
```

Para verificar os containers:

```powershell
docker compose ps
```

Para acompanhar os logs:

```powershell
docker compose logs -f api
```

Para parar os containers:

```powershell
docker compose down
```

A API estará disponível em:

`http://localhost:8080`

O PostgreSQL estará disponível na porta `5433` da máquina hospedeira.

## Exemplo de autenticação e utilização do JWT

### 1. Realizar login

**Requisição:**

`POST http://localhost:8080/auth/login`

Corpo JSON:

```json
{
  "email": "admin@ifrn.edu.br",
  "senha": "SUA_SENHA_ADMIN"
}
```

**Resposta esperada:**

```json
{
  "token": "TOKEN_JWT",
  "tipo": "Bearer",
  "nome": "Administrador do Sistema",
  "email": "admin@ifrn.edu.br",
  "perfil": "ADMIN"
}
```

O valor da senha deve ser o mesmo configurado para o administrador no banco de dados.

### 2. Armazenar o token

Após o login, copie o valor retornado no campo `token`.

No PowerShell:

```powershell
$token = "COLE_SEU_TOKEN_AQUI"
```

### 3. Utilizar o token em uma rota protegida

Monte o cabeçalho de autenticação:

```powershell
$headers = @{
    Authorization = "Bearer $token"
}
```

Exemplo de consulta de setores:

```powershell
Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/setores" `
    -Headers $headers
```

O token deve ser enviado no cabeçalho `Authorization` em todas as requisições protegidas.

## Estrutura do projeto

A aplicação utiliza arquitetura em camadas:

- `controler`: controladores REST responsáveis pelos endpoints.
- `service`: regras de negócio.
- `repository`: acesso ao banco de dados.
- `model`: entidades e enums.
- `dto`: objetos de transferência de dados.
- `mapper`: conversão entre entidades e DTOs.
- `security`: autenticação e autorização JWT.
- `exception`: tratamento de exceções.

Os controladores recebem DTOs nas requisições e retornam DTOs nas respostas. As conversões são realizadas com MapStruct.

## Banco de dados

O projeto utiliza PostgreSQL para persistência dos dados.

As alterações do esquema do banco são controladas pelo Flyway, permitindo versionamento e execução das migrations durante a inicialização da aplicação.

O Hibernate utiliza a configuração `ddl-auto=validate`, validando o mapeamento das entidades sem criar ou alterar automaticamente a estrutura do banco.

## Testes

Para executar os testes e verificar a compilação do projeto:

```powershell
.\mvnw.cmd clean verify
```

## Observações

- Não compartilhe senhas, tokens JWT ou chaves secretas no repositório.
- Configure as variáveis de ambiente antes de executar a aplicação.
- Não utilize credenciais de desenvolvimento em ambientes de produção.
- A API utiliza autenticação stateless, sem sessão HTTP.
