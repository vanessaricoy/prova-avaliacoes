# Sistema de Avaliações

API REST em Java 21, Spring Boot e PostgreSQL. Cada avaliação tem ID, autor, conteúdo, nota de 1 a 5 e data gerada pela API.

| Método | Rota | Sucesso |
| --- | --- | --- |
| POST | /avaliacoes | 201 com o ID e o link do registro |
| GET | /avaliacoes | 200 com a lista |
| GET | /avaliacoes/{id} | 200 com a avaliação |
| DELETE | /avaliacoes/{id} | 204 |

Exemplo de POST

```json
{
  "autor": "Ana",
  "conteudo": "Atendimento demorou",
  "nota": 2
}
```

A API retorna 400 para dados inválidos e 404 quando o ID não existe.

## Observable

O serviço publica os eventos pelo Spring. O `AuditoriaObserver` grava CREATE e DELETE na tabela `auditoria_avaliacoes`, na mesma transação da operação. O `ModeracaoObserver` escreve no log após o commit quando a nota da nova avaliação é 1 ou 2.

## Testes

```sh
mvn clean verify
```

O Maven executa os testes de unidade de `AvaliacaoServiceTest` e os testes de integração em `AvaliacaoControllerIT`. O JaCoCo mede os testes de unidade da classe de serviço e exige 100% das instruções e dos ramos. O relatório fica em `target/site/jacoco/index.html`.

## Deploy

Em pushes para `main`, o GitHub Actions roda os testes, salva o relatório e envia o JAR pra EC2. A EC2 usa Docker Compose com PostgreSQL, e o Caddy encaminha `/avaliacoes` para a porta local 8084.

Na EC2, a pasta `/opt/prova-avaliacoes` precisa ter `compose.yml`, `scripts/deploy.sh` e um `.env` criado a partir de `.env.example`. A chave do CI usa o script de deploy como comando restrito. No ambiente `aws` do GitHub, o workflow usa os secrets `EC2_HOST`, `EC2_USER`, `EC2_SSH_KEY` e `EC2_KNOWN_HOSTS`.
