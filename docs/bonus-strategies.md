# Выпуск 3. Стратегии азарта игрового зала (бонусы)

Правила поощрения действуют на уровень всего зала, а не отдельного автомата. Поэтому бонусная
логика вынесена в общий контракт `api` и координатор зала `hall`: автоматы только сообщают
исход раунда, стратегия только предлагает бонус, а единолично изменяет баланс координатор.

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
    HallStrategies ..|> HallStrategy : 12 вариантов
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
    participant Strategy as HallStrategy
    participant Balance as BalanceManager
    Player->>Game: Завершает раунд (ставка/приз)
    Game->>Reporter: report(RoundResult)
    Reporter->>Coordinator: onRound(round)
    alt Идентификатор уже обработан
        Coordinator-->>Reporter: повтор — игнор
    else Новый раунд
        Coordinator->>Coordinator: history.add(round)
        Coordinator->>Strategy: calculateBonus(round, history)
        Strategy-->>Coordinator: размер бонуса
        alt Бонус больше нуля
            Coordinator->>Balance: addCoins(bonus)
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
превышает ставку. Возврат ставки (пара в «Орбите», бесплатный шанс в пиксельном автомате)
отражается призом, равным ставке, и считается проигрышным раундом без чистого выигрыша.
Бесплатный раунд после шанса сообщается со ставкой 0. Для стратегии «Ровный счёт» достаток
игрока — сумма монет и всех тикетов (`BalanceManager.playerWealth()`).

## Каталог стратегий

| № | Стратегия | Правило | Сброс / повтор |
| --- | --- | --- | --- |
| — | Без бонусов | Бонус не начисляется | — (режим по умолчанию) |
| 1 | Серия побед | Каждые три выигрышных раунда подряд — 3 монеты | Серия считается по всем автоматам; повторное начисление на 6-м, 9-м… раундах серии |
| 2 | Утешительный бонус | Каждые четыре проигрыша подряд — 1 монета | Выигрыш сбрасывает счётчик |
| 3 | Первое знакомство | Первый раунд на каждом новом автомате — 1 монета | Однократно за сеанс на автомат |
| 4 | Исследователь | Раунды на трёх различных автоматах — 4 монеты | Однократно за сеанс, при достижении трёх |
| 5 | Постоянный посетитель | Каждый пятый завершённый раунд — 2 монеты | Начисления на 5-м, 10-м, 15-м… раундах |
| 6 | Чередование | Три раунда подряд на разных автоматах — 2 монеты | Повтор автомата нарушает серию; бонус за каждое новое окно из трёх |
| 7 | Крупный выигрыш | Приз раунда не меньше 10 монет — 2 монеты | За каждый подходящий раунд |
| 8 | Возврат к игре | Выигрыш сразу после двух проигрышей — 2 монеты | Проверяется порядок исходов |
| 9 | Малые ставки | Три раунда подряд со ставкой 1 монета — 1 монета | Ставки разных автоматов учитываются вместе |
| 10 | Коллекционер побед | Победы на трёх разных автоматах — 5 монет | Однократно за сеанс, при достижении трёх |
| 11 | Ровный счёт | Достаток игрока (монеты + тикеты) кратен 10 — 1 монета | Проверяется после начисления приза раунда |
| 12 | Первый успех | Первая победа за сеанс — 3 монеты | Однократно за сеанс |

Бонусы начисляются только после завершённого раунда, в монетах общего баланса, ровно один
раз для каждого идентификатора раунда. В один момент активна одна стратегия; смена стратегии
в каталоге применяется со следующего раунда и не пересчитывает прошлые бонусы.

## Проверка соответствия

| Проверка | Реализация |
| --- | --- |
| **T3.1–T3.3** · стратегии | `HallStrategiesTest`: для каждого из 12 вариантов проверены бонус по правилу, нулевой бонус без основания и граница условия. |
| **T3.4** · общая история | `BonusCoordinatorTest` складывает раунды разных автоматов в одну историю; сквозное сообщение реального модуля проверяет `RouletteRoundReportingTest` в модуле рулетки. |
| **T3.5** · единственный бонус | Повтор `report` того же `RoundResult` не добавляет раунд в историю и не начисляет бонус повторно. |
| **T3.6** · смена стратегии | После `setStrategy` новое правило применяется к следующим раундам; прошлые бонусы не пересчитываются. |
| **T3.7** · регрессия | Тесты выпусков 1–2 (`GameCatalogTest`, `BalanceManagerTest`, модульные тесты игр) выполняются без изменений. |
| **AT3.1** · расширяемость | Новая стратегия подключается записью в `HallStrategies.all()`; код автоматов не меняется. |
