public class Zkouska {

    private String[] otazky = {"7 + 5 = ?", "9 * 3 = ?", "50 - 18 = ?"};
    private String[] vysledky = {"12", "27", "32"};
    private int index = 0;

    public String uvod() {
        return "Učitel ti dal zkoušku. Odpověz na 3 příklady.\n" + otazky[index];
    }

    public String odpovez(String text) {
        if (index >= otazky.length) {
            return "Zkoušku už máš hotovou.";
        }
        if (!text.trim().equals(vysledky[index])) {
            return "Špatně, zkus to znovu.";
        }
        index++;
        if (index >= otazky.length) {
            return "Správně! Zkouška je hotová.";
        }
        return "Správně!\n" + otazky[index];
    }

    public boolean jeHotova() {
        return index >= otazky.length;
    }

    // pro ukladani a nacitani hry: kolik prikladu je uz vyresenych
    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        if (index < 0 || index > otazky.length) {
            throw new IllegalArgumentException("Spatny postup ve zkousce");
        }
        this.index = index;
    }
}