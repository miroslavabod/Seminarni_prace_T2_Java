
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

public enum Prikaz {
    CHOD {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (parametry.length == 0) {
                System.out.println("Použití: chod <lokace>");
                return;
            }
            // nazev lokace muze mit vic slov (Pokoj 315), proto se spoji vsechna slova
            Lokace lokace = Lokace.zNazvu(spoj(parametry, 0, parametry.length));
            if (lokace == null) return;

            if (!plan.getLokace().jeSousedni(lokace)) {
                System.out.println("Taková místnost tu není.");
                return;
            }

            // turniket: s kolejni kartou se venku odemkne sam
            if (lokace == Lokace.VNEJSEK && plan.getInventar().contains(Predmet.KOLEJNI_KARTA)) {
                lokace.setZamceno(false);
                System.out.println("Přiložíš kartu k turniketu a projdeš.");
            }

            if (lokace.isZamceno()) {
                if (lokace == Lokace.VNEJSEK) {
                    System.out.println("Bez kolejní karty tě turniket nepustí.");
                } else {
                    System.out.println("Dveře jsou zamčené.");
                }
                return;
            }

            plan.setLokace(lokace);
            plan.vypisLokaci();
            // v ucebne zacina zkouska
            if (lokace == Lokace.UCEBNA) {
                System.out.println(plan.getZkouska().uvod());
            }
        }
    },
    PROZKOUMEJ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            Lokace lokace = plan.getLokace();
            if (parametry.length == 0) {
                plan.vypisLokaci();
                return;
            }
            String nazev = spoj(parametry, 0, parametry.length);
            Predmet predmet = Predmet.zNazvu(nazev, false);
            Objekt objekt = Objekt.zNazvu(nazev, false);
            if (predmet != null) {
                if (plan.getInventar().contains(predmet) || lokace.getPredmety().contains(predmet))
                    System.out.println(predmet.getPopis());
                else System.out.println("Nic takového tu není.");
            } else if (objekt != null) {
                if (objekt.getPristupneZ() == plan.getLokace())
                    System.out.println(objekt.getPopis());
                else System.out.println("Nic takového tu není.");
            }
            else System.out.println("Nic takového neznám.");

