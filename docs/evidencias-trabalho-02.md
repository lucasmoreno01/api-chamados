# Evidências do Trabalho 02

Executado em 8 de dezembro de 2026 com Java 17, Spring Boot 4.1.2 e PostgreSQL 16.16. A API de teste escutou em `http://127.0.0.1:58080`. A suíte Maven passou com 5 testes, sem falhas.

Para reproduzir, siga o [README](../README.md) e use `http://localhost:8080` se executar a API na porta padrão. Para requisições com JSON, envie o cabeçalho `Content-Type: application/json`. Anote o ID devolvido pelo POST e use esse ID nas etapas seguintes. Após o cadastro, encerre e reinicie a API mantendo o mesmo banco.

## 1. Listagem inicial

`GET /chamados` → **HTTP 200**

Corpo da resposta

```json
[
  {"id":1,"titulo":"Computador não liga","solicitante":"Lucas","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"},
  {"id":2,"titulo":"Impressora sem conexão","solicitante":"Mariana","setor":"RH","prioridade":"MEDIA","status":"EM_ANDAMENTO"},
  {"id":3,"titulo":"Solicitação de acesso ao sistema","solicitante":"Pedro","setor":"Comercial","prioridade":"BAIXA","status":"RESOLVIDO"},
  {"id":4,"titulo":"Internet instável","solicitante":"Ana","setor":"TI","prioridade":"ALTA","status":"EM_ANDAMENTO"},
  {"id":5,"titulo":"Monitor com defeito","solicitante":"Carlos","setor":"Financeiro","prioridade":"MEDIA","status":"ABERTO"},
  {"id":6,"titulo":"Problema no login","solicitante":"Julia","setor":"RH","prioridade":"ALTA","status":"RESOLVIDO"},
  {"id":7,"titulo":"Instalação de software","solicitante":"Rafael","setor":"Comercial","prioridade":"BAIXA","status":"ABERTO"},
  {"id":8,"titulo":"Teclado não funciona","solicitante":"Beatriz","setor":"TI","prioridade":"MEDIA","status":"EM_ANDAMENTO"},
  {"id":9,"titulo":"Erro no sistema financeiro","solicitante":"Marcos","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"},
  {"id":10,"titulo":"Configuração de impressora","solicitante":"Fernanda","setor":"RH","prioridade":"BAIXA","status":"RESOLVIDO"}
]
```

O PostgreSQL retornou os dez chamados fictícios da carga inicial.

## 2. Consulta por ID

`GET /chamados/1` → **HTTP 200**

Corpo da resposta

