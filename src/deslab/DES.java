package deslab;

import java.util.Arrays;
import java.nio.charset.StandardCharsets;


public class DES {

    // 1) Таблиці DES (IP, IP_INV, E, P, PC1, PC2, SHIFTS, SBOXES)

    // === Початкова перестановка IP ===
    private static final int[] IP = {
            58, 50, 42, 34, 26, 18, 10, 2,
            60, 52, 44, 36, 28, 20, 12, 4,
            62, 54, 46, 38, 30, 22, 14, 6,
            64, 56, 48, 40, 32, 24, 16, 8,
            57, 49, 41, 33, 25, 17, 9, 1,
            59, 51, 43, 35, 27, 19, 11, 3,
            61, 53, 45, 37, 29, 21, 13, 5,
            63, 55, 47, 39, 31, 23, 15, 7
    };

    // === Кінцева перестановка IP^-1 ===
    private static final int[] IP_INV = {
            40, 8, 48, 16, 56, 24, 64, 32,
            39, 7, 47, 15, 55, 23, 63, 31,
            38, 6, 46, 14, 54, 22, 62, 30,
            37, 5, 45, 13, 53, 21, 61, 29,
            36, 4, 44, 12, 52, 20, 60, 28,
            35, 3, 43, 11, 51, 19, 59, 27,
            34, 2, 42, 10, 50, 18, 58, 26,
            33, 1, 41, 9, 49, 17, 57, 25
    };

    // === Розширення E (32 -> 48 біт) ===
    private static final int[] E = {
            32, 1, 2, 3, 4, 5,
            4, 5, 6, 7, 8, 9,
            8, 9, 10, 11, 12, 13,
            12, 13, 14, 15, 16, 17,
            16, 17, 18, 19, 20, 21,
            20, 21, 22, 23, 24, 25,
            24, 25, 26, 27, 28, 29,
            28, 29, 30, 31, 32, 1
    };

    // === Перестановка P (32 біт) ===
    private static final int[] P = {
            16, 7, 20, 21,
            29, 12, 28, 17,
            1, 15, 23, 26,
            5, 18, 31, 10,
            2, 8, 24, 14,
            32, 27, 3, 9,
            19, 13, 30, 6,
            22, 11, 4, 25
    };

    // === PC-1 (відбір 56 біт з ключа 64 біт) ===
    private static final int[] PC1 = {
            57, 49, 41, 33, 25, 17, 9,
            1, 58, 50, 42, 34, 26, 18,
            10, 2, 59, 51, 43, 35, 27,
            19, 11, 3, 60, 52, 44, 36,
            63, 55, 47, 39, 31, 23, 15,
            7, 62, 54, 46, 38, 30, 22,
            14, 6, 61, 53, 45, 37, 29,
            21, 13, 5, 28, 20, 12, 4
    };

    // === PC-2 (відбір 48 біт з 56-бітного C||D) ===
    private static final int[] PC2 = {
            14, 17, 11, 24, 1, 5,
            3, 28, 15, 6, 21, 10,
            23, 19, 12, 4, 26, 8,
            16, 7, 27, 20, 13, 2,
            41, 52, 31, 37, 47, 55,
            30, 40, 51, 45, 33, 48,
            44, 49, 39, 56, 34, 53,
            46, 42, 50, 36, 29, 32
    };

    // === Кількість циклічних зсувів для кожного раунду ===
    private static final int[] SHIFTS = {
            1, 1, 2, 2,
            2, 2, 2, 2,
            1, 2, 2, 2,
            2, 2, 2, 1
    };

