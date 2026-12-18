> **Nota (versão melhorada, depois da avaliação):** este é o guia original de
> instalação no Eclipse, entregue com o projeto. Duas coisas mudaram:
> - A password da base de dados e o segredo do JWT já não se escrevem no
>   `application.properties`: copia `.env.example` para `.env` (na raiz do
>   projeto) e preenche-o (passo 2).
> - O passo 5 deixou de ser obrigatório: os papéis ADMIN/USER e o utilizador
>   `tokioschool` são criados automaticamente no arranque (`DataInitializer`).
>
> A forma mais simples de correr o projeto é agora o Docker — ver o
> [README principal](../README.md).

# FilmoTokio — Instruções de Execução

Projeto Final de Especialização em Framework Spring Boot, Tokio School. 
Um único projeto Maven,organizado internamente em 4 packages: `core` (entidades/repositórios/serviços partilhados), `web` (aplicação Thymeleaf), `api` (API REST com JWT) e `batch` (processo agendado de migração).

## Requisitos
- Java 11 (JDK, não só JRE)
- Maven 3.6.3 (ou usar o wrapper incluído no projeto: `mvnw.cmd` no Windows)
- MySQL 8.0
- Eclipse com Spring Tools (ou qualquer IDE compatível com Maven/Spring Boot)
- Ligação à internet (o Bootstrap é carregado via CDN, e o Maven precisa de
  descarregar as dependências na primeira compilação)
- Porta 8080 livre (se já tiver outra aplicação a usar essa porta, mude
  `server.port` em `application.properties`)

## Passo 1 — Configuração do Eclipse (antes de importar o projeto)

### 1.1 Instalar o Lombok no Eclipse
O projeto usa Lombok (`@Getter`, `@Setter`, etc.) para reduzir código repetitivo. Ter a dependência no `pom.xml` **não é suficiente** — é preciso instalar o Lombok no próprio Eclipse:

1. Localize o ficheiro `lombok-1.18.22.jar` no seu repositório Maven local
   (normalmente em `C:\Users\<utilizador>\.m2\repository\org\projectlombok\lombok\1.18.22\`,
   ou equivalente noutro sistema operativo). Se não existir ainda, descarregue diretamente de https://projectlombok.org/download
2. Corre `java -jar lombok-1.18.22.jar` (duplo clique, ou pelo terminal).
3. Se o instalador não detetar o Eclipse automaticamente, usa "Specify
   location..." e aponta para a **pasta** onde está instalado (não é preciso
   selecionar o `.exe`, basta selecionar a pasta e clicar "Select").
4. Clica "Install / Update".
5. **Se o instalador não encontrar o Eclipse mesmo apontando a pasta**
   (acontece com versões recentes do Spring Tools, cujo executável não se
   chama `eclipse.exe`): edite manualmente o ficheiro `.ini` dessa
   instalação (ex.: `SpringToolsForEclipse.ini`), e acrescente esta linha
   imediatamente **antes** da linha `-vmargs`: -javaagent:CAMINHO_COMPLETO_PARA/lombok-1.18.22.jar (use barras normais `/`, mesmo no Windows)
6. Feche e reabra o Eclipse por completo.
7. **Como confirmar que funcionou:** abra qualquer entidade (ex.:
   `pt.filmotokio.core.model.Person`), se não houver nenhum sublinhado
   vermelho em métodos como `getName()`, está a funcionar.

### 1.2 Codificação UTF-8 no Workspace 
Window → Preferences → General → Workspace → Text file encoding → Other → UTF-8

### 1.3 Codificação UTF-8 para ficheiros .properties
O Eclipse trata ficheiros `.properties` com uma codificação diferente por
omissão (ISO-8859-1), mesmo com o Workspace em UTF-8. Se precisar de
editar `application.properties` e aparecer um erro ao gravar sobre
caracteres não suportados:
Window → Preferences → General → Content Types → Text → Java Properties File
→ Default encoding → escreve `UTF-8` → Update.

## Passo 2 — Base de Dados (MySQL WorkBench ou linha de comandos)

1. Crie uma base de dados MySQL vazia:
	MySQL Workbench - abra uma janela de query, escreva CREATE DATABASE filmotokio; e execute.
	Linha de comandos (mysql -u root -p, depois CREATE DATABASE filmotokio; dentro da consola do MySQL).

2. Abra `src/main/resources/application.properties` e confirme/ajuste:
```spring.application.name=filmotokio-web
	spring.datasource.url=jdbc:mysql://localhost:3306/filmotokio?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=<a sua password>
```

## Passo 3 — Importar o projeto

File → Import... → Maven → Existing Maven Projects → seleciona a pasta do
projeto → Finish. Espere que o Maven descarregue todas as dependências.

## Passo 4 — Primeiro arranque (cria as tabelas)

Corra a aplicação: botão direito no projeto → Run As → Spring Boot App.
O Hibernate cria automaticamente todas as tabelas (`ddl-auto=update`).
Confirme que a consola termina com `Started FilmotokioApplication` e sem
erros. Depois, **para a aplicação** (não é preciso deixá-la a correr para o
próximo passo).

## Passo 5 — Popular dados iniciais (roles + utilizador admin)

**Importante — sem este passo, o registo/login não funcionam** (a tabela
`roles` fica vazia, e tentar registar um utilizador dá erro).

Corra o script `sql/script.sql` (incluído neste zip) contra a base de dados
`filmotokio`, através do MySQL Workbench (Ctrl+Shift+Enter para executar
tudo) ou da linha de comandos. Crie os roles `ADMIN`/`USER` e um utilizador
administrador:
- **username:** `tokioschool`
- **password:** `tokioschool`

## Passo 6 — Correr a aplicação

Corre novamente (Run As → Spring Boot App). Acede a:
- **Aplicação Web:** http://localhost:8080
- **Swagger (API REST):** http://localhost:8080/api/swagger-ui.html

## Passo 7 — Testar a API (Postman ou Swagger)

POST /api/login { "username": "tokioschool", "password": "tokioschool" }
POST /api/reviews (com token JWT no header Authorization: Bearer <token>)
GET /api/users/1/reviews

No Swagger, use o botão "Authorize" (canto superior direito) para colar o
token uma vez e testar os endpoints protegidos diretamente na página.

## Passo 8 — Processo Batch

Corra automaticamente todos os dias à meia-noite (agendamento cron). Filmes
criados através de "Novo filme" ficam com `migrate=false` até serem
processados, sendo depois exportados para `batch-output/filmes-migrados.csv`
(pasta criada automaticamente na primeira execução).

Se quiser testar sem esperar até à meia-noite, mude temporariamente, em
`MigrationScheduler.java`, a linha `@Scheduled(cron = "0 0 0 * * *")` para
`@Scheduled(cron = "0 * * * * *")` (corre a cada minuto) 


## Notas

- O upload de cartazes de filmes é gravado em `uploads/posters/` (fora do
  classpath), criada automaticamente no primeiro upload.
- Consultar a documentação do projeto (PDF/Word) para explicação detalhada
  das decisões técnicas e dos pontos mais complexos.
   