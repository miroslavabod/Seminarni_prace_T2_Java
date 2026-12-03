public enum Prikazy {
    CHOD("chod"),
    PROZKOUMEJ("prozkoumej"),
    VEZMI("vezmi"),
    POLOZ("poloz"),
    POUZIJ("pouzij"),
    DEJ("dej"),
    MLUV("mluv"),
    INVENTAR("inventar"),
    NAPOVEDA("napoveda"),
    ULOZ("uloz"),
    NAHRAJ("nahraj"),
    KONEC("konec");

    private final String klicoveSlovo;

    Prikazy(String klicoveSlovo) {
        this.klicoveSlovo = klicoveSlovo;
    }

    public String getKlicoveSlovo() {
        return klicoveSlovo;
    }
}