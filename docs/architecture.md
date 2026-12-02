# Архитектура интеграции 1

## Диаграмма классов

```mermaid
classDiagram
    class HelloApplication
    class HelloController
    class GameCatalog
    class BalanceManager {
        +int getCoins()
        +void addCoins(int)
        +boolean spendCoins(int)
    }
    class GameMachine {
        <<interface>>
        +String id()
        +String title()
        +void open()
    }
    class FxGameMachine {
        <<abstract>>
        +void open()
        #void prepare(Stage)
    }
    class GambleMachine
    class GambleApplication
    class ThreeBagsAdapter
    class GameController
    HelloApplication ..> HelloController : загружает через FXML
    HelloController --> GameCatalog
    HelloController --> BalanceManager : показывает баланс
    HelloController ..> GameMachine : открывает выбранный
    GameCatalog o-- GameMachine : находит через ServiceLoader
    GameMachine <|.. FxGameMachine
    FxGameMachine <|-- GambleMachine
    FxGameMachine <|-- ThreeBagsAdapter
    GambleMachine ..> GambleApplication
    ThreeBagsAdapter ..> GameController
    GambleApplication --> BalanceManager
    GameController --> BalanceManager
```

На диаграмме показаны два адаптера. Остальные подключаются через тот же интерфейс.

`BalanceManager` расположен в общем модуле API. Все модели игроков используют один экземпляр менеджера, поэтому внесённые монеты, ставки и выигрыши сохраняются при смене автомата.

## Открытие и возврат

```mermaid
sequenceDiagram
    actor Player as Игрок
    participant Hall as HelloController
    participant Machine as FxGameMachine
    participant Stage as Окно игры
    Player->>Hall: Выбирает игру и нажимает «Открыть автомат»
    Hall->>Machine: open()
    alt Сцена загружена
        Machine->>Stage: Показывает игровое окно
        Player->>Stage: Нажимает «В каталог» или закрывает окно
        Stage-->>Machine: Окно закрыто
        Machine-->>Hall: open() завершён
    else Ошибка подготовки
        Machine-->>Hall: Исключение с причиной
        Hall-->>Player: Сообщение об ошибке в каталоге
    end
```

## Проверка по методичке

| Проверки | Реализация |
| --- | --- |
| **T1.1** · каталог | `GameCatalogTest` проверяет идентификаторы всех семи автоматов. |
| **T1.2** · выбор и запуск | `HallWindowTest` выбирает каждую игру в настоящем окне JavaFX, вносит монету и запускает игру. |
| **T1.3** · возврат | `HallWindowTest` проверяет кнопку возврата, системное закрытие окна и переход к другой игре после завершённого раунда. |
| **T1.4** · подключение | `GameCatalogTest` проверяет обнаружение независимого модуля `tests/probe`, который подключается на время тестов. |
| **T1.5** · отказ | Тестовый автомат выбрасывает исключение при подготовке окна. `HallWindowTest` проверяет сообщение и последующий запуск рабочей игры. |
| **AT1.1** · сборка и запуск | Инструкции запуска и проверка состава рабочего каталога приведены в [README](../README.md). |

# Архитектура выпуска 3. Стратегии бонусов

Выпуск 3 расширяет контракт отчётностью о раундах: автоматы сообщают `RoundResult` через
`RoundReporter`, зал ведёт `GameHistory` и через `BonusCoordinator` начисляет бонус активной
`HallStrategy`. Диаграммы классов и последовательностей, правила двенадцати вариантов и
регрессионный протокол — в [bonus-strategies.md](bonus-strategies.md).

| Проверки | Реализация |
| --- | --- |
| **T3.1–T3.3** · стратегия | `HallStrategiesTest` проверяет вариант 11 «Ровный счёт»: бонус при кратности 10, ноль без основания, граница условия. |
| **T3.4** · общая история | `BonusCoordinatorTest` собирает раунды разных автоматов; первым к отчётности подключён автомат Mogilevtsev, остальные модули подключаются по тому же контракту без изменения зала. |
| **T3.5** · единственный бонус | Повтор `report` того же раунда не дублирует историю и бонус. |
| **T3.6** · смена стратегии | Новая стратегия применяется со следующих раундов, прошлые бонусы не пересчитываются. |
| **T3.7** · регрессия | Тесты выпусков 1–2 не менялись и выполняются успешно. |
| **AT3.1** · расширяемость | Новая стратегия добавляется в `HallStrategies.all()` без изменения автоматов. |
