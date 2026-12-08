# Observações de aranhas em Alagoas

API REST para registrar a espécie observada, o município, a data e a quantidade de indivíduos. Projeto individual de Back-End Frameworks em Java 21, Spring Boot 4.2.0 e PostgreSQL 17.

## Executar no Windows

Instale o JDK 21 e abra o Docker Desktop. No PowerShell, a partir da raiz deste repositório, entre na pasta que contém o pom.xml e o Maven Wrapper:

```powershell
cd observacoes-aranhas
```

Defina as credenciais para a sessão. Se já inicializou o volume do banco, use o mesmo usuário e senha.

```powershell
$env:DB_USER = "observador"
$senha = Read-Host "Senha local do PostgreSQL" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password
```

Inicie o banco antes do build para que o teste de contexto consiga se conectar. Depois, gere o JAR e construa a imagem da API. Execute os comandos na mesma janela:

```powershell
docker compose up -d --wait db
.\mvnw.cmd clean package
docker compose up -d --build
docker compose ps
```

Quando a API terminar de iniciar, consulte a saúde da aplicação e liste os registros:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod http://localhost:8080/api/observacoes
```

Para executar o mesmo JAR diretamente no Windows, mantenha o banco ligado e rode o comando abaixo. A porta 8081 permite manter a API do Compose na 8080.

```powershell
java -jar .\target\observacoes-aranhas-0.0.1-SNAPSHOT.jar --server.port=8081
```

Use Ctrl+C para encerrar o JAR. Para encerrar os containers preservando o volume do banco, use `docker compose down`.

## Operações da API

| Método | Rota | Operação |
|---|---|---|
| POST | /api/observacoes | Cadastrar |
| GET | /api/observacoes | Listar |
| GET | /api/observacoes/{id} | Buscar por ID |
| PUT | /api/observacoes/{id} | Atualizar |
| DELETE | /api/observacoes/{id} | Excluir |

Exemplo de corpo JSON para cadastro ou atualização:

```json
{
  "nomeCientifico": "Argiope argentata",
  "municipio": "Maceió",
  "dataObservacao": "2026-12-08",
  "quantidade": 2
}
```

A quantidade mínima é um indivíduo. Quantidade inválida gera HTTP 400. A busca de um registro inexistente gera HTTP 404.

## Testes

O build completo executa quatro testes do Service, um teste do Controller e um teste de carregamento do contexto. Para rodar apenas os cinco testes de Service e Controller:

```powershell
.\mvnw.cmd "-Dtest=ObservacaoServiceTest,ObservacaoControllerTest" test
```
