# API de chamados — Trabalho 02

API REST para gerenciar chamados de suporte técnico. Esta versão continua o Trabalho 01 e acrescenta persistência com PostgreSQL, Spring Data JPA, DTOs, atualização e exclusão.

## Como executar

O projeto usa Java 17, Spring Boot e Maven Wrapper. Para subir o PostgreSQL 16, instale o Docker com Compose ou use uma instância PostgreSQL própria.

No PowerShell, na raiz do projeto:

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

O Compose lê `.env`. A variável `$env:DB_PASSWORD` passa a mesma senha para o Spring Boot no terminal atual. Aguarde `accepting connections` antes de iniciar a API. O endereço padrão é `http://localhost:8080`. Para parar a API, use `Ctrl+C`. O volume `chamados_db_data` conserva o banco entre execuções do container.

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

## Testes e evidências

O [relatório do Trabalho 02](docs/evidencias-trabalho-02.md) registra as requisições, os códigos HTTP, o JSON e a verificação após reiniciar a aplicação. O [PDF do Trabalho 01](evidencias_dos_testes.pdf) preserva as evidências da versão anterior.

Com o PostgreSQL ativo e `DB_PASSWORD` definido, execute `.\mvnw.cmd test` em um banco limpo de demonstração para rodar os testes automatizados.
