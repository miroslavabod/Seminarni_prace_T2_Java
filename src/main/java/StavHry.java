/**
 * Jak daleko hráč ve hře došel. Konstanty jsou seřazené podle postupu,
 * takže je lze porovnávat přes ordinal() (vyšší číslo = dál ve hře).
 */
public enum StavHry {
   ZACATEK,            // hra právě začala
   MA_KLIC,            // hráč má klíč
   ODEMKNUTE_DVERE,    // dveře pokoje jsou odemčené
   MA_KARTU,           // hráč dostal od Adama kolejní kartu (Adam dostal energeťák)
   HOTOVO;             // hráč vyhrál


   /** Vrátí true, když hra došla alespoň do stavu {@code jiny}. */
   public boolean jeAspon(StavHry jiny) {
       return ordinal() >= jiny.ordinal();
   }
}
