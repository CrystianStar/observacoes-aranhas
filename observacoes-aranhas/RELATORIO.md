---
title: "Testes e execução de uma API Spring Boot"
subtitle: "Observações de aranhas em Alagoas • Aulas 10 e 11"
author: "Roteiro de documentação para Crystian Aguiar"
date: "8 de dezembro de 2026"
---

**Uso deste material.** Este roteiro acompanha uma implementação de referência. Revise as explicações com suas palavras e registre o que você realmente executou. O README traz o passo a passo para Windows. Repositório individual: [inserir URL após publicar].

# A pergunta central

Como saber que a regra de cadastro continua funcionando depois de uma alteração? E como outra pessoa repetiria a execução em outra máquina? Nesta API, os testes verificam comportamentos concretos. O Maven reúne a aplicação em um JAR, o Docker fornece o ambiente de execução e o Compose conecta os serviços. As configurações externas adaptam as credenciais ao ambiente. Logs e health ajudam a investigar o que ocorre depois que a aplicação inicia.

# Aula 10 • Testes automatizados

1. **Teste automatizado.** É um programa que executa um cenário e compara o comportamento observado com uma expectativa. Aqui, um cadastro com quantidade zero deve lançar uma exceção antes da gravação.
2. **Manual e automatizado.** No teste manual, a pessoa envia um POST e examina a resposta. No automatizado, as entradas e verificações ficam no código e podem ser repetidas a cada build.
3. **Arrange, Act e Assert.** Preparar os dados e dependências, executar a ação, conferir o resultado. Essa divisão permite identificar se o problema está no cenário preparado ou na regra executada.
4. **JUnit.** Identifica métodos anotados com @Test, executa os cenários e oferece asserções. Uma expectativa violada faz o teste falhar.
5. **Mockito.** Simula colaboradores da classe e registra como foram usados. O teste chama um Service real com um Repository simulado.
6. **Mock.** É um objeto controlado pelo teste que substitui uma dependência. Sem comportamento configurado, Mockito retorna valores padrão conforme o tipo, como zero, null ou Optional.empty(). Isso pode ocultar erros de preparação.
7. **Independência do PostgreSQL.** A regra de quantidade pode ser verificada sem rede, tabelas ou dados anteriores. A persistência real precisa de uma verificação separada com o banco.
8. **Anotações.** @Mock cria o repositório simulado. @InjectMocks cria ou usa a instância do serviço e injeta nela esse colaborador. A extensão MockitoExtension inicializa essas anotações no teste.
9. **Preparação e verificação.** when(...).thenReturn(...) define a resposta de uma chamada. verify(...) confere a interação depois da ação. assertThrows(...) executa uma operação e verifica a exceção esperada. assertEquals compara valores.
10. **Service e Controller.** O primeiro teste verifica a decisão de rejeitar uma quantidade inválida. O segundo verifica o contrato HTTP, por exemplo a conversão de um ID inexistente em status 404 e corpo JSON com a chave erro.
11. **MockMvc.** Permite enviar requisições pela infraestrutura do Spring MVC sem abrir uma porta. No arquivo ObservacaoControllerTest, standaloneSetup monta o controlador com um serviço simulado.
12. **Cobertura.** Uma linha executada pode produzir uma resposta errada. Um teste que chama cadastrar sem conferir a quantidade pode passar mesmo se o sistema sempre salvar o valor um.

## Um teste explicado

O método a seguir pertence a ObservacaoServiceTest e usa o auxiliar dados(quantidade) para preencher nome, município e data. O teste simula que o repositório devolveu o objeto recebido. Isso permite conferir os campos mapeados pelo Service. A geração de ID pelo PostgreSQL é exercitada ao executar o POST contra a API real.

~~~java
    @Test
    void cadastraObservacaoValida() {
        // Arrange: prepara a entrada e simula a devolução da entidade salva.
        DadosObservacao entrada = dados(2);
        when(repository.save(any(Observacao.class)))
            .thenAnswer(chamada -> chamada.getArgument(0));

        // Act: executa a regra real com a dependência simulada.
        Observacao resultado = service.cadastrar(entrada);

        // Assert: confere o resultado e a chamada de persistência.
        assertEquals(2, resultado.getQuantidade());
        assertEquals("Maceió", resultado.getMunicipio());
        verify(repository).save(resultado);
    }

~~~

Os quatro cenários do serviço são cadastro válido, busca de registro existente, quantidade zero e busca de ID inexistente. No cenário de quantidade zero, verify com never verifica se a persistência foi evitada. O quinto teste cobre a resposta HTTP 404.

# Aula 11 • Build, execução e observabilidade

