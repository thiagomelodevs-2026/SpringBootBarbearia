# Barbearia

Aplicação web para uma barbearia, desenvolvida com Java 21, Spring Boot, Thymeleaf e Bootstrap. Inclui cadastro e autenticação de clientes, agendamentos persistidos, consulta/cancelamento/remarcação, painel administrativo e API REST de barbeiros.

## Requisitos

- Java 21 ou superior
- Não é necessário instalar o Maven: o projeto inclui Maven Wrapper

## Como executar no Windows

Abra o PowerShell na raiz do projeto e execute com o perfil local:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Quando a aplicação iniciar, acesse <http://localhost:8080>. O perfil local cria um banco H2 persistente em `data/barbearia.mv.db`. Para encerrar, pressione `Ctrl+C` no terminal.

Para executar os testes:

```powershell
.\mvnw.cmd test
```

## Páginas

| Endereço | Página |
| --- | --- |
| `/` ou `/agendar` | Página inicial |
| `/cadastro` | Cadastro de cliente |
| `/cliente/login` | Login de cliente |
| `/agendamento` | Formulário de agendamento |
| `/servicos` | Serviços da barbearia |
| `/equipe` | Equipe (barbeiros cadastrados) |
| `/trabalhe-conosco` | Trabalhe conosco |
| `/admin/login` | Login da administração |
| `/admin/painel-agenda` ou `/admin/painel` | Painel da agenda |
| `/cliente/status` | Consulta de status do agendamento |
| `/cliente/cancelar` | Cancelamento de agendamento |
| `/cliente/remarcar` | Remarcação de agendamento |

## API de barbeiros

A API base é `/api/barbeiros` e oferece operações para listar, consultar, criar, atualizar e excluir barbeiros.

| Método | Endereço | Ação |
| --- | --- | --- |
| `GET` | `/api/barbeiros` | Lista barbeiros |
| `GET` | `/api/barbeiros/{id}` | Consulta um barbeiro |
| `POST` | `/api/barbeiros` | Cria um barbeiro |
| `PUT` | `/api/barbeiros/{id}` | Atualiza um barbeiro |
| `DELETE` | `/api/barbeiros/{id}` | Exclui um barbeiro |

Exemplo de corpo para `POST` e `PUT`:

```json
{
  "nome": "João",
  "foto": "/images/joao.jpg",
  "senha": "<senha-inicial>"
}
```

O `POST` exige senha inicial com pelo menos oito caracteres; no `PUT`, deixe `senha` vazia para manter a senha atual. O backend armazena somente o hash BCrypt e as respostas nunca o incluem. A consulta pública retorna apenas identificador, nome e foto; mutações da API exigem sessão administrativa e CSRF.

## Banco de dados

- **Local:** o perfil `local` usa apenas o H2 em `data/barbearia.mv.db`; não precisa de Supabase nem lê o `.env`.
- **PostgreSQL/Supabase:** copie `.env.exemple` para `.env` na raiz e preencha `DB_URL`, `DB_USER` e `DB_PASSWORD` com os valores de **Connect → Session pooler**. Use uma URL JDBC (`jdbc:postgresql://...`) com `sslmode=require` e execute `.\mvnw.cmd spring-boot:run` sem ativar o perfil local. O pool do PostgreSQL fica limitado a três conexões.
- **Administração:** configure `ADMIN_USERNAME` e `ADMIN_PASSWORD_HASH` (com BCrypt) no `.env` para PostgreSQL, ou no ambiente do processo para o perfil local. Não há credenciais administrativas padrão. Não compartilhe o `.env`, que é ignorado pelo Git.

O Spring aplica `db/schema.sql` antes de o Hibernate validar as tabelas. No PostgreSQL também aplica `db/schema-postgresql.sql`, que ativa Row Level Security. O esquema inclui barbeiros, clientes, serviços, agendamentos, reservas de horário e candidaturas. Os três serviços do catálogo inicial continuam sendo cadastrados na primeira execução. Antes de usar um banco PostgreSQL existente, a equipe deve conferir seu esquema e os registros legados; a conexão real com Supabase não foi testada.

O perfil de testes (`test`) aplica o mesmo esquema base em H2 em memória, sem conectar ao Supabase nem expor credenciais reais. Os testes cobrem cadastro/login, agendamentos, conflito de horários, consulta e titularidade, cancelamento, candidaturas e proteção do painel e da API.

## Desenvolvedores

- Thiago Melo — front-end e back-end; responsável pela empresa
- Sergio Henry — back-end; busca e números de agendamento
- Patricia Oliveira — back-end e front-end; responsável por vagas
- Kaue Apolinario — back-end; pessoa e login