//            for (Predmet p : inventar) {
//                if (parametry[0].equals(p.getNazev())) {
//                    System.out.println(p.getPopis());
//                    return;
//                }
//            }
//            for (Predmet p : lokace.getPredmety()) {
//                if (parametry[0].equals(p.getNazev())) {
//                    System.out.println(p.getPopis());
//                    return;
//                }
//            }
//        }
        }
    },

    VEZMI {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (parametry.length == 0) {
                System.out.println("Použití: vezmi <predmet>");
                return;
            }
            String nazev = spoj(parametry, 0, parametry.length);
            // pevny objekt (dvere, turniket) se sebrat neda
            Objekt objekt = Objekt.zNazvu(nazev, false);
            if (objekt != null && objekt.getPristupneZ() == plan.getLokace()) {
                System.out.println("To si nevezmeš.");
                return;
            }
            Predmet predmet = Predmet.zNazvu(nazev);
            if (predmet == null) return;
//
//            Lokace lokace = plan.getLokace();
//
//            List<Predmet> inventar = plan.getInventar();
            plan.vezmi(predmet);
        }
    },

    POLOZ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (parametry.length == 0) {
                System.out.println("Použití: poloz <predmet>");
                return;
            }
            Predmet predmet = Predmet.zNazvu(spoj(parametry, 0, parametry.length));
            if (predmet == null) return;
            if (!plan.poloz(predmet)) {
                System.out.println("Nic takového u sebe nemáš.");
            } else {
                System.out.println("Položil jsi " + predmet.getNazev());
            }
        }
    },

    POUZIJ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (parametry.length < 2) {
                System.out.println("Použití: pouzij <predmet> <cil>");
                return;
            }
            // posledni slovo je cil, vsechna slova pred nim jsou nazev predmetu
            Predmet predmet = Predmet.zNazvu(spoj(parametry, 0, parametry.length - 1));
            if (predmet == null) return;
            Objekt objekt = Objekt.zNazvu(parametry[parametry.length - 1]);
            if (objekt == null) return;
            objekt.pouzijPredmet(plan, predmet);
        }
    },

    DEJ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (parametry.length < 2) {
                System.out.println("Použití: dej <predmet> <postava>");
                return;
            }
            // posledni slovo je postava, vsechna slova pred nim jsou nazev predmetu
            Predmet predmet = Predmet.zNazvu(spoj(parametry, 0, parametry.length - 1));
            if (predmet == null) return;
            if (!plan.getInventar().contains(predmet)) {
                System.out.println("Takový předmět u sebe nemáš.");
                return;
            }
            NPC postava = NPC.zNazvu(parametry[parametry.length - 1]);
            if (postava == null) return;
            if (plan.getLokace() == postava.getLokace()) {
                postava.dej(plan, predmet);
            } else {
                System.out.println("Tahle postava tu není.");
            }
        }
    },

    MLUV {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (parametry.length == 0) {
                System.out.println("Použití: mluv <postava>");
                return;
            }
            NPC postava = NPC.zNazvu(spoj(parametry, 0, parametry.length));
            if (postava == null) return;
            if (plan.getLokace() == postava.getLokace()) {
                postava.mluv(plan);
            } else {
                System.out.println("Tahle postava tu není.");
            }
        }
    },

    // odpoved na priklad ve zkousce, funguje jen v ucebne
    ODPOVEZ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (plan.getLokace() != Lokace.UCEBNA) {
                System.out.println("Tady žádná zkouška není.");
                return;
            }
            if (parametry.length == 0) {
                System.out.println("Použití: odpovez <vysledek>");
                return;
            }
            Zkouska zkouska = plan.getZkouska();
            System.out.println(zkouska.odpovez(parametry[0]));
            // po posledni spravne odpovedi hra konci vyhrou
            if (zkouska.jeHotova()) {
                System.out.println("Zkoušku máš hotovou a stihl jsi ji. VÝHRA!");
                plan.setStav(StavHry.HOTOVO);
            }
        }
    },

    INVENTAR {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (plan.getInventar().isEmpty()) {
                System.out.println("Inventář je prázdný");
            }
            System.out.println("V inventáři máš:");
            for (Predmet p : plan.getInventar()) {
                System.out.println("- " + p.getNazev());
            }
        }
    },

    NAPOVEDA {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            System.out.println(" Dostupné příkazy:\n" +
                    "                - chod <lokalita>\n" +
                    "                - prozkoumej [vec]\n" +
                    "                - vezmi <predmet>\n" +
                    "                - poloz <predmet>\n" +
                    "                - pouzij <predmet> <cil>\n" +
                    "                - dej <predmet> <postava>\n" +
                    "                - mluv <postava>\n" +
                    "                - odpovez <vysledek>\n" +
                    "                - inventar\n" +
                    "                - napoveda\n" +
                    "                - uloz <nazev>\n" +
                    "                - nahraj <nazev>\n" +
                    "                - konec");
        }
    },

    ULOZ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            try {
                Ulozeni.uloz(plan, "hra.txt");
                System.out.println("Hra uložena");
            } catch (UlozeniException e) {
                System.out.println(e.getMessage());
            }
        }
    },

    NAHRAJ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            try {
                Ulozeni.nahraj(plan, "hra.txt");
                System.out.println("Hra načtena");
            } catch (UlozeniException e) {
                System.out.println(e.getMessage());
            }
        }
    },

    KONEC {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            System.out.println("Chceš hru uložit? y/n");
            Scanner scanner = HerniSmycka.scanner;
            // kdyz vstup skoncil, bere se to jako "n" (neukladat)
            String radek = scanner.hasNextLine() ? scanner.nextLine().trim() : "n";
            if (radek.equals("y")) {
                ULOZ.proved(plan, parametry);
            } else if (!radek.equals("n")) {
                System.out.println("Neznám příkaz.");
                return;
            }
            System.exit(0);
        }
    };

    abstract public void proved(HerniPlan plan, String[] parametry);

    // spoji slova od indexu "od" po index "do" (bez nej) do jednoho textu: {"pokoj", "315"} -> "pokoj 315"
    private static String spoj(String[] slova, int od, int do_) {
        return String.join(" ", java.util.Arrays.copyOfRange(slova, od, do_));
    }

    public static Prikaz zNazvu(String nazev) {
        try {
            return Prikaz.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
//            System.out.println("Tomu nerozumim. Napis pomoc");
            System.out.println("Tomu nerozumím. Napiš napoveda.");
        }
        return null;
    }
}
