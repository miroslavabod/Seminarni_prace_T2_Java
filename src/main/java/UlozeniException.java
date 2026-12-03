/** Chyba při ukládání nebo načítání hry; zpráva je určená hráči. */
public class UlozeniException extends Exception {
    private static final long serialVersionUID = 1L;

    public UlozeniException(String zprava) {
        super(zprava);
    }
}
