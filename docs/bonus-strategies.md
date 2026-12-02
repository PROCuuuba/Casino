# Выпуск 3. Стратегии азарта игрового зала (бонусы)

Реализован индивидуальный **вариант 11 «Ровный счёт»**: если после обычного начисления приза
баланс игрока кратен 10 — бонус 1 монета. Баланс проверяется до начисления бонуса стратегии.

Правила поощрения действуют на уровень всего зала, а не отдельного автомата. Поэтому бонусная
логика вынесена в общий контракт `api` и координатор зала `hall`: автомат только сообщает
исход раунда, стратегия только предлагает бонус, а единолично изменяет баланс координатор.
Каталог стратегий расширяем: новый вариант подключается записью в `HallStrategies.all()`
без изменения автоматов и уже подключённых стратегий.

## Расширение архитектуры

```mermaid
classDiagram
    class GameMachine {
        <<interface>>
        +String id()
        +String title()
        +void open()
    }
    class RoundReporter {
        <<utility>>
        +long nextRoundId()
        +void report(RoundResult)
        +void addListener(Consumer)
    }
    class RoundResult {
        <<record>>
        +long roundId()
        +String machineId()
        +int bet()
        +int prize()
        +Outcome outcome()
    }
    class GameHistory {
        <<interface>>
        +List rounds()
    }
    class InMemoryGameHistory {
        +void add(RoundResult)
    }
    class HallStrategy {
        <<interface>>
        +String getName()
        +int calculateBonus(RoundResult, GameHistory)
    }
    class EvenBalanceStrategy {
        <<вариант 11>>
        +String getName()
        +int calculateBonus(RoundResult, GameHistory)
    }
    class BonusCoordinator {
        +void setStrategy(HallStrategy)
        +GameHistory getHistory()
        +void addBonusListener(BiConsumer)
    }
    class BalanceManager {
        +int getCoins()
        +void addCoins(int)
        +int playerWealth()
    }
    class HelloController
    class HallStrategies {
        <<utility>>
        +List all()
    }
    GameMachine ..> RoundReporter : сообщает исход раунда
    RoundReporter ..> BonusCoordinator : подписка
    BonusCoordinator o-- InMemoryGameHistory
    BonusCoordinator --> HallStrategy : активная стратегия
    BonusCoordinator --> BalanceManager : начисляет бонус
    InMemoryGameHistory ..|> GameHistory
    HallStrategies ..|> HallStrategy : вариант 11 и «Без бонусов»
    HelloController --> BonusCoordinator : выбор стратегии
    HelloController --> HallStrategies : каталог
```

## Начисление бонуса

```mermaid
sequenceDiagram
    actor Player as Игрок
    participant Game as Автомат (GameMachine)
    participant Reporter as RoundReporter
    participant Coordinator as BonusCoordinator
    participant Strategy as EvenBalanceStrategy
    participant Balance as BalanceManager
    Player->>Game: Завершает раунд (ставка/приз)
    Game->>Reporter: report(RoundResult)
    Reporter->>Coordinator: onRound(round)
    alt Идентификатор уже обработан
        Coordinator-->>Reporter: повтор — игнор
    else Новый раунд
        Coordinator->>Coordinator: history.add(round)
        Coordinator->>Balance: playerWealth()
        Balance-->>Coordinator: монеты + тикеты
        alt Достаток кратен 10
            Coordinator->>Balance: addCoins(1)
        end
    end
```

## Контрактные типы (модуль `api`)

| Тип | Роль |
| --- | --- |
| `RoundResult` | Единое описание завершённого раунда: идентификатор, автомат, ставка, приз, исход. |
| `GameHistory` / `InMemoryGameHistory` | Доступ к завершённым раундам; пополняет только координатор. |
| `HallStrategy` | Предложение о бонусе по текущему раунду и истории. Не изменяет баланс. |
| `RoundReporter` | Точка согласования: автоматы сообщают раунды, зал подписывается. |

Семантика исхода: **WIN** — приз раунда больше ставки (чистый выигрыш); **LOSS** — приз не
превышает ставку. Для варианта 11 «Ровный счёт» баланс игрока — это достаток: сумма монет
и всех тикетов (`BalanceManager.playerWealth()`); кратность проверяется после начисления
приза раунда и до начисления бонуса стратегии.

## Стратегии ветки

| Стратегия | Правило | Повтор |
| --- | --- | --- |
| Без бонусов | Бонус не начисляется | — (режим по умолчанию) |
| 11. Ровный счёт | Достаток игрока (монеты + тикеты) кратен 10 — 1 монета | За каждый подходящий раунд |

Бонусы начисляются только после завершённого раунда, в монетах общего баланса, ровно один
раз для каждого идентификатора раунда. В один момент активна одна стратегия; смена стратегии
в каталоге применяется со следующего раунда и не пересчитывает прошлые бонусы. Остальные
варианты методички подключаются через тот же интерфейс `HallStrategy`.

## Проверка соответствия

| Проверка | Реализация |
| --- | --- |
| **T3.1** · стратегия | `HallStrategiesTest.evenBalancePaysWhenPlayerWealthIsDivisibleByTen` — бонус при кратности 10. |
| **T3.2** · отсутствие основания | `evenBalancePaysZeroWhenPlayerWealthIsNotDivisibleByTen` — бонус равен нулю. |
| **T3.3** · граница условия | `strategySeesCurrentRoundInsideHistory` — переход через границу кратности 10. |
| **T3.4** · общая история | `BonusCoordinatorTest.historyAggregatesRoundsFromDifferentMachines` — стратегия учитывает раунды любых автоматов. |
| **T3.5** · единственный бонус | `repeatedReportOfTheSameRoundDoesNotGrantBonusAgain` — повтор раунда по id не начисляет бонус. |
| **T3.6** · смена стратегии | `switchingStrategyAppliesToNextRoundsOnly` — новое правило со следующих раундов. |
| **T3.7** · регрессия | Тесты выпусков 1–2 (`GameCatalogTest`, `BalanceManagerTest`, модульные тесты игр) выполняются без изменений. |
| **AT3.1** · расширяемость | Новая стратегия подключается записью в `HallStrategies.all()`; код автоматов не меняется. |
