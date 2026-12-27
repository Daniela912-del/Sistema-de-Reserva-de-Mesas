# Bella Massa

Site institucional responsivo da Bella Massa, com identidade visual editorial e formulário conectado à API de reservas. O pedido é validado no servidor e gravado no PostgreSQL; a confirmação final fica a cargo da equipe do restaurante.

## Funcionalidades

- Página institucional com navegação por seções, apresentação da casa, sabores e horários.
- Formulário de reserva adaptado para celular e desktop.
- Agenda de funcionários com consulta de clientes e contatos por data, protegida por token.
- Consulta de horários por data usando as regras de funcionamento e as reservas já gravadas no banco.
- Validação de nome, e-mail, celular, data e horário antes da gravação.
- Persistência transacional de cliente e reserva, com identificadores UUID e bloqueio de horários já ocupados.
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

Uma reserva válida retorna `201 Created` com o identificador e os dados da reserva. Os horários consultados excluem os que já estão gravados no banco; uma tentativa simultânea para um horário ocupado retorna `409 Conflict`. Horários devem respeitar a regra de abertura às 18h e fechamento às 23h (23h30 às sextas e sábados); datas passadas ou horários fora do funcionamento retornam `400 Bad Request`.

A equipe consulta os dados dos clientes em `GET /api/funcionarios/reservas?data=AAAA-MM-DD`, enviando o cabeçalho `X-Funcionario-Token`. Configure `APP_FUNCIONARIO_TOKEN` no ambiente do backend com um segredo forte e exclusivo; sem essa configuração a listagem fica desativada (`503`), e sem token válido retorna `401`. A tela está em `/funcionarios.html`; o token é digitado pela equipe e mantido apenas em memória durante o uso.

## Testes

```powershell
.\gradlew.bat test
```

Os testes de integração usam H2 e cobrem a consulta de horários, a gravação de uma reserva e a rejeição de horários inválidos.

## Deploy da página no Vercel

O arquivo `vercel.json` configura `src/main/resources/static` como pasta de saída estática; nela estão as páginas e scripts do site e da agenda (`index.html`, `app.js`, `funcionarios.html` e `funcionarios.js`), além de `styles.css`. Ao importar o repositório, mantenha a raiz do projeto como diretório raiz e use o preset `Other`, sem comando de build.

Esse deploy publica somente a interface. O Vercel não executa o backend Spring Boot nem hospeda o PostgreSQL. Publique a API em um serviço separado, configure a URL pública dessa API no conteúdo de `<meta name="api-base-url" content="https://sua-api.example">` em `index.html` e `funcionarios.html`, e configure `APP_CORS_ALLOWED_ORIGINS` no backend com a origem do site (por exemplo, `https://seu-site.vercel.app`). Configure também `APP_FUNCIONARIO_TOKEN` como variável secreta no serviço da API. Sem esses ajustes o site não acessa os dados; a agenda de funcionários não lista clientes sem token válido.

## Privacidade e configuração de produção

Os dados de contato são necessários para administrar os pedidos de reserva. Restrinja o acesso operacional ao banco, mantenha credenciais fora do código-fonte e configure política de retenção, backups protegidos e HTTPS no ambiente de produção. As imagens ilustrativas do site são carregadas do Unsplash; substitua-as por imagens autorizadas da marca antes da publicação comercial.

## Contribuidora

- [Daniela912-del](https://github.com/Daniela912-del)