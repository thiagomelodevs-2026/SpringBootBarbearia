# Barbearia

Aplicação de barbearia com páginas Thymeleaf e APIs REST para recrutamento. O fluxo “Trabalhe conosco” usa vagas, empresas, pessoas e candidaturas persistidas no banco; a mesma aplicação mantém cadastro de clientes, barbeiros, serviços e agendamentos.

## Requisitos

- Java 21 ou superior
- Maven Wrapper incluído no repositório
- PostgreSQL/Supabase para a execução de entrega

## Executar com banco novo do Supabase

1. Copie `.env.example` para `.env`.
2. Preencha `DB_URL`, `DB_USER` e `DB_PASSWORD` com os dados do Supabase em **Connect → Session pooler**. Use uma URL JDBC com `sslmode=require`.
3. Configure `ADMIN_USERNAME` e `ADMIN_PASSWORD_HASH` se for usar o painel web. O hash deve ser BCrypt.
4. Inicie a aplicação na raiz do projeto:

```bash
./mvnw spring-boot:run
```

No Windows PowerShell, use:

```powershell
.\mvnw.cmd spring-boot:run
```

O perfil padrão lê o `.env`, executa `db/schema.sql` e `db/schema-postgresql.sql` automaticamente e valida os mapeamentos JPA. Não execute SQL manualmente. Na primeira inicialização, são criados a empresa “Barbearia”, uma vaga inicial de barbeiro e o catálogo de serviços. O `.env` contém credenciais e não deve ser enviado ao Git; o `.env.example` deve permanecer versionado.

Para executar a sequência de requisições da correção, deixe a aplicação rodando e abra `requisicoes.http` no IntelliJ IDEA com o plugin HTTP Client. As requisições estão ordenadas; os identificadores são capturados das respostas anteriores. Os endpoints de recrutamento não exigem login nem token.

Para testes locais sem Supabase:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

## API de recrutamento

Os endpoints de recrutamento aceitam e retornam JSON. Erros de validação retornam `400`, registros ausentes `404` e conflitos com dados relacionados `409`.

| Recurso | Rotas |
|---|---|
| Empresas | `GET/POST /empresas`, `GET/PUT/DELETE /empresas/{id}`, `GET /empresas/slug/{slug}` |
| Vagas | `GET/POST /vagas`, `GET/PUT/DELETE /vagas/{id}` |
| Pessoas | `GET/POST /pessoas`, `GET/PUT/DELETE /pessoas/{id}` |
| Candidaturas | `GET/POST /candidaturas`, `GET/PUT/DELETE /candidaturas/{id}`, `POST /candidaturas/lote` |

Uma vaga pertence a uma empresa e pode listar tecnologias. Uma candidatura referencia uma pessoa e uma vaga. A empresa `barbearia` é criada automaticamente se ainda não existir.

### Paginação, busca e estatísticas

- `GET /vagas?page=1&size=5&sort=titulo,asc`: página começa em 1; tamanho permitido de 1 a 50. Ordenações aceitas: `id`, `titulo`, `area`, `senioridade` e `local`.
- `GET /vagas?q=barbeiro`: pesquisa por título, descrição ou área.
- `GET /vagas/busca?q=barbeiro&page=1&size=5`: rota explícita de busca.
- `GET /vagas/estatisticas`: total de vagas, vagas para iniciantes e contagem agrupada por empresa. Os totais são consultados no banco.

### Exemplos de payload

`POST /empresas`:

```json
{
  "nome": "Barbearia Centro",
  "slug": "barbearia-centro",
  "descricao": "Unidade central da barbearia."
}
```

`POST /vagas`:

```json
{
  "titulo": "Barbeiro",
  "descricao": "Atendimento e serviços de barbearia.",
  "area": "Barbearia",
  "senioridade": "JUNIOR",
  "local": "São Paulo - SP",
  "aceitaIniciante": true,
  "empresaId": 1,
  "tecnologias": ["Corte", "Barba"]
}
```

`POST /pessoas`:

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "telefone": "11999990000",
  "resumo": "Profissional com experiência em atendimento."
}
```

`POST /candidaturas`:

```json
{
  "pessoaId": 1,
  "vagaId": 1,
  "mensagem": "Tenho interesse na vaga.",
  "status": "RECEBIDA"
}
```

`POST /candidaturas/lote` recebe uma lista de 1 a 100 pessoas candidatas. Pessoa e candidatura são persistidas na mesma transação; se qualquer item for inválido ou conflitar, o lote inteiro é revertido:

```json
[
  {
    "nome": "Ana Silva",
    "email": "ana@example.com",
    "telefone": "11999990000",
    "resumo": "Profissional de atendimento.",
    "vagaId": 1,
    "mensagem": "Tenho interesse."
  }
]
```

## Modelo de dados

- **Empresa:** organiza as oportunidades; a empresa padrão da aplicação é a Barbearia.
- **Vaga:** pertence a uma empresa e mantém suas tecnologias em tabela relacionada.
- **Pessoa:** representa quem se candidata, com e-mail único.
- **Candidatura:** associa uma pessoa a uma vaga, guarda mensagem, status e data de envio.
- **Barbeiro, Cliente, Serviço e Agendamento:** mantêm os fluxos do sistema de barbearia.

O formulário “Trabalhe conosco” lista as vagas cadastradas e cria/identifica a pessoa candidata antes de registrar a candidatura. A API e o formulário usam as mesmas tabelas.

## Equipe e frentes

- Thiago Melo — páginas e integração da barbearia; empresa.
- Sérgio Henry — back-end; busca, paginação e estatísticas de vagas.
- Patrícia Oliveira — vagas e oportunidades de trabalho.
- Kaue Apolinario — pessoas, candidaturas e fluxos de usuários.

## Mudanças de contrato desta etapa

- A entidade `Candidatura` agora referencia `Pessoa` e `Vaga`. As candidaturas antigas mantêm nome, e-mail e mensagem para compatibilidade; novos envios devem informar os identificadores relacionados ou usar o endpoint de lote.
- `GET /vagas` retorna uma página JSON com metadados de paginação; a numeração pública começa em 1.
- Os endpoints REST de recrutamento são independentes da sessão da interface e não exigem CSRF/token.
- A criação da empresa e dos serviços padrão é automática; não é necessário popular o banco manualmente.