    // === S-бокси ===
    private static final int[][][] SBOXES = {
            {   // S1
                    {14, 4, 13, 1, 2, 15, 11, 8, 3, 10, 6, 12, 5, 9, 0, 7},
                    {0, 15, 7, 4, 14, 2, 13, 1, 10, 6, 12, 11, 9, 5, 3, 8},
                    {4, 1, 14, 8, 13, 6, 2, 11, 15, 12, 9, 7, 3, 10, 5, 0},
                    {15, 12, 8, 2, 4, 9, 1, 7, 5, 11, 3, 14, 10, 0, 6, 13}
            },
            {   // S2
                    {15, 1, 8, 14, 6, 11, 3, 4, 9, 7, 2, 13, 12, 0, 5, 10},
                    {3, 13, 4, 7, 15, 2, 8, 14, 12, 0, 1, 10, 6, 9, 11, 5},
                    {0, 14, 7, 11, 10, 4, 13, 1, 5, 8, 12, 6, 9, 3, 2, 15},
                    {13, 8, 10, 1, 3, 15, 4, 2, 11, 6, 7, 12, 0, 5, 14, 9}
            },
            {   // S3
                    {10, 0, 9, 14, 6, 3, 15, 5, 1, 13, 12, 7, 11, 4, 2, 8},
                    {13, 7, 0, 9, 3, 4, 6, 10, 2, 8, 5, 14, 12, 11, 15, 1},
                    {13, 6, 4, 9, 8, 15, 3, 0, 11, 1, 2, 12, 5, 10, 14, 7},
                    {1, 10, 13, 0, 6, 9, 8, 7, 4, 15, 14, 3, 11, 5, 2, 12}
            },
            {   // S4
                    {7, 13, 14, 3, 0, 6, 9, 10, 1, 2, 8, 5, 11, 12, 4, 15},
                    {13, 8, 11, 5, 6, 15, 0, 3, 4, 7, 2, 12, 1, 10, 14, 9},
                    {10, 6, 9, 0, 12, 11, 7, 13, 15, 1, 3, 14, 5, 2, 8, 4},
                    {3, 15, 0, 6, 10, 1, 13, 8, 9, 4, 5, 11, 12, 7, 2, 14}
            },
            {   // S5
                    {2, 12, 4, 1, 7, 10, 11, 6, 8, 5, 3, 15, 13, 0, 14, 9},
                    {14, 11, 2, 12, 4, 7, 13, 1, 5, 0, 15, 10, 3, 9, 8, 6},
                    {4, 2, 1, 11, 10, 13, 7, 8, 15, 9, 12, 5, 6, 3, 0, 14},
                    {11, 8, 12, 7, 1, 14, 2, 13, 6, 15, 0, 9, 10, 4, 5, 3}
            },
            {   // S6
                    {12, 1, 10, 15, 9, 2, 6, 8, 0, 13, 3, 4, 14, 7, 5, 11},
                    {10, 15, 4, 2, 7, 12, 9, 5, 6, 1, 13, 14, 0, 11, 3, 8},
                    {9, 14, 15, 5, 2, 8, 12, 3, 7, 0, 4, 10, 1, 13, 11, 6},
                    {4, 3, 2, 12, 9, 5, 15, 10, 11, 14, 1, 7, 6, 0, 8, 13}
            },
            {   // S7
                    {4, 11, 2, 14, 15, 0, 8, 13, 3, 12, 9, 7, 5, 10, 6, 1},
                    {13, 0, 11, 7, 4, 9, 1, 10, 14, 3, 5, 12, 2, 15, 8, 6},
                    {1, 4, 11, 13, 12, 3, 7, 14, 10, 15, 6, 8, 0, 5, 9, 2},
                    {6, 11, 13, 8, 1, 4, 10, 7, 9, 5, 0, 15, 14, 2, 3, 12}
            },
            {   // S8
                    {13, 2, 8, 4, 6, 15, 11, 1, 10, 9, 3, 14, 5, 0, 12, 7},
                    {1, 15, 13, 8, 10, 3, 7, 4, 12, 5, 6, 11, 0, 14, 9, 2},
                    {7, 11, 4, 1, 9, 12, 14, 2, 0, 6, 10, 13, 15, 3, 5, 8},
                    {2, 1, 14, 7, 4, 10, 8, 13, 15, 12, 9, 0, 3, 5, 6, 11}
            }
    };

    // --- ПУБЛІЧНІ МЕТОДИ ДЛЯ Main ---

    public static String encryptBlockHex(String plainHex, String keyHex) {
        int[] block = hexToBits64(plainHex);
        int[] key = hexToBits64(keyHex);

        int[][] subkeys = generateSubkeys(key);
        int[] cipherBits = encryptBlock(block, subkeys);
        return bitsToHex(cipherBits);
    }

    public static String decryptBlockHex(String cipherHex, String keyHex) {
        int[] block = hexToBits64(cipherHex);
        int[] key = hexToBits64(keyHex);

        int[][] subkeys = generateSubkeys(key);
        // Для дешифрування використовуємо ключі у зворотному порядку
        reverseSubkeys(subkeys);
        int[] plainBits = encryptBlock(block, subkeys);
        return bitsToHex(plainBits);
    }

