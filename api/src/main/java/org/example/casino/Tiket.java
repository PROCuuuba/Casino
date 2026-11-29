package org.example.casino;
// у каждого автомата свой тикет: свой id и свой цвет
public enum Tiket {
    BARKALOV("barkalov.gamble", "#e53935"),      // красный
    CHERNYH("chernixa.ludka", "#ef6c00"),        // оранжевый
    KORENTSOV("korentsov.pixel", "#b8860b"),     // золотой
    LARIN("larin.threerows", "#2e7d32"),         // зелёный
    MOGILEVTSEV("barkalov.lotto536", "#1e88e5"), // синий
    PUTILIN("putilin.pouches", "#8e24aa"),       // фиолетовый
    ORBITA("barkalov.orbita", "#00838f"),        // бирюзовый
    VARGANOV("varganov.bags", "#d81b60");        // розовый
    public final String id;
    public final String cvet;
    Tiket(String id, String cvet) {
        this.id = id;
        this.cvet = cvet;
    }
    // стиль кнопок обмена в цвет тикета
    public String knopka() {
        return "-fx-background-color: " + cvet + "; -fx-text-fill: white; -fx-font-weight: bold;";
    }
    // стиль надписи с количеством тикетов (цветная плашка)
    public String metka() {
        return "-fx-background-color: " + cvet + "; -fx-text-fill: white; -fx-font-weight: bold;"
                + " -fx-padding: 2 10 2 10; -fx-background-radius: 8;";
    }
}
