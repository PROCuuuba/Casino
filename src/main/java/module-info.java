module org.example.casino.putilin {
    requires org.example.casino.api;
    opens ru.study.chain to javafx.graphics;
    exports ru.study.chain.strategy;
    provides org.example.casino.GameMachine with ru.study.chain.PouchMachine;
    provides org.example.casino.HallStrategy with ru.study.chain.strategy.RegularVisitorStrategy;
}
