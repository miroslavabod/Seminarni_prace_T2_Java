import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Všechny příkazy hry. Každý příkaz je konstanta, která v metodě proved udělá,
 * co má, a vrátí text k vypsání (vypisuje až herní smyčka, takže jde hra testovat).
 * Parametry jsou slova za příkazem, už bez diakritiky a malými písmeny.
 */
public enum Prikaz {
    CHOD {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            if (parametry.length == 0) {
                return "Kam chceš jít? Napiš například: chod chodba";
            }
            HerniPlan plan = smycka.getPlan();
            Lokace cil = Lokace.najdi(spoj(parametry, 0, parametry.length));
            // cíl nesousedí, dveře jsou zamčené nebo turniket nepustí
            String chyba = plan.proverPruchod(cil);
            if (chyba != null) {
                return chyba;
            }
            // vstup ven přes turniket je výhra
            if (cil == Lokace.VENKU) {
                return smycka.getPrubeh().vstupVenku();
            }
            plan.setLokace(cil);
            return smycka.popisLokace();
        }
    },

    PROZKOUMEJ {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            HerniPlan plan = smycka.getPlan();
            if (parametry.length == 0) {
                return smycka.popisLokace();
            }
            String text = spoj(parametry, 0, parametry.length);
            Predmet predmet = Predmet.najdi(text);
            // předmět musí ležet v lokaci nebo být v inventáři
            if (predmet != null && (plan.jeVLokaci(plan.getLokace(), predmet) || plan.getInventar().contains(predmet))) {
                return predmet.getPopis();
            }
            Objekt objekt = Objekt.najdi(text);
            if (objekt != null && objekt.getPristupneZ() == plan.getLokace()) {
                return objekt.getPopis(plan);
            }
            return Texty.NIC_TU_NENI;
        }
    },

    VEZMI {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            if (parametry.length == 0) {
                return "Co chceš vzít? Napiš například: vezmi klic";
            }
            HerniPlan plan = smycka.getPlan();
            String text = spoj(parametry, 0, parametry.length);
            // dveře a turniket jsou pevné objekty
            Objekt objekt = Objekt.najdi(text);
            if (objekt != null && objekt.getPristupneZ() == plan.getLokace()) {
                return Texty.NEVEZMES;
            }
            Predmet predmet = Predmet.najdi(text);
            String chyba = plan.seber(predmet);
            if (chyba != null) {
                return chyba;
            }
            if (predmet == Predmet.KLIC && plan.getStav() == StavHry.ZACATEK) {
                plan.setStav(StavHry.MA_KLIC);
            }
            return "Vzal sis: " + predmet.getNazev().toLowerCase(Locale.ROOT) + ".";
        }
    },

    POLOZ {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            if (parametry.length == 0) {
                return "Co chceš položit? Napiš například: poloz klic";
            }
            Predmet predmet = Predmet.najdi(spoj(parametry, 0, parametry.length));
            if (predmet == null || !smycka.getPlan().polozNaZem(predmet)) {
                return Texty.NIC_U_SEBE;
            }
            return "Položil jsi: " + predmet.getNazev().toLowerCase(Locale.ROOT) + ".";
        }
    },

    POUZIJ {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            if (parametry.length < 2) {
                return "Napiš, co a na co chceš použít, například: pouzij klic dvere";
            }
            HerniPlan plan = smycka.getPlan();
            // poslední slovo je cíl, vše před ním je předmět (může mít víc slov)
            Predmet predmet = Predmet.najdi(spoj(parametry, 0, parametry.length - 1));
            if (predmet == null || !plan.getInventar().contains(predmet)) {
                return Texty.NIC_U_SEBE;
            }
            Objekt objekt = Objekt.najdi(parametry[parametry.length - 1]);
            if (objekt == null) {
                return Texty.NEJDE;
            }
            return objekt.pouzijPredmet(plan, smycka.getPrubeh(), predmet);
        }
    },

    DEJ {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            if (parametry.length < 2) {
                return "Napiš, co a komu chceš dát, například: dej energetak adam";
            }
            HerniPlan plan = smycka.getPlan();
            // poslední slovo je postava, vše před ním je předmět
            Predmet predmet = Predmet.najdi(spoj(parametry, 0, parametry.length - 1));
            if (predmet == null || !plan.getInventar().contains(predmet)) {
                return Texty.NIC_U_SEBE;
            }
            NPC postava = NPC.najdi(parametry[parametry.length - 1]);
            if (postava == null || postava.getLokace() != plan.getLokace()) {
                return Texty.NIKDO_TU_NENI;
            }
            return postava.dej(plan, predmet);
        }
    },

    MLUV {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            if (parametry.length == 0) {
                return "S kým chceš mluvit? Napiš například: mluv adam";
            }
            NPC postava = NPC.najdi(spoj(parametry, 0, parametry.length));
            if (postava == null || postava.getLokace() != smycka.getPlan().getLokace()) {
                return Texty.NIKDO_TU_NENI;
            }
            return postava.mluv(smycka.getPlan());
        }
    },

    INVENTAR {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            HerniPlan plan = smycka.getPlan();
            if (plan.getInventar().isEmpty()) {
                return Texty.NEMAS_NIC;
            }
            return "Máš u sebe: " + String.join(", ", plan.getInventar().stream()
                    .map(p -> p.getNazev().toLowerCase(Locale.ROOT))
                    .toList());
        }
    },

    NAPOVEDA {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            return String.join("\n",
                    "Příkazy:",
                    "  chod <lokalita>           přesun do sousední lokality (např. chod chodba)",
                    "  prozkoumej [věc]          popis lokality, nebo věci v lokalitě či inventáři",
                    "  vezmi <předmět>           vezme předmět do inventáře",
                    "  poloz <předmět>           položí předmět z inventáře",
                    "  pouzij <předmět> <cíl>    použije předmět na cíl (např. pouzij klic dvere)",
                    "  dej <předmět> <postava>   dá předmět postavě (např. dej energetak adam)",
                    "  mluv <postava>            promluví si s postavou (např. mluv adam)",
                    "  inventar                  vypíše, co máš u sebe",
                    "  napoveda                  vypíše tento seznam příkazů",
                    "  uloz <název>              uloží rozehranou hru (např. uloz hra1)",
                    "  nahraj <název>            načte uloženou hru",
                    "  konec                     ukončí hru bez uložení");
        }
    },

    ULOZ {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            String nazev = nazevUlozeni(parametry);
            if (nazev == null) {
                return "Napiš název uložené hry (jen písmena, čísla, _ a -), například: uloz hra1";
            }
            try {
                Ulozeni.uloz(smycka.getPlan(), smycka.soubor(nazev));
                return "Hra byla uložena jako „" + nazev + "“.";
            } catch (UlozeniException e) {
                return e.getMessage();
            }
        }
    },

    NAHRAJ {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            String nazev = nazevUlozeni(parametry);
            if (nazev == null) {
                return "Napiš název uložené hry (jen písmena, čísla, _ a -), například: nahraj hra1";
            }
            try {
                Ulozeni.nahraj(smycka.getPlan(), smycka.soubor(nazev));
                return "Hra byla načtena.\n\n" + smycka.popisLokace();
            } catch (UlozeniException e) {
                // hra pokračuje beze změny
                return e.getMessage();
            }
        }
    },

    KONEC {
        @Override
        public String proved(HerniSmycka smycka, String[] parametry) {
            // hra skončí okamžitě a nic se neukládá
            return smycka.getPrubeh().ukonci();
        }
    };

    // název uložené hry smí mít jen malá písmena bez diakritiky, čísla, _ a -
    private static final Pattern PLATNY_NAZEV = Pattern.compile("[a-z0-9_-]+");

    /** Provede příkaz a vrátí text, který se má hráči vypsat. */
    public abstract String proved(HerniSmycka smycka, String[] parametry);

    /** Najde příkaz podle prvního slova od hráče (bez diakritiky a velkých písmen), jinak vrátí null. */
    public static Prikaz najdi(String slovo) {
        String hledany = Text.normalizuj(slovo).toUpperCase(Locale.ROOT);
        for (Prikaz p : values()) {
            if (p.name().equals(hledany)) {
                return p;
            }
        }
        return null;
    }

    // spojí slova od indexu od do indexu do (bez do) do jednoho textu
    private static String spoj(String[] slova, int od, int doIndex) {
        return String.join(" ", Arrays.copyOfRange(slova, od, doIndex));
    }

    // vrátí platný název uložené hry z parametrů, jinak null (chrání před cestami typu ../x)
    private static String nazevUlozeni(String[] parametry) {
        if (parametry.length != 1 || !PLATNY_NAZEV.matcher(parametry[0]).matches()) {
            return null;
        }
        return parametry[0];
    }
}
