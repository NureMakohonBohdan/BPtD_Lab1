package deslab;

import java.util.Scanner;

public class Main {

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println();
            System.out.println("=== DES Lab ===");
            System.out.println("1 - Зашифрувати один 64-бітний блок (HEX)");
            System.out.println("2 - Розшифрувати один 64-бітний блок (HEX)");
            System.out.println("3 - Зашифрувати текст (рядок) -> HEX");
            System.out.println("4 - Розшифрувати текст з HEX");
            System.out.println("0 - Вихід");
            System.out.print("Ваш вибір: ");

            String choice = in.nextLine().trim();

            switch (choice) {
                case "1" -> encryptOneBlock();
                case "2" -> decryptOneBlock();
                case "3" -> encryptText();
                case "4" -> decryptText();
                case "0" -> {
                    System.out.println("До побачення!");
                    return;
                }
                default -> System.out.println("Невірний вибір, спробуйте ще раз.");
            }
        }
    }

    // ----- Робота з одним блоком -----

    private static void encryptOneBlock() {
        System.out.print("Введіть 16-символьний HEX-блок (64 біти): ");
        String plainHex = in.nextLine().trim();

        String keyHex = readKeyHex();

        String cipherHex = DES.encryptBlockHex(plainHex, keyHex);
        System.out.println("Зашифрований блок: " + cipherHex);
    }

    private static void decryptOneBlock() {
        System.out.print("Введіть 16-символьний HEX-блок (64 біти) (шифротекст): ");
        String cipherHex = in.nextLine().trim();

        String keyHex = readKeyHex();

        String plainHex = DES.decryptBlockHex(cipherHex, keyHex);
        System.out.println("Розшифрований блок: " + plainHex);
    }

    // ----- Робота з текстом -----

    private static void encryptText() {
        System.out.print("Введіть текст для шифрування: ");
        String text = in.nextLine();

        String keyHex = readKeyHex();

        String cipherHex = DES.encryptTextToHex(text, keyHex);
        System.out.println("Зашифрований текст (HEX):");
        System.out.println(cipherHex);
    }

    private static void decryptText() {
        System.out.print("Введіть HEX-рядок (кратний 16 символам): ");
        String cipherHex = in.nextLine().trim();

        String keyHex = readKeyHex();

        String text = DES.decryptTextFromHex(cipherHex, keyHex);
        System.out.println("Розшифрований текст:");
        System.out.println(text);
    }

    // ----- Ввід ключа з перевіркою на слабкі ключі -----

    private static String readKeyHex() {
        String keyHex;
        while (true) {
            System.out.print("Введіть 16-символьний HEX-ключ (64 біти): ");
            keyHex = in.nextLine().trim();

            if (DES.isWeakKeyHex(keyHex)) {
                System.out.println("⚠ Цей ключ є СЛАБКИМ для DES. Введіть інший ключ.");
            } else {
                break;
            }
        }
        return keyHex;
    }
}
