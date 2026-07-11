# EcqEconomy

Plugin de **economia** para Minecraft (Spigot/Paper), compatível com **Vault**.

Gerencia saldos de jogadores, pagamentos entre players e integração com outros plugins via Vault (ex.: Bounties, shops, ranks).

**Autor:** ecq  
**Versão:** 1.0.0  
**Nome do plugin:** `EcqEconomy`  
**API:** 1.13+

---

## Funcionalidades

- Saldo por jogador com saldo inicial configurável
- Enviar dinheiro (`/pay` ou `/money pay`)
- Comandos de admin: give, take, set
- Ranking de saldos (`/money top`)
- Registro como provider de economia no **Vault** (prioridade alta)
- Conta criada automaticamente no join
- Auto-save de saldos
- Placeholders via **PlaceholderAPI**
- Carrega antes do plugin **Bounties** (`loadbefore`)

---

## Dependências

| Plugin | Obrigatório | Função |
|--------|-------------|--------|
| [Vault](https://www.spigotmc.org/resources/vault.34315/) | Sim | API de economia |
| [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) | Não | Placeholders |

> Este plugin **é** a economia. Não precisa de EssentialsX Economy / XConomy se for usar o EcqEconomy como provider principal.

---

## Instalação

1. Instale o **Vault**.
2. Coloque `EcqEconomy-1.0.0.jar` em `plugins/`.
3. Reinicie o servidor.
4. Ajuste `plugins/EcqEconomy/config.yml` se quiser.

### Build a partir do código

```bash
mvn clean package
```

O jar sai em `target/EcqEconomy-1.0.0.jar`.

---

## Comandos

### `/money` (aliases: `/bal`, `/balance`, `/saldo`, `/eco`)

| Comando | Descrição |
|---------|-----------|
| `/money` | Ver seu saldo |
| `/money <jogador>` | Ver saldo de outro jogador (admin) |
| `/money pay <jogador> <valor>` | Enviar dinheiro |
| `/money give <jogador> <valor>` | Dar dinheiro (admin) |
| `/money take <jogador> <valor>` | Remover dinheiro (admin) |
| `/money set <jogador> <valor>` | Definir saldo (admin) |
| `/money top [quantidade]` | Ranking de saldos |
| `/money reload` | Recarregar config (admin) |

### `/pay`

| Comando | Descrição |
|---------|-----------|
| `/pay <jogador> <valor>` | Enviar dinheiro para outro jogador |

---

## Permissões

| Permissão | Default | Descrição |
|-----------|---------|-----------|
| `ecqeconomy.use` | true | Ver próprio saldo |
| `ecqeconomy.pay` | true | Enviar dinheiro |
| `ecqeconomy.top` | true | Ver ranking |
| `ecqeconomy.give` | op | Dar dinheiro |
| `ecqeconomy.take` | op | Remover dinheiro |
| `ecqeconomy.set` | op | Definir saldo |
| `ecqeconomy.admin` | op | Admin (give/take/set) |
| `ecqeconomy.*` | op | Todas as permissões |

---

## Configuração

Arquivo: `plugins/EcqEconomy/config.yml`

| Opção | Descrição |
|-------|-----------|
| `starting-balance` | Saldo inicial de novos jogadores |
| `currency-singular` / `currency-plural` | Nome da moeda |
| `currency-symbol` | Símbolo (ex.: `$`) |
| `format` | Formato de exibição (`{symbol}`, `{amount}`) |
| `auto-save-interval` | Autosave em segundos |
| `min-pay-amount` / `max-pay-amount` | Limites do `/pay` |

Mensagens também são configuráveis no mesmo arquivo.

Dados de saldo ficam em `plugins/EcqEconomy/balances.yml`.

---

## Placeholders (PlaceholderAPI)

Identificador: `ecqeconomy`

| Placeholder | Descrição |
|-------------|-----------|
| `%ecqeconomy_balance%` | Saldo formatado do jogador |
| `%ecqeconomy_balance_raw%` | Saldo numérico |
| `%ecqeconomy_rank%` | Posição no ranking |
| `%ecqeconomy_has_account%` | Se tem conta (`true`/`false`) |
| `%ecqeconomy_symbol%` | Símbolo da moeda |
| `%ecqeconomy_currency_singular%` | Nome singular |
| `%ecqeconomy_currency_plural%` | Nome plural |
| `%ecqeconomy_total_accounts%` | Total de contas |
| `%ecqeconomy_balance_<nick>%` | Saldo formatado de um nick |
| `%ecqeconomy_balance_raw_<nick>%` | Saldo raw de um nick |
| `%ecqeconomy_rank_<nick>%` | Rank de um nick |
| `%ecqeconomy_top_name_<n>%` | Nome do top N |
| `%ecqeconomy_top_balance_<n>%` | Saldo formatado do top N |
| `%ecqeconomy_top_balance_raw_<n>%` | Saldo raw do top N |

---

## Como funciona

1. No enable, o plugin registra um provider `Economy` no Vault.
2. Contas são criadas no join (ou na primeira operação).
3. Plugins que usam Vault (lojas, bounties, etc.) passam a usar esses saldos.
4. Saldos são salvos em YAML com autosave e no disable.

---

## Estrutura do projeto

```
src/main/java/br/ecq/Economy/
├── EcqEconomyPlugin.java
├── commands/
├── listeners/
├── managers/
├── placeholders/
└── vault/
src/main/resources/
├── config.yml
└── plugin.yml
```

---

## Integração com Bounties

O `plugin.yml` define `loadbefore: [Bounties]`, para a economia estar pronta antes do sistema de recompensas.

Ordem sugerida:

1. Vault  
2. EcqEconomy  
3. Bounties (e outros plugins que usam economia)
