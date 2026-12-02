module org.example.casino.api {
    requires transitive javafx.controls;
    requires javafx.media;

    exports org.example.casino;

    uses org.example.casino.HallStrategy;
}