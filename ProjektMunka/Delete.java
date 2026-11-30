package ProjektMunka;

import java.io.File;
import java.io.IOException;

public class Delete {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Hiba: Hiányzik a gyökérkönyvtár elérési útja!");
            System.err.println("Használat: java Delete <konyvtar_utvonal>");
            System.exit(1);
        }

        File rootDir = new File(args[0]);

        if (!rootDir.exists()) {
            System.err.println("Hiba: A megadott elérési út nem létezik: " + args[0]);
            System.exit(1);
        }

        if (!rootDir.isDirectory()) {
            System.err.println("Hiba: A megadott elérési út nem egy könyvtár: " + args[0]);
            System.exit(1);
        }

        try {
            int deletedCount = deleteHtmlRecursive(rootDir.getCanonicalFile());
            System.out.println("Kész! Összesen " + deletedCount + " db HTML fájl törölve.");
        } catch (IOException e) {
               System.err.println("Hiba történt a törlés közben: " + e.getMessage());
               System.exit(1);
        }
    }

    private static int deleteHtmlRecursive(File currentDir) {
        System.out.println("Feldolgozás alatt: " + currentDir.getAbsolutePath());
        int deletedCount = 0;

        File[] entries = currentDir.listFiles();
        if (entries == null) {
            return 0;
        }

        for (File entry : entries) {
            if (entry.isDirectory()) {
                deletedCount += deleteHtmlRecursive(entry);
            } else if (entry.isFile() && entry.getName().toLowerCase().endsWith(".html")) {
                if (entry.delete()) {
                    deletedCount++;
                } else {
                    System.err.println("Nem sikerült törölni: " + entry.getAbsolutePath());
                }
            }
        }

        return deletedCount;
    }
}

