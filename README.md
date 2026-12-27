# Bella Massa

Site institucional responsivo da Bella Massa, com identidade visual editorial e formulário conectado à API de reservas. O pedido é validado no servidor e gravado no PostgreSQL; a confirmação final fica a cargo da equipe do restaurante.

## Funcionalidades

- Página institucional com navegação por seções, apresentação da casa, sabores e horários.
- Formulário de reserva adaptado para celular e desktop.
- Consulta de horários por data usando as regras de funcionamento do domínio.
- Validação de nome, e-mail, celular, data e horário antes da gravação.
- Persistência transacional de cliente e reserva, com identificadores UUID.
- Interface de erro e confirmação sem expor e-mail ou telefone na resposta da API.
- Endpoint simples de status da aplicação em `GET /api/status`.

## Tecnologias

- Java 25 e Spring Boot 4
- Spring MVC, Spring Data JPA e Flyway
- PostgreSQL
- HTML, CSS e JavaScript sem framework no cliente
- H2 para testes de integração

## Requisitos

- JDK 25
- PostgreSQL acessível pela aplicação

As migrations Flyway criam as tabelas. O Hibernate apenas valida o schema (`ddl-auto=validate`); não altera tabelas automaticamente.

## Configuração local

Configure as variáveis no terminal, sem salvar senhas no repositório. Exemplo no PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/bellamassa"
$env:DB_USERNAME = "bellamassa_app"
$env:DB_PASSWORD = "defina-uma-senha-local-forte"
.\gradlew.bat bootRun
```

Abra `http://localhost:8080`. `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` são obrigatórias; a aplicação não define usuário ou senha padrão. Para uso fora da máquina local, use TLS no PostgreSQL (por exemplo, `sslmode=require`), uma conta da aplicação com privilégio mínimo e um gerenciador de segredos. Não envie credenciais por chat nem as inclua em commits.

## API de reservas

Consultar os horários válidos para uma data:

```http
GET /api/reservas/horarios?data=AAAA-MM-DD
```

Enviar um pedido de reserva:

```http
POST /api/reservas
Content-Type: application/json

{
  "nome": "Ana Souza",
  "email": "ana@example.com",
  "celular": "11999999999",
  "data": "AAAA-MM-DD",
  "horario": "19:00"
}
```

Um pedido válido retorna `201 Created` com o identificador e os dados da reserva. Horários devem respeitar a regra de abertura às 18h e fechamento às 23h (23h30 às sextas e sábados); datas passadas ou horários fora do funcionamento retornam `400 Bad Request`. A API pública não oferece listagem de reservas ou de dados de clientes.

## Testes

```powershell
.\gradlew.bat test
```

Os testes de integração usam H2 e cobrem a consulta de horários, a gravação de uma reserva e a rejeição de horários inválidos.

## Deploy da página no Vercel

O arquivo `vercel.json` configura `src/main/resources/static` como pasta de saída estática; nela estão `index.html`, `styles.css` e `app.js`. Ao importar o repositório, mantenha a raiz do projeto como diretório raiz e use o preset `Other`, sem comando de build.

Esse deploy publica somente a interface. O Vercel não executa o backend Spring Boot nem hospeda o PostgreSQL; portanto, o formulário e a consulta de horários só funcionarão depois que a API for publicada em um serviço separado e a página for configurada para chamar essa API.

## Privacidade e configuração de produção

Os dados de contato são necessários para administrar os pedidos de reserva. Restrinja o acesso operacional ao banco, mantenha credenciais fora do código-fonte e configure política de retenção, backups protegidos e HTTPS no ambiente de produção. As imagens ilustrativas do site são carregadas do Unsplash; substitua-as por imagens autorizadas da marca antes da publicação comercial.

## Contribuidora

- [Daniela912-del](https://github.com/Daniela912-del)