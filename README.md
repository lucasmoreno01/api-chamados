# API de chamados — Trabalho 02

API REST para gerenciar chamados de suporte técnico. Esta versão continua o Trabalho 01 e acrescenta persistência com PostgreSQL, Spring Data JPA, DTOs, atualização e exclusão.

## Como executar no macOS ou Linux

O projeto usa Java 17, Spring Boot e Maven Wrapper. Instale e abra o Docker Desktop. Na raiz do projeto, copie o exemplo de configuração:

```bash
cp .env.example .env
```

Edite `.env` e troque `DB_PASSWORD` por uma senha local sua. Depois suba o PostgreSQL:

```bash
docker compose up -d postgres
docker compose ps
```

Espere o serviço `postgres` aparecer como `healthy`. Em seguida, carregue a senha no terminal e inicie a API:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

Quando aparecer `Started ChamadosApplication`, acesse `http://localhost:8080`. Para parar a API, pressione `Ctrl+C`. Para parar o banco sem apagar os dados, execute `docker compose down`. O volume `chamados_db_data` conserva os registros.

### Windows PowerShell

Na raiz do projeto:

```powershell
Copy-Item .env.example .env
```

Edite o arquivo `.env` e defina `DB_PASSWORD` com uma senha local. Em seguida:

```powershell
docker compose up -d postgres
docker compose exec postgres pg_isready -U postgres -d chamados_db
$env:DB_PASSWORD = ((Get-Content .env | Where-Object { $_ -match '^DB_PASSWORD=' } | Select-Object -First 1) -split '=', 2)[1]
.\mvnw.cmd spring-boot:run
```

O Compose lê `.env`. A variável `$env:DB_PASSWORD` passa a mesma senha para o Spring Boot no terminal atual.

Com PostgreSQL próprio, crie o banco `chamados_db` na porta 5432 e configure `DB_PASSWORD` no terminal. Opcionalmente, defina `SPRING_DATASOURCE_URL` e `SPRING_DATASOURCE_USERNAME` para usar outro endereço ou usuário.

## Endpoints

| Método e rota | Resultado |
| --- | --- |
| `GET /chamados` | `200` com todos os chamados |
| `GET /chamados/1` | `200` com o chamado ou `404` |
| `GET /chamados/setor?nome=financeiro` | `200` com os chamados do setor |
| `GET /chamados/prioridade?nivel=alta` | `200` com os chamados daquela prioridade ou `400` para nível inválido |
| `GET /chamados/busca?texto=impressora` | `200` com os chamados que contêm o trecho no título |
| `GET /chamados/criticos` | `200` com os chamados de prioridade `ALTA` ainda não resolvidos |
| `GET /chamados/resumo` | `200` com `aberto`, `em_andamento`, `resolvido` e `total` |
| `POST /chamados` | `201` com o chamado criado e o cabeçalho `Location` |
| `PUT /chamados/1` | `200` com o chamado atualizado ou `404` |
| `DELETE /chamados/1` | `204` sem corpo ou `404` |

Os filtros de setor, prioridade e título ignoram maiúsculas e minúsculas. Filtros válidos sem correspondência retornam `[]`.

Envie `Content-Type: application/json` no POST e no PUT. Ambos recebem `titulo`, `solicitante`, `setor` e `prioridade` (`BAIXA`, `MEDIA` ou `ALTA`). O POST usa `ABERTO` por padrão, como no Trabalho 01. No PUT, informe também `status` (`ABERTO`, `EM_ANDAMENTO` ou `RESOLVIDO`). O ID vem do banco no POST e da URL no PUT.

## Análise técnica

No Trabalho 01, o controller consultava e alterava uma `ArrayList` carregada no processo Java. No Trabalho 02, o `TicketsController` direciona as requisições ao `TicketRepository`, que estende `JpaRepository`. O Spring Data JPA executa operações como `findById` e `save` e deriva consultas a partir de métodos como `findBySetorIgnoreCase` e `findByTituloContainingIgnoreCase`. O resumo usa uma consulta agrupada em vez de carregar todos os registros.

A entidade `Ticket` mapeia a tabela no PostgreSQL. O banco gera o ID, e prioridade e status são gravados pelos nomes dos valores. O Hibernate atualiza o esquema com `ddl-auto=update`. Na inicialização, o `TicketDataInitializer` insere dez chamados fictícios se a tabela estiver vazia. Após reiniciar com a tabela preenchida, a API consulta os registros já gravados no PostgreSQL.

A entidade representa os dados persistidos. O DTO `TicketRequest` define os campos que o cliente pode enviar. O DTO `TicketResponse` determina os campos públicos do JSON. O Spring MVC encaminha a requisição para o método do controller, e o Jackson converte entre os DTOs e JSON.

O PUT busca o registro pelo ID, altera os campos dentro de uma transação e mantém o ID original. O DELETE executa a remoção no banco e verifica quantos registros foram afetados. Se o ID não existir, ambos retornam `404`.

## Versões do trabalho no Git

O Trabalho 01 está identificado pela tag `trabalho-01-final`. A versão final do Trabalho 02 está na branch `feat/trabalho-02` e recebe a tag `trabalho-02-final`. O histórico de commits e a comparação entre as tags permitem consultar as alterações feitas.

Para listar os commits do Trabalho 02:

```bash
git log --oneline trabalho-01-final..trabalho-02-final
```

Para ver o resumo ou o diff completo entre as versões:

```bash
git diff --stat trabalho-01-final..trabalho-02-final
git diff trabalho-01-final..trabalho-02-final
```

## Testes e evidências

Para testar a API, importe a coleção existente abaixo no Postman. A variável `baseUrl` aponta para `http://localhost:8080`. Na pasta **Fluxo CRUD**, execute as requisições na ordem indicada; o POST salva o ID para as chamadas seguintes.

- Coleção Postman: [API_chamados.postman_collection.json](API_chamados.postman_collection.json)
- PDF de evidências: [evidencias_dos_testes.pdf](evidencias_dos_testes.pdf)