    //Шифрує довільний текст (UTF-8) у режимі ECB.
    //Результат: великий HEX-рядок (по 16 HEX-символів на кожен блок 8 байт).
    //Використовується простий PKCS#5 padding.

    public static String encryptTextToHex(String text, String keyHex) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);

        // PKCS#5 padding до кратності 8 байтам
        int pad = 8 - (data.length % 8);
        if (pad == 0) pad = 8;
        byte[] padded = Arrays.copyOf(data, data.length + pad);
        for (int i = data.length; i < padded.length; i++) {
            padded[i] = (byte) pad;
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < padded.length; i += 8) {
            // 8 байт -> 16 HEX-символів
            StringBuilder blockHex = new StringBuilder();
            for (int j = 0; j < 8; j++) {
                int v = padded[i + j] & 0xFF;
                blockHex.append(String.format("%02X", v));
            }
            String cipherBlock = encryptBlockHex(blockHex.toString(), keyHex);
            result.append(cipherBlock);
        }

        return result.toString();
    }

    //Розшифровує текст, зашифрований методом encryptTextToHex.
    // На вхід подається HEX-рядок, довжина якого кратна 16.

    public static String decryptTextFromHex(String cipherHex, String keyHex) {
        if (cipherHex.length() % 16 != 0) {
            throw new IllegalArgumentException("Довжина HEX-рядка має бути кратною 16 (кожен блок = 16 HEX-символів)");
        }

        int blocks = cipherHex.length() / 16;
        byte[] allBytes = new byte[blocks * 8];
        int byteIndex = 0;

        for (int b = 0; b < blocks; b++) {
            String blockHex = cipherHex.substring(b * 16, (b + 1) * 16);
            String plainBlockHex = decryptBlockHex(blockHex, keyHex);

            // 16 HEX-символів -> 8 байт
            for (int i = 0; i < 16; i += 2) {
                int v = Integer.parseInt(plainBlockHex.substring(i, i + 2), 16);
                allBytes[byteIndex++] = (byte) v;
            }
        }

        // Знімаємо PKCS#5 padding
        int pad = allBytes[allBytes.length - 1] & 0xFF;
        int textLength = allBytes.length;
        if (pad > 0 && pad <= 8 && pad <= allBytes.length) {
            textLength = allBytes.length - pad;
        }

        return new String(allBytes, 0, textLength, StandardCharsets.UTF_8);
    }


    // ---  DES: шифрування одного 64-бітового блока ---

    private static int[] encryptBlock(int[] block64, int[][] subkeys) {
        // 1. Початкова перестановка
        int[] permuted = permute(block64, IP);

        // 2. Ділимо на L і R по 32 біти
        int[] L = Arrays.copyOfRange(permuted, 0, 32);
        int[] R = Arrays.copyOfRange(permuted, 32, 64);

        // 3. 16 раундів
        for (int round = 0; round < 16; round++) {
            int[] prevL = L;
            int[] prevR = R;

            L = prevR;
            int[] fOut = fFunction(prevR, subkeys[round]);
            R = xor(prevL, fOut);
        }

        // 4. Після 16 раундів міняємо місцями R16 L16
        int[] RL = new int[64];
        System.arraycopy(R, 0, RL, 0, 32);
        System.arraycopy(L, 0, RL, 32, 32);

        // 5. Кінцева перестановка
        return permute(RL, IP_INV);
    }

    // --- f(R, K): E -> XOR -> S-boxes -> P ---

    private static int[] fFunction(int[] R, int[] subkey48) {
        // 1) Розширення E: 32 -> 48
        int[] expanded = permute(R, E);

        // 2) XOR з підключем
        int[] xored = xor(expanded, subkey48);

        // 3) S-бокси: 48 -> 32
        int[] sOut = sboxSubstitution(xored);

        // 4) Перестановка P
        return permute(sOut, P);
    }

    // --- Генерація 16 підключів з 64-бітного ключа ---

    private static int[][] generateSubkeys(int[] key64) {
        int[] key56 = permute(key64, PC1); // 56 біт

        int[] C = Arrays.copyOfRange(key56, 0, 28);
        int[] D = Arrays.copyOfRange(key56, 28, 56);

        int[][] subkeys = new int[16][48];

        for (int round = 0; round < 16; round++) {
            int shifts = SHIFTS[round];
            C = leftShift(C, shifts);
            D = leftShift(D, shifts);

            int[] CD = new int[56];
            System.arraycopy(C, 0, CD, 0, 28);
            System.arraycopy(D, 0, CD, 28, 28);

            subkeys[round] = permute(CD, PC2); // 48-бітний підключ
        }

        return subkeys;
    }

    private static void reverseSubkeys(int[][] subkeys) {
        for (int i = 0; i < 8; i++) {
            int[] tmp = subkeys[i];
            subkeys[i] = subkeys[15 - i];
            subkeys[15 - i] = tmp;
        }
    }

    // --- Допоміжні методи роботи з бітами та перестановками ---

    private static int[] permute(int[] input, int[] table) {
        int[] out = new int[table.length];
        for (int i = 0; i < table.length; i++) {
            // Таблиці DES нумеруються з 1, а масив – з 0
            out[i] = input[table[i] - 1];
        }
        return out;
    }

    private static int[] xor(int[] a, int[] b) {
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] ^ b[i];
        }
        return out;
    }

    private static int[] leftShift(int[] bits28, int shifts) {
        int[] out = new int[28];
        for (int i = 0; i < 28; i++) {
            out[i] = bits28[(i + shifts) % 28];
        }
        return out;
    }

    // --- S-box substitution: 48 біт -> 32 біт ---

    private static int[] sboxSubstitution(int[] input48) {
        int[] out32 = new int[32];
        int outIndex = 0;

        for (int box = 0; box < 8; box++) {
            int start = box * 6;
            int b1 = input48[start];
            int b6 = input48[start + 5];

            int row = (b1 << 1) | b6; // перший і останній біти
            int col = (input48[start + 1] << 3)
                    | (input48[start + 2] << 2)
                    | (input48[start + 3] << 1)
                    | input48[start + 4];

            int sVal = SBOXES[box][row][col]; // значення 0..15

            // перетворюємо 4 біти в двійковий вигляд
            out32[outIndex++] = (sVal >> 3) & 1;
            out32[outIndex++] = (sVal >> 2) & 1;
            out32[outIndex++] = (sVal >> 1) & 1;
            out32[outIndex++] = sVal & 1;
        }

        return out32;
    }

    // --- Перетворення HEX <-> біти (64 біти) ---

    private static int[] hexToBits64(String hex) {
        if (hex.length() != 16) {
            throw new IllegalArgumentException("Потрібно 16 HEX-символів (64 біти)");
        }
        int[] bits = new int[64];
        int bitIndex = 0;
        for (int i = 0; i < 16; i++) {
            int v = Character.digit(hex.charAt(i), 16);
            if (v < 0) {
                throw new IllegalArgumentException("Невірний HEX символ: " + hex.charAt(i));
            }
            for (int j = 3; j >= 0; j--) {
                bits[bitIndex++] = (v >> j) & 1;
            }
        }
        return bits;
    }

    private static String bitsToHex(int[] bits) {
        if (bits.length != 64) {
            throw new IllegalArgumentException("Потрібно 64 біти");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 64; i += 4) {
            int v = (bits[i] << 3)
                    | (bits[i + 1] << 2)
                    | (bits[i + 2] << 1)
                    | bits[i + 3];
            sb.append(Integer.toHexString(v).toUpperCase());
        }
        return sb.toString();
    }
    public static boolean isWeakKeyHex(String keyHex) {
        // Нормалізуємо до великих літер
        String k = keyHex.toUpperCase();

        // Відомі слабкі ключі (разом з варіантами без урахування паритету)
        String[] weakKeys = {
                "0101010101010101",
                "FEFEFEFEFEFEFEFE",
                "E0E0E0E0F1F1F1F1",
                "1F1F1F1F0E0E0E0E",
                "0000000000000000",
                "FFFFFFFFFFFFFFFF",
                "E1E1E1E1F0F0F0F0",
                "1E1E1E1E0F0F0F0F"
        };

        for (String wk : weakKeys) {
            if (k.equals(wk)) {
                return true; // ключ слабкий
            }
        }
        return false;
    }


}