1. **Build.** Processo que transforma o código e os recursos em um artefato executável. O POM descreve as dependências e a configuração do empacotamento.
2. **mvn clean package.** clean remove produtos de builds anteriores. O ciclo até package compila, executa os testes unitários e empacota. O plugin do Spring Boot prepara o JAR executável.
3. **JAR.** Arquivo Java que reúne classes e recursos. Na versão executável do projeto, o carregador e as dependências acompanham a aplicação. O diretório target também recebe classes compiladas e relatórios de testes.
4. **Execução sem IDE.** Com Java 21, banco acessível e credenciais no ambiente, execute java -jar target/observacoes-aranhas-0.0.1-SNAPSHOT.jar. A classe principal inicia o Spring e o servidor HTTP embarcado.
5. **Segredos.** Quem lê um repositório ou inspeciona uma imagem pode encontrar credenciais gravadas nos arquivos. Aqui a senha é informada no ambiente de execução.
6. **Variáveis.** DB_USER e DB_PASSWORD configuram o acesso ao banco; DB_URL permite alterar o destino. O mesmo JAR atende ao banco acessado pelo Windows ou pela rede do Compose.
7. **Profiles.** Agrupam configurações ou componentes por ambiente. Por exemplo, application-dev.properties poderia ajustar o nível de logs quando o perfil dev estivesse ativo. O projeto usa variáveis diretamente.
8. **Imagem e container.** A imagem contém os arquivos e instruções para iniciar a aplicação. O container é uma instância dessa imagem, com processo e estado próprios.
9. **Dockerfile.** FROM seleciona a JVM de base; WORKDIR define o diretório; COPY inclui o JAR; ENTRYPOINT estabelece o comando inicial. EXPOSE documenta a porta. A publicação no host é feita pelo Compose.
10. **Compose.** O arquivo compose.yaml descreve API, banco, volume e configuração de rede. A dependência de saúde do banco permite aguardar o PostgreSQL antes de iniciar a API.
11. **Endereço do banco.** Dentro da API em container, localhost aponta para o próprio container. O nome do serviço db é resolvido na rede do Compose e leva ao PostgreSQL na porta 5432.
12. **Volumes.** Um volume nomeado mantém os dados separados da camada gravável do container. Parar um container interrompe o processo; removê-lo descarta a camada gravável. Sem armazenamento persistente reutilizado, um banco recriado pode iniciar vazio.
13. **Logs.** Registram acontecimentos com contexto. O Service registra o identificador quando a chamada de cadastro é processada. Os logs de inicialização ajudam a diagnosticar falhas de conexão.
14. **Dados sensíveis.** Senhas, tokens e credenciais de conexão devem ficar fora das mensagens. Aqui o cadastro registra apenas o ID, sem despejar o conteúdo da requisição.
15. **Actuator.** Expõe recursos operacionais da aplicação. O projeto expõe via HTTP o endpoint health e limita detalhes para reduzir divulgação de informações internas.
16. **Health.** UP indica que os indicadores participantes estão saudáveis naquele instante. A regra da quantidade e o contrato HTTP precisam de testes próprios.

## Dockerfile comentado


~~~dockerfile
# JVM de execução para o JAR compilado com Java 21.
FROM eclipse-temurin:21-jre
# Define o diretório da aplicação.
WORKDIR /app
# Copia o JAR gerado pelo Maven para dentro da imagem.
COPY target/observacoes-aranhas-0.0.1-SNAPSHOT.jar app.jar
# Documenta a porta HTTP interna.
EXPOSE 8080
# Inicia a JVM quando o container arranca.
ENTRYPOINT ["java", "-jar", "app.jar"]
~~~

No Compose, db usa postgres:17 e monta dados no diretório de dados do PostgreSQL. O healthcheck consulta pg_isready. O serviço api utiliza o Dockerfile e recebe a URL jdbc:postgresql://db:5432/observacoes. A porta publicada 55432 permite o teste pelo JAR no Windows sem ocupar a porta 5432 do PostgreSQL local.

# Estudo de caso • A API de pedidos só funciona na máquina do aluno

| Problema | Aplicação à API de observações | Cuidado na verificação |
|---|---|---|
| Regras quebram após mudanças | Testar quantidade e busca no Service; verificar 404 no Controller. | Um mock pode esconder erros de integração. Exercitar também o CRUD com banco real. |
| Dependência da IDE | Gerar o JAR com Maven e abri-lo no terminal. | Conferir Java 21 e o nome do JAR. |
| Credenciais fixas | Ler usuário e senha do ambiente. | Evitar exibir a senha nas capturas. |
| Ambiente inconsistente | Criar imagem com JVM e o JAR gerado. | Refazer o build do JAR antes da imagem após alterar código. |
| API não alcança o banco | Usar serviço db no Compose. | Aguardar o banco saudável e conferir a URL. |
| Dados somem na recriação | Montar um volume nomeado no PostgreSQL. | Ao testar persistência, recriar no mesmo projeto preservando o volume. |
| Diagnóstico difícil | Consultar os logs da API com o Compose. | Relacionar mensagens à operação e omitir dados sensíveis. |
| Falta de sinal de saúde | Consultar /actuator/health. | Registrar a resposta e exercitar separadamente a regra de negócio. |

# Evidências da execução individual

Preencha após executar o README. Acrescente as evidências da sua execução abaixo. Cada legenda deve dizer qual ação foi feita e o que a saída comprovou.

- **Testes.** Passaram quatro testes do Service e um do Controller. Anexar a saída do Maven.
- **JAR.** Comando java -jar e linha de inicialização do processo fora da IDE.
- **Containers.** Saída de docker compose ps com API e PostgreSQL ativos.
- **Actuator.** Resposta real à consulta de /actuator/health.
- **Aplicação.** Exemplo de POST válido com ID gerado e de entrada com quantidade zero retornando 400.

# Referências para consulta

Acesso em 8 de dezembro de 2026. Os links abaixo levam à documentação. Use o primeiro ao estudar o teste de Controller e o segundo ao reler os testes de Service.

1. **Spring — Testing the Web Layer.** Exemplo de verificação da camada HTTP. <https://spring.io/guides/gs/testing-web/>
2. **Mockito — Mockito framework site.** Exemplos de simulação de dependências e verificação de chamadas. <https://site.mockito.org/>
3. **Apache Maven Project — Introduction to the Build Lifecycle.** Fases de compilação, teste e empacotamento. <https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html>
4. **Docker — How Compose works.** Serviços, redes e volumes no modelo do Compose. <https://docs.docker.com/compose/intro/compose-application-model/>
5. **Spring Boot — Endpoints.** Endpoints operacionais, exposição e indicadores de saúde. <https://docs.spring.io/spring-boot/reference/actuator/endpoints.html>
