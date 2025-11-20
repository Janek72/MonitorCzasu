import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class MonitorCzasu {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LocalDateTime startSesji = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        while (true) {
            System.out.println("\n--- Monitor czasu ---");
            System.out.println("1. Rozpocznij nową sesję");
            System.out.println("2. Zakończ sesję");
            System.out.println("3. Pokaż historię sesji");
            System.out.println("4. Wyjdź");
            System.out.print("Wybierz opcję: ");

            String wybor = scanner.nextLine();

            try {
                switch (wybor) {
                    case "1":
                        if (startSesji != null) {
                            throw new IllegalStateException("Sesja już trwa!");
                        }
                        startSesji = LocalDateTime.now();
                        System.out.println("Sesja rozpoczęta o: " + startSesji.format(formatter));
                        break;

                    case "2":
                        if (startSesji == null) {
                            throw new IllegalStateException("Nie rozpoczęto żadnej sesji!");
                        }
                        LocalDateTime koniec = LocalDateTime.now();
                        long minuty = Duration.between(startSesji, koniec).toMinutes();

                        try (FileWriter fw = new FileWriter("sesje.txt", true)) {
                            fw.write("[" + startSesji.format(formatter) + "] Sesja trwała: " + minuty + " minut\n");
                        }

                        System.out.println("Sesja zakończona. Czas trwania: " + minuty + " minut");
                        startSesji = null;
                        break;

                    case "3":
                        File plik = new File("sesje.txt");
                        if (!plik.exists()) {
                            plik.createNewFile();
                            System.out.println("Brak zapisanych sesji.");
                            break;
                        }

                        try (BufferedReader br = new BufferedReader(new FileReader(plik))) {
                            String linia;
                            boolean puste = true;

                            while ((linia = br.readLine()) != null) {
                                System.out.println(linia);
                                puste = false;
                            }

                            if (puste) {
                                System.out.println("Brak zapisanych sesji.");
                            }
                        }
                        break;

                    case "4":
                        System.out.println("Zamykanie programu...");
                        return;

                    default:
                        System.out.println("Niepoprawny wybór!");
                }
            } catch (IOException e) {
                System.out.println("Błąd pliku: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            } finally {
                System.out.println("Operacja zakończona.");
            }
        }
    }
}