```json
{
  "id": 1,
  "titulo": "Computador não liga",
  "solicitante": "Lucas",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

A API retornou os dados do chamado de ID 1.

## 3. Filtro por setor

`GET /chamados/setor?nome=FiNaNcEiRo` → **HTTP 200**

Corpo da resposta

```json
[
  {"id":1,"titulo":"Computador não liga","solicitante":"Lucas","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"},
  {"id":5,"titulo":"Monitor com defeito","solicitante":"Carlos","setor":"Financeiro","prioridade":"MEDIA","status":"ABERTO"},
  {"id":9,"titulo":"Erro no sistema financeiro","solicitante":"Marcos","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
]
```

A consulta encontrou três chamados do Financeiro com letras maiúsculas e minúsculas misturadas.

## 4. Filtro por prioridade

`GET /chamados/prioridade?nivel=alta` → **HTTP 200**

Corpo da resposta

```json
[
  {"id":1,"titulo":"Computador não liga","solicitante":"Lucas","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"},
  {"id":4,"titulo":"Internet instável","solicitante":"Ana","setor":"TI","prioridade":"ALTA","status":"EM_ANDAMENTO"},
  {"id":6,"titulo":"Problema no login","solicitante":"Julia","setor":"RH","prioridade":"ALTA","status":"RESOLVIDO"},
  {"id":9,"titulo":"Erro no sistema financeiro","solicitante":"Marcos","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
]
```

A consulta encontrou quatro chamados com prioridade `ALTA`, incluindo um resolvido.

## 5. Busca por título

`GET /chamados/busca?texto=IMPRESSORA` → **HTTP 200**

Corpo da resposta

```json
[
  {"id":2,"titulo":"Impressora sem conexão","solicitante":"Mariana","setor":"RH","prioridade":"MEDIA","status":"EM_ANDAMENTO"},
  {"id":10,"titulo":"Configuração de impressora","solicitante":"Fernanda","setor":"RH","prioridade":"BAIXA","status":"RESOLVIDO"}
]
```

Dois títulos contêm `impressora`. O uso de maiúsculas na requisição preservou as correspondências.

## 6. Chamados críticos

`GET /chamados/criticos` → **HTTP 200**

Corpo da resposta

```json
[
  {"id":1,"titulo":"Computador não liga","solicitante":"Lucas","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"},
  {"id":4,"titulo":"Internet instável","solicitante":"Ana","setor":"TI","prioridade":"ALTA","status":"EM_ANDAMENTO"},
  {"id":9,"titulo":"Erro no sistema financeiro","solicitante":"Marcos","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}
]
```

A consulta retornou três chamados de prioridade alta. O chamado 6 ficou fora por estar resolvido.

## 7. Resumo por status

`GET /chamados/resumo` → **HTTP 200**

Corpo da resposta

```json
{
  "aberto": 4,
  "em_andamento": 3,
  "resolvido": 3,
  "total": 10
}
```

O banco tinha quatro chamados abertos, três em andamento e três resolvidos.

## 8. Cadastro

`POST /chamados` → **HTTP 201**

Corpo da requisição

```json
{
  "titulo": "Falha no projetor",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "ALTA"
}
```

Corpo da resposta

```json
{
  "id": 11,
  "titulo": "Falha no projetor",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

O PostgreSQL gerou o ID 11. A API iniciou o chamado com status `ABERTO`.

## 9. Consulta após reiniciar a aplicação

`GET /chamados/11` → **HTTP 200**

Corpo da resposta

```json
{
  "id": 11,
  "titulo": "Falha no projetor",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```

A API foi encerrada e iniciada novamente. O processo mudou de PID `21440` para `10272`, com o mesmo PostgreSQL ativo. A nova instância devolveu o registro cadastrado antes do reinício.

## 10. Atualização

`PUT /chamados/11` → **HTTP 200**

Corpo da requisição

```json
{
  "titulo": "Projetor com imagem instavel",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

Corpo da resposta

```json
{
  "id": 11,
  "titulo": "Projetor com imagem instavel",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

O PUT atualizou o título, a prioridade e o status do registro existente e devolveu o mesmo ID.

## 11. Verificação da atualização

`GET /chamados/11` → **HTTP 200**

Corpo da resposta

```json
{
  "id": 11,
  "titulo": "Projetor com imagem instavel",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

Uma consulta separada confirmou que as alterações estavam gravadas.

## 12. Resumo após a atualização

`GET /chamados/resumo` → **HTTP 200**

Corpo da resposta

```json
{
  "aberto": 4,
  "em_andamento": 4,
  "resolvido": 3,
  "total": 11
}
```

O total permaneceu em 11, confirmando que o PUT manteve a quantidade de registros.

## 13. Exclusão

`DELETE /chamados/11` → **HTTP 204**

A operação removeu o chamado do banco. A resposta HTTP 204 veio com o corpo vazio.

## 14. Consulta de ID excluído

`GET /chamados/11` → **HTTP 404**

Corpo da resposta

```json
{
  "timestamp": "2026-12-08T11:51:12.465Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/11"
}
```

A consulta confirmou que o registro foi removido.

## 15. Atualização de ID excluído

`PUT /chamados/11` → **HTTP 404**

Corpo da requisição

```json
{
  "titulo": "Projetor com imagem instavel",
  "solicitante": "Iago",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

Corpo da resposta

```json
{
  "timestamp": "2026-12-08T11:51:12.511Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/11"
}
```

A tentativa de atualizar o ID removido recebeu HTTP 404.

## 16. Exclusão de ID já removido

`DELETE /chamados/11` → **HTTP 404**

Corpo da resposta

```json
{
  "timestamp": "2026-12-08T11:51:12.546Z",
  "status": 404,
  "error": "Not Found",
  "path": "/chamados/11"
}
```

A segunda tentativa de excluir o mesmo ID recebeu HTTP 404.
