<<<<<<< HEAD
Tým 2

Jména: Jaroslav, Myroslava, Andrii


Konflikt

sh-5.3$ git switch maven-a-testy
Switched to branch 'maven-a-testy'
Your branch is up to date with 'origin/maven-a-testy'.
sh-5.3$ sed -i 's/Malá koupelna se sprchou a zrcadlem\./Koupelna z větve maven-a-testy./' src/main/java/Lokace.java
sh-5.3$ git commit -am "Jiná změna popisu koupelny"
[maven-a-testy 62ab373] Jiná změna popisu koupelny
 1 file changed, 1 insertion(+), 1 deletion(-)
sh-5.3$ git merge uprava-popisu
Auto-merging src/main/java/Lokace.java
CONFLICT (content): Merge conflict in src/main/java/Lokace.java
Automatic merge failed; fix conflicts and then commit the result.

Vyřešení konfliktu:
Revert editoru: Než soubor otevřete, v záložce Lokace.java udělejte File → Revert File. Pak se v editoru ukáže konflikt se značkami <<<<<<<.
Volba verze: Nad konfliktem klikněte na Accept Both Changes, nebo si nechte jednu verzi řádku. Značky <<<<<<<, ======= a >>>>>>> musí zmizet.
Uložení: Soubor uložte pomocí Ctrl+S (tečka u záložky zmizí).
=======
Tým 2 

Jména:
Jaroslav
Myroslava
Andrii
>>>>>>> clovek-c
