# Baozi Store - API REST

Trabalho da disciplina de Desenvolvimento Web Back-End (UNINTER).

API simples para uma lojinha que vende pão chinês (baozi). Dá pra cadastrar clientes, produtos e pedidos, onde cada pedido é de um cliente comprando um produto em uma certa quantidade.

## Tecnologias

- Java 17
- Spring Boot 3.5 (Web + Data JPA)
- MySQL 8
- Maven
- Postman para os testes

## Estrutura

```
src/main/java/br/com/baozistore
 ├── model        -> Cliente, Produto, Pedido (entidades JPA)
 ├── repository   -> interfaces que estendem JpaRepository
 └── controller   -> endpoints REST
```

## Como rodar

### Pela IDE

1. Ter o MySQL rodando na porta 3306 (usuário `root` / senha `root`). Se a senha for outra, é só trocar no `src/main/resources/application.properties`.
   O banco `baozistore` é criado sozinho na primeira execução e as tabelas também (`ddl-auto=update`).
2. Rodar a classe `BaozistoreApplication` ou pelo terminal:
   ```
   ./mvnw spring-boot:run
   ```
   (no Windows: `mvnw.cmd spring-boot:run`)

### Pelo Docker

Sobe o MySQL e a API juntos, sem precisar instalar Java nem MySQL:
```
docker compose up -d --build
```
Para parar: `docker compose down`

A API fica em `http://localhost:8080`.

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| POST | /clientes | cadastra cliente |
| GET | /clientes | lista todos os clientes |
| GET | /clientes/{id} | busca cliente pelo id |
| PUT | /clientes/{id} | atualiza cliente |
| DELETE | /clientes/{id} | apaga cliente |
| POST | /produtos | cadastra produto |
| GET | /produtos | lista todos os produtos |
| GET | /produtos/{id} | busca produto pelo id |
| PUT | /produtos/{id} | atualiza produto |
| DELETE | /produtos/{id} | apaga produto |
| POST | /pedidos | registra pedido |
| GET | /pedidos | lista todos os pedidos |
| GET | /pedidos/{id} | busca pedido pelo id |
| PUT | /pedidos/{id} | atualiza pedido |
| DELETE | /pedidos/{id} | apaga pedido |

Obs: não deixei apagar cliente ou produto que já tem pedido (retorna 409), tem que apagar o pedido primeiro.

### Exemplos de JSON

Cliente:
```json
{ "nome": "Fulano1234567", "clienteDesde": "2026-03-10" }
```

Produto:
```json
{ "nome": "Baozi Tradicional", "preco": 6.50, "estoque": true }
```

Pedido:
```json
{ "cliente": { "id": 1 }, "produto": { "id": 1 }, "quantidade": 8 }
```

A coleção do Postman que usei nos testes está em `postman/BaoziStore.postman_collection.json`.
