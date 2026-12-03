/**
 * Jak daleko hráč ve hře došel. Konstanty jsou seřazené podle postupu,
 * takže je lze porovnávat přes ordinal() (vyšší číslo = dál ve hře).
 */
public enum StavHry {
   ZACATEK,            // hra právě začala
   MA_KLIC,            // hráč má klíč
   ODEMKNUTE_DVERE,    // dveře pokoje jsou odemčené
   MA_KARTU,           // hráč má kolejní kartu
   HOTOVO              // hráč vyhrál
}
