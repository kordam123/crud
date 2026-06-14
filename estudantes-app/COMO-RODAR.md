# Como rodar o CRUD de Estudantes

## Pré-requisitos
- MySQL rodando em `localhost:3306` com o banco `estudantes_db` criado:
  ```sql
  CREATE DATABASE IF NOT EXISTS estudantes_db;
  ```
- WildFly nesta pasta (`crud/`).

## Passo 1 — Baixar o driver MySQL
```bash
mvn dependency:get -Dartifact=com.mysql:mysql-connector-j:9.1.0
```
Isso baixa o JAR para `~/.m2/repository/com/mysql/mysql-connector-j/9.1.0/`.

## Passo 2 — Ligar o WildFly
Em um terminal (deixe aberto):
```bash
bin\standalone.bat
```

## Passo 3 — Configurar o datasource (só na primeira vez)
1. Abra `estudantes-app/wildfly-setup.cli` e ajuste:
   - O caminho do JAR (se a versão for diferente).
   - `--user-name` e `--password` do seu MySQL.
2. Em outro terminal:
   ```bash
   bin\jboss-cli.bat --connect --file=estudantes-app\wildfly-setup.cli
   ```
   Deve terminar com `"outcome" => "success"`.

## Passo 4 — Publicar a aplicação
```bash
cd estudantes-app
mvn clean package
copy target\estudantes.war ..\standalone\deployments\
```
O WildFly publica automaticamente. No log deve aparecer `Deployed "estudantes.war"`.

## Passo 5 — Testar a API

### Opção A — Swagger UI (recomendado, visual)
Abra no navegador:
```
http://localhost:8080/estudantes/swagger/index.html
```
Você verá todos os endpoints. Clique em um, depois em **"Try it out"**,
preencha os dados e **"Execute"** para chamar a API de verdade.

### Opção B — curl (linha de comando)
Base: `http://localhost:8080/estudantes/api/estudantes`

```bash
# Criar
curl -X POST http://localhost:8080/estudantes/api/estudantes ^
  -H "Content-Type: application/json" ^
  -d "{\"nome\":\"Ana\",\"email\":\"ana@mail.com\",\"curso\":\"Eng\",\"idade\":20}"

# Listar todos
curl http://localhost:8080/estudantes/api/estudantes

# Buscar por id
curl http://localhost:8080/estudantes/api/estudantes/1

# Atualizar
curl -X PUT http://localhost:8080/estudantes/api/estudantes/1 ^
  -H "Content-Type: application/json" ^
  -d "{\"nome\":\"Ana Silva\",\"email\":\"ana@mail.com\",\"curso\":\"Eng\",\"idade\":21}"

# Remover
curl -X DELETE http://localhost:8080/estudantes/api/estudantes/1
```