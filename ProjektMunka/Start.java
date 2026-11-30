package ProjektMunka;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Start {

    public static void main(String[] args) {

        if (args.length < 1) {
            System.err.println("Hiba: Hiányzik a gyökérkönyvtár elérési útja!");
            System.err.println("Használat: java Main <konyvtar_utvonal>");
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

            processDirectory(rootDir.getCanonicalFile(), 0);
            System.out.println("Kész! A HTML fájlok sikeresen legenerálva.");
        } catch (IOException e) {
            System.err.println("Hiba történt a fájlok írása közben: " + e.getMessage());
            System.exit(1);
        }
    }

    /*
     Html generálós rész:
     */


    private static void processDirectory(File currentDir, int depth) throws IOException {
        System.out.println("Feldolgozás alatt: " + currentDir.getAbsolutePath());

        File[] entries = currentDir.listFiles();
        List<File> subDirs = new ArrayList<>();
        List<File> imageFiles = new ArrayList<>();

        if (entries != null) {
            for (File entry : entries) {
                if (entry.isDirectory()) {
                    subDirs.add(entry);
                } else if (entry.isFile() && isSupportedImage(entry.getName())) {
                        imageFiles.add(entry);
                }
            }
        }


        subDirs.sort(Comparator.comparing(File::getName));
        imageFiles.sort(Comparator.comparing(File::getName));

        // Az aktuális mappa index.html fájlja
        generateIndexHtml(currentDir, subDirs, imageFiles, depth);

        // Minden képhez saját html fájl
        for (int i = 0; i < imageFiles.size(); i++) {
            File currentImg = imageFiles.get(i);
            File prevImg = (i > 0) ? imageFiles.get(i - 1) : null;
            File nextImg = (i < imageFiles.size() - 1) ? imageFiles.get(i + 1) : null;

            generateImageHtml(currentDir, currentImg, prevImg, nextImg, depth);
        }

        // Alkönyvtárak feldolgozása
        for (File subDir : subDirs) {
            processDirectory(subDir, depth + 1);
        }
    }

    /*
      Ellenőrzés, hogy a fájl kiterjesztése .jpg, .jpeg vagy .png-e
     */

    private static boolean isSupportedImage(String fileName) {
        String lower = fileName.toLowerCase();
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png");
    }

    /*
     Visszaadja a fájlnév kiterjesztés nélküli részét .html végződéssel
     */

    private static String toHtmlFileName(String imageFileName) {
        int dotIndex = imageFileName.lastIndexOf('.');
        String baseName = (dotIndex > 0) ? imageFileName.substring(0, dotIndex) : imageFileName;
        return baseName + ".html";
    }

    /*
     Kiszámolja a relatív útvonalat a gyökér index.html-hez
     */

    private static String getStartPageRelativePath(int depth) {
        return "../".repeat(depth) + "index.html";
    }

    /*
     Legenerálja a könyvtár tartalmát összefogó index.html fájlt
     */

    private static void generateIndexHtml(File dir, List<File> subDirs, List<File> imageFiles, int depth) throws IOException {
        StringBuilder html = new StringBuilder();
        String startPageLink = getStartPageRelativePath(depth);

        html.append("<!DOCTYPE html>\n<html lang=\"hu\">\n<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <title>").append(dir.getName()).append("</title>\n");
        html.append("</head>\n<body>\n");

        // Start Page link a gyökérkönyvtárba
        html.append("    <h2><a href=\"").append(startPageLink).append("\">Start Page</a></h2>\n");
        html.append("    <hr>\n");

        // Könyvtárak listája
        html.append("    <h3>Directories:</h3>\n");
        html.append("    <ul>\n");
        if (depth > 0) {
            // Alkönyvtárból visszalépés a szülő könyvtárba
            html.append("        <li><a href=\"../index.html\">&lt;&lt;</a></li>\n");
        }
        for (File subDir : subDirs) {
            String dirName = subDir.getName();
            html.append("        <li><a href=\"").append(dirName).append("/index.html\">")
                        .append(dirName).append("</a></li>\n");
        }
        html.append("    </ul>\n");

        // Képek listája
        html.append("    <h3>Images:</h3>\n");
        html.append("    <ul>\n");
        for (File img : imageFiles) {
            String imgName = img.getName();
            String htmlName = toHtmlFileName(imgName);
            html.append("        <li><a href=\"").append(htmlName).append("\">")
                        .append(imgName).append("</a></li>\n");
        }
        html.append("    </ul>\n");

        html.append("</body>\n</html>\n");

        File indexFile = new File(dir, "index.html");
        Files.writeString(indexFile.toPath(), html.toString(), StandardCharsets.UTF_8);
    }

    /*
     Legenerálja az egyes képekhez tartozó megjelenítő html oldalt
     */

    private static void generateImageHtml(File dir, File currentImg, File prevImg, File nextImg, int depth) throws IOException {
        StringBuilder html = new StringBuilder();
        String startPageLink = getStartPageRelativePath(depth);
        String imgName = currentImg.getName();

        html.append("<!DOCTYPE html>\n<html lang=\"hu\">\n<head>\n");
        html.append("    <meta charset=\"UTF-8\">\n");
        html.append("    <title>").append(imgName).append("</title>\n");
        html.append("</head>\n<body>\n");

        // Start Page link
        html.append("    <h2><a href=\"").append(startPageLink).append("\">Start Page</a></h2>\n");
        html.append("    <hr>\n");

        // Visszalépés az aktuális mappa index.html oldalára (^^)
        html.append("    <p><a href=\"index.html\">^^</a></p>\n");

        // Léptető sáv
        html.append("    <p>\n");
        if (prevImg != null) {
            html.append("        <a href=\"").append(toHtmlFileName(prevImg.getName())).append("\">&lt;&lt;</a> \n");
        }
        html.append("        <strong>").append(imgName).append("</strong>\n");
        if (nextImg != null) {
            html.append("         <a href=\"").append(toHtmlFileName(nextImg.getName())).append("\">&gt;&gt;</a>\n");
        }
        html.append("    </p>\n");

        // Kép megjelenítése
        if (nextImg != null) {
            html.append("    <a href=\"").append(toHtmlFileName(nextImg.getName())).append("\">\n");
            html.append("        <img src=\"").append(imgName).append("\" alt=\"").append(imgName)
                    .append("\" style=\"max-height: 550px; max-width: 95%;\">\n");
            html.append("    </a>\n");
        } else {
            html.append("    <img src=\"").append(imgName).append("\" alt=\"").append(imgName)
                    .append("\" style=\"max-height: 550px; max-width: 95%;\">\n");
        }

        html.append("</body>\n</html>\n");

        File htmlFile = new File(dir, toHtmlFileName(imgName));
        Files.writeString(htmlFile.toPath(), html.toString(), StandardCharsets.UTF_8);
        }
    }


