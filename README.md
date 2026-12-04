# Barbearia

Aplicação web para uma barbearia, desenvolvida com Java 21, Spring Boot, Thymeleaf e Bootstrap. Inclui cadastro e autenticação de clientes, agendamentos persistidos, consulta/cancelamento/remarcação, painel administrativo e API REST de barbeiros.

## Requisitos

- Java 21 ou superior
- Não é necessário instalar o Maven: o projeto inclui Maven Wrapper

## Como executar no Windows

Abra o PowerShell nesta pasta (`MyFirtsSpringBoot-main`) e execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Quando a aplicação iniciar, acesse <http://localhost:8080>. Para encerrar, pressione `Ctrl+C` no terminal.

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

A aplicação usa PostgreSQL, preparada para Supabase. Copie `.env.exemple` para `.env` na raiz do projeto e preencha os placeholders localmente. Para a conexão, use os valores de **Connect → Session pooler** do Supabase, uma URL JDBC (`jdbc:postgresql://...`) com `sslmode=require`, usuário e senha do banco. Para a conta administrativa configure também `ADMIN_USERNAME` e `ADMIN_PASSWORD_HASH` com um hash BCrypt da senha escolhida; não há credenciais administrativas padrão e a senha em texto puro não deve ser armazenada.

O `.env` é ignorado pelo Git e não deve ser compartilhado. O arquivo versionado `.env.exemple` contém somente placeholders. As tabelas são atualizadas pelo JPA; o pool permanece limitado a três conexões. O catálogo inicia com os três serviços que já eram apresentados na página estática e pode receber novos serviços pelo painel.

O perfil de testes (`test`) usa um banco H2 em memória, isolado do `.env` e do PostgreSQL:

```powershell
.\mvnw.cmd test
```

Os testes cobrem cadastro/login, agendamento e conflito de horário, consulta e titularidade, cancelamento, candidaturas, CSRF, painel e proteção da API. A conexão real com Supabase ainda não foi validada; nenhuma validação deve ser considerada concluída até o banco estar disponível.


## Desenvolvedores

- Thiago Melo — front-end e back-end; responsável pela empresa
- Sergio Henry — back-end; busca e números de agendamento
- Patricia Oliveira — back-end e front-end; responsável por vagas
- Kaue Apolinario — back-end; pessoa e login