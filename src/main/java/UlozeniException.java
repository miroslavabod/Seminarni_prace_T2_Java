/** Chyba při ukládání nebo načítání hry; zpráva je určená hráči. */
public class UlozeniException extends Exception {
    // verze třídy pro serializaci (jen aby překladač nevaroval)
    private static final long serialVersionUID = 1L;

    /** @param zprava text chyby, který se zobrazí hráči */
    public UlozeniException(String zprava) {
        super(zprava);
    }
}
