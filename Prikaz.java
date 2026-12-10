import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

public enum Prikaz {
    CHOD {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            //TODO: Osetreni nespravnych vstupu
            Lokace lokace = Lokace.zNazvu(parametry[0]); //cilovka
            if (lokace == null) return;
            if (!plan.getLokace().getSousedi().contains(lokace)) {
                System.out.println("Takova mistnost tu neni.");
            } else if (lokace.isZamceno()) {
                System.out.println("Tahle je lokace je momentalne zamcena.");
            } else {
                plan.setLokace(lokace);
            }
        }
    },
    PROZKOUMEJ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            Lokace lokace = plan.getLokace();
            if (parametry.length == 0) {
                System.out.println(lokace.getPopis());
                return;
            }
            Predmet predmet = Predmet.zNazvu(parametry[0], false);
            Objekt objekt = Objekt.zNazvu(parametry[0], false);
            if (predmet != null) {
                if (plan.getInventar().contains(predmet) || lokace.getPredmety().contains(predmet))
                    System.out.println(predmet.getPopis());
                else System.out.println("Nic takoveho tu neni.");
            } else if (objekt != null) {
                if (objekt.getPristupneZ() == plan.getLokace())
                    System.out.println(objekt.getPopis());
                else System.out.println("Nic takoveho tu neni.");
            }
            else System.out.println("Nic takoveho neznam.");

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
//        }
        }
    },

    VEZMI {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            Predmet predmet = Predmet.zNazvu(parametry[0]);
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
            Predmet predmet = Predmet.zNazvu(parametry[0]);
            if (predmet == null) return;
            if (!plan.poloz(predmet)) {
                System.out.println("Nic takového u sebe nemáš.");
            } else {
                System.out.println("Polozil jsi " + predmet.getNazev());
            }
        }
    },

    POUZIJ {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            Predmet predmet = Predmet.zNazvu(parametry[0]);
            if (predmet == null) return;
            Objekt objekt = Objekt.zNazvu(parametry[1]);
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
            Predmet predmet = Predmet.zNazvu(parametry[0]);
            if (predmet == null) return;
            if (!plan.getInventar().contains(predmet)) {
                System.out.println("Takový předmět u sebe nemáš.");
                return;
            }
            NPC postava = NPC.zNazvu(parametry[1]);
            if (postava == null) return;
            if (plan.getLokace() == postava.getLokace()) {
                postava.dej(plan, predmet);
            } else {
                System.out.println("Tahle postava tu neni");
            }
        }
    },

    MLUV {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            NPC postava = NPC.zNazvu(parametry[1]);
            if (postava == null) return;
            if (plan.getLokace() == postava.getLokace()) {
                postava.mluv(plan);
            } else {
                System.out.println("Tahle postava tu neni");
            }
        }
    },

    INVENTAR {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            if (plan.getInventar().isEmpty()) {
                System.out.println("Inventar je prazdny");
            }
            System.out.println("V inventari mas: ");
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
                System.out.println("Hra ulozena");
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
                System.out.println("Hra nactena");
            } catch (UlozeniException e) {
                System.out.println(e.getMessage());
            }
        }
    },

    KONEC {
        @Override
        public void proved(HerniPlan plan, String[] parametry) {
            System.out.println("Chces hru ulozit? y/n");
            Scanner scanner = new Scanner(System.in);
            String radek = scanner.nextLine().trim();
            if (radek.equals("y")) {
                ULOZ.proved(plan, parametry);
            } else if (!radek.equals("n")) {
                System.out.println("Neznam prikaz.");
                return;
            }
            System.exit(0);
        }
    };

    abstract public void proved(HerniPlan plan, String[] parametry);

    public static Prikaz zNazvu(String nazev) {
        try {
            return Prikaz.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
//            System.out.println("Tomu nerozumim. Napis pomoc");
            System.out.println("Tomu nerozumim. Napis napoveda");
        }
        return null;
    }
}