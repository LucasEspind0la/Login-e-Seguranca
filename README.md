# Portão - Login e Segurança

Sistema de autenticação e gestão de contas feito com Java, Spring Boot e Angular.
A proposta é servir como login padrão para outros sistemas, com a segurança tratada desde o início.

> Projeto de estudos em desenvolvimento. Ainda não está preparado para produção.

## Funcionalidades

- Cadastro com verificação de e-mail
- Login com e-mail e senha
- Login com Google (OAuth2)
- Recuperação de senha por link de uso único
- Alteração de nome, senha e e-mail
- Painel administrativo: buscar, bloquear, desbloquear, alterar papel e reenviar verificação
- Papéis `USER` e `ADMIN`
- Verificação em duas etapas (TOTP): **em andamento**, pronta na API e ainda sem telas

## Segurança

| Proteção | Como funciona |
| --- | --- |
| Senhas | Hash com Argon2, mínimo de 12 caracteres |
| Access token | JWT RS256 de 15 minutos, mantido só em memória no frontend |
| Refresh token | Cookie HttpOnly e SameSite=Strict, válido por 7 dias, trocado a cada uso |
| Detecção de reuso | Um refresh token repetido derruba a sessão inteira |
| Força bruta | Conta bloqueada por 15 minutos após 5 tentativas erradas |
| Rate limiting | Limite por IP nas principais rotas de autenticação |
| Enumeração de contas | Cadastro, login e recuperação não revelam se o e-mail existe |
| Tokens no banco | Salvos apenas como hash SHA-256 |
| Troca de senha ou e-mail | Revoga as sessões e avisa por e-mail |
| Login social | Só vincula contas com e-mail confirmado pelo provedor |
| Segredo do 2FA | Cifrado com AES-256-GCM |

## Tecnologias

- **Backend:** Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA, Flyway
- **Frontend:** Angular 22, TypeScript, SCSS
- **Banco de dados:** PostgreSQL 17
- **Ambiente local:** Docker Compose e Mailpit

## Como rodar

### Pré-requisitos

- Java 21
- Node.js compatível com o Angular 22
- Docker com Docker Compose
- OpenSSL

### 1. Clonar e subir o banco e o Mailpit

```bash
git clone https://github.com/LucasEspind0la/Login-e-Seguranca.git
cd Login-e-Seguranca
docker compose up -d
```

### 2. Gerar as chaves do JWT

```bash
cd backend
mkdir -p keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.pem
openssl rsa -in keys/private.pem -pubout -out keys/public.pem
chmod 600 keys/private.pem
```

### 3. Criar o arquivo de segredos

Ainda dentro de `backend`:

```bash
cat > segredos.properties << EOF
GOOGLE_CLIENT_ID=seu-client-id
GOOGLE_CLIENT_SECRET=seu-client-secret
TOTP_CHAVE=$(openssl rand -base64 32)
EOF
```

As três variáveis são obrigatórias para a API iniciar. Com os valores de exemplo do Google, só o login com Google não funciona.

Para usá-lo, crie uma credencial OAuth no Google Cloud com esta URI de redirecionamento:

```text
http://localhost:4200/login/oauth2/code/google
```

A pasta `keys/` e o arquivo `segredos.properties` estão no `.gitignore` e não devem ser versionados.
Guarde a `TOTP_CHAVE`: sem ela, os segredos de 2FA já salvos não podem ser lidos.

### 4. Iniciar o backend

```bash
./mvnw spring-boot:run
```

As migrations do Flyway criam as tabelas automaticamente.

### 5. Iniciar o frontend

Em outro terminal, na raiz do projeto:

```bash
cd frontend
npm ci
npm start
```

### Endereços

| Serviço | Endereço |
| --- | --- |
| Frontend | http://localhost:4200 |
| API | http://localhost:8080 |
| Mailpit (e-mails de teste) | http://localhost:8025 |
| PostgreSQL | localhost:5434 |

## Primeiro acesso

Não há usuários pré-cadastrados. Crie uma conta em `/cadastro` e abra o link de confirmação no Mailpit.

Para tornar essa conta administradora:

```bash
docker exec -it portao-postgres psql -U portao -d portao \
  -c "UPDATE usuarios SET papel = 'ADMIN' WHERE email = 'seu-email@exemplo.com';"
```

Saia e entre de novo para o novo papel valer.

