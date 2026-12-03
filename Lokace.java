POKOJ_315("Pokoj 315", "Tvuj pokoj. Neustlana postel, stul a dvere na chodbu."),
KOUPELNA("Koupelna", "Mala koupelna se sprchou a zrcadlem."),
CHODBA("Chodba", "Chodba ve 3. patre. Na konci jsou schody dolu k vratnici."),
IZBA_314("Pokoj 314", "Zatmaveny pokoj, na stole krabice od pizzy."),
VRATNICE("Vratnice", "Hala v prizemi. Za okynkem sedi vratna, u vychodu je turniket."),
VNEJSEK("Venku", "Jsi venku a zkousku stihnes. VYHRA!");


private final String nazev;
private final String popis;


Lokace(String nazev, String popis) {
    this.nazev = nazev;
    this.popis = popis;
}


public String getNazev() {


    return nazev;
}


public String getPopis() {
    return popis;
}


// Kontrola, jestli jsou dve lokality sousedni(podminky prochodu)
// ಥ_ಥ
public boolean jeSousedni(Lokace cil) {
    switch (this) {
        case POKOJ_315:
            return cil == KOUPELNA || cil == CHODBA;


        case KOUPELNA:
            return cil == POKOJ_315;


        case CHODBA:
            return cil == POKOJ_315
                    || cil == IZBA_314
                    || cil == VRATNICE;


        case IZBA_314:
            return cil == CHODBA;


        case VRATNICE:
            return cil == CHODBA || cil == VNEJSEK;
        case VNEJSEK:
            return cil == VRATNICE;


        default:
            return false;
    }
}



    }
