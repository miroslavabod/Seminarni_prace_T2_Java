/**
 * Všechny hlášky hry na jednom místě, česky a ve stejném stylu. Ostatní třídy
 * (příkazy, postavy, ukládání) mají používat tyto konstanty, ne vlastní texty.
 * Znění vychází z Game Design Dokumentu.
 */
public final class Texty {

   private Texty() {
   }

   // ----- začátek a konec hry -----
   public static final String NAZEV_HRY = "ÚTĚK Z KOLEJE";
   public static final String UVOD = "Probudil ses zamčený v pokoji a za hodinu máš zkoušku. Dostaň se ven!";
   public static final String VSTUP_TURNIKETEM = "Přiložíš kartu k turniketu a projdeš.";
   public static final String KONEC = "Hra byla ukončena.";
   public static final String HRA_SKONCILA = "Hra už skončila.";

   // ----- pohyb -----
   public static final String NEDOSTANES_SE = "Tam se odtud nedostaneš.";
   public static final String DVERE_ZAMCENE = "Dveře jsou zamčené.";
   public static final String TURNIKET_NEPUSTI = "Bez kolejní karty tě turniket nepustí.";

   // ----- předměty -----
   public static final String NIC_TU_NENI = "Nic takového tu není.";
   public static final String NIC_U_SEBE = "Nic takového u sebe nemáš.";
   public static final String NEVEZMES = "To si nevezmeš.";
   public static final String NEMAS_NIC = "Nemáš u sebe nic.";
   public static final String NEJDE = "To nejde.";
   public static final String DVERE_ODEMCENY = "Odemkl jsi dveře.";

   // ----- postavy -----
   public static final String NIKDO_TU_NENI = "Nikdo takový tu není.";
   public static final String NECHCI = "Tohle nechci.";
   public static final String ADAM_PRED_VYMENOU = "Adam: „Kartu mám, ale bez energeťáku nevstanu. Přines mi ho.“";
   public static final String ADAM_PO_VYMENE = "Adam: „Díky, hodně štěstí u zkoušky!“";
   public static final String ADAM_VYMENA = "Adam si vzal energeťák. Dostal jsi kolejní kartu.";
   public static final String VRATNA_BEZ_KARTY = "Vrátná: „Bez kolejní karty tě ven nepustím.“";
   public static final String VRATNA_S_KARTOU = "Vrátná: „Tak šup, ať to stihneš.“";

   // ----- příkazy a ukládání -----
   public static final String NEROZUMIM = "Tomu nerozumím. Napiš napoveda.";
   public static final String ULOZENA_HRA_NEEXISTUJE = "Uložená hra neexistuje.";
   public static final String ULOZENA_HRA_POSKOZENA = "Soubor s uloženou hrou je poškozený.";
   public static final String ULOZENI_SELHALO = "Nepodařilo se uložit hru.";
}