## Variáveis de ambiente

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `GOOGLE_CLIENT_ID` | obrigatória | Client ID do Google |
| `GOOGLE_CLIENT_SECRET` | obrigatória | Client secret do Google |
| `TOTP_CHAVE` | obrigatória | Chave de 32 bytes em Base64 |
| `DB_URL` | `jdbc:postgresql://localhost:5434/portao` | Endereço do banco |
| `DB_USER` | `portao` | Usuário do banco |
| `DB_PASSWORD` | `portao_dev` | Senha do banco, apenas para desenvolvimento |
| `MAIL_HOST` | `localhost` | Servidor SMTP |
| `MAIL_PORT` | `1025` | Porta SMTP |
| `APP_URL_FRONTEND` | `http://localhost:4200` | Endereço do frontend |
| `APP_EMAIL_REMETENTE` | `nao-responda@portao.local` | Remetente dos e-mails |
| `JWT_EMISSOR` | `http://localhost:8080` | Emissor do JWT |
| `JWT_CHAVE_PRIVADA` | `file:keys/private.pem` | Chave privada |
| `JWT_CHAVE_PUBLICA` | `file:keys/public.pem` | Chave pública |
| `COOKIE_SEGURO` | `false` | Use `true` em produção, com HTTPS |

## Endpoints

### Autenticação (públicos)

| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/api/auth/cadastro` | Criar conta |
| POST | `/api/auth/verificar-email` | Confirmar e-mail |
| POST | `/api/auth/login` | Entrar |
| POST | `/api/auth/2fa` | Concluir a segunda etapa |
| POST | `/api/auth/refresh` | Renovar a sessão |
| POST | `/api/auth/logout` | Sair |
| POST | `/api/auth/esqueci-senha` | Pedir link de redefinição |
| POST | `/api/auth/redefinir-senha` | Definir nova senha |
| POST | `/api/auth/confirmar-troca-email` | Confirmar novo e-mail |

### Conta (exige login)

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/api/usuarios/me` | Dados da conta |
| PUT | `/api/usuarios/me/nome` | Alterar nome |
| PUT | `/api/usuarios/me/senha` | Alterar senha |
| PUT | `/api/usuarios/me/email` | Solicitar troca de e-mail |
| GET | `/api/usuarios/me/2fa` | Situação do 2FA |
| POST | `/api/usuarios/me/2fa/iniciar` | Gerar segredo e QR code |
| POST | `/api/usuarios/me/2fa/confirmar` | Ativar o 2FA |
| POST | `/api/usuarios/me/2fa/codigos-recuperacao` | Gerar novos códigos |
| POST | `/api/usuarios/me/2fa/desativar` | Desativar o 2FA |

### Administração (exige `ADMIN`)

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/api/admin/usuarios` | Listar e buscar usuários |
| PUT | `/api/admin/usuarios/{id}/bloquear` | Bloquear |
| PUT | `/api/admin/usuarios/{id}/desbloquear` | Desbloquear |
| PUT | `/api/admin/usuarios/{id}/papel` | Alterar papel |
| POST | `/api/admin/usuarios/{id}/reenviar-verificacao` | Reenviar verificação |

## Estrutura

```text
.
├── backend/
│   └── src/main/
│       ├── java/com/estudo/login/
│       │   ├── admin/         # painel administrativo
│       │   ├── auth/          # cadastro, login e senha
│       │   ├── config/        # Spring Security, JWT e propriedades
│       │   ├── doisfatores/   # TOTP e códigos de recuperação
│       │   ├── email/         # envio de e-mails
│       │   ├── seguranca/     # rate limiting
│       │   ├── social/        # login com Google
│       │   ├── token/         # refresh tokens e links de uso único
│       │   └── usuario/       # conta e perfil
│       └── resources/db/migration/
├── frontend/
│   └── src/app/
└── docker-compose.yml
```

## Limitações conhecidas

- O 2FA ainda não tem telas. Uma conta que o ative pela API não consegue entrar com senha pelo frontend.
- O login com Google não pede o 2FA do Portão.
- O rate limiting fica em memória e atende apenas uma instância da API.
- A cobertura de testes automatizados ainda é mínima.

## Próximos passos

- [ ] Telas do 2FA no Angular
- [ ] Testes automatizados
- [ ] SSO/OIDC para integrar outros sistemas
- [ ] Preparação para produção

## Autor

Lucas Espindola - [GitHub](https://github.com/LucasEspind0la)
