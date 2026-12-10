import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Spuštění hry v konzoli (čeština funguje bez ohledu na výchozí kódování systému). */
public class Main {
   public static void main(String[] args) {
       System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
       new HerniSmycka().spust(new Scanner(System.in, StandardCharsets.UTF_8));
   }
}
