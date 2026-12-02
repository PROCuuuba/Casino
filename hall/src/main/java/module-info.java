module org.example.casino.hall {
    requires org.example.casino.api;
    requires javafx.fxml;
    requires javafx.media;

    uses org.example.casino.GameMachine;
    uses org.example.casino.HallStrategy;

    provides org.example.casino.HallStrategy with
            org.example.casino.hall.strategies.HallStrategies.NoBonusStrategy,
            org.example.casino.hall.strategies.HallStrategies.WinStreakStrategy,
            org.example.casino.hall.strategies.HallStrategies.ConsolationStrategy,
            org.example.casino.hall.strategies.HallStrategies.FirstEncounterStrategy,
            org.example.casino.hall.strategies.HallStrategies.ExplorerStrategy,
            org.example.casino.hall.strategies.HallStrategies.RegularVisitorStrategy,
            org.example.casino.hall.strategies.HallStrategies.AlternationStrategy,
            org.example.casino.hall.strategies.HallStrategies.BigWinStrategy,
            org.example.casino.hall.strategies.HallStrategies.ComebackStrategy,
            org.example.casino.hall.strategies.HallStrategies.SmallBetsStrategy,
            org.example.casino.hall.strategies.HallStrategies.WinCollectorStrategy,
            org.example.casino.hall.strategies.HallStrategies.EvenBalanceStrategy,
            org.example.casino.hall.strategies.HallStrategies.FirstSuccessStrategy;

    opens org.example.casino.hall to javafx.fxml;
    exports org.example.casino.hall to javafx.graphics;
}