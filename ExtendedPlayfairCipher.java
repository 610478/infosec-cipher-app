import java.util.*;

public class ExtendedPlayfairCipher {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static char[][] generateMatrix(String key) {
        key = key.toUpperCase().replaceAll("[^A-Z0-9]", "");
        Set<Character> used = new LinkedHashSet<>();
        for (char c : key.toCharArray()) used.add(c);
        for (char c : ALPHABET.toCharArray()) used.add(c);

        char[][] matrix = new char[6][6];
        Iterator<Character> it = used.iterator();
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 6; j++)
                matrix[i][j] = it.next();
        return matrix;
    }

    private static int[] findPosition(char[][] matrix, char c) {
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 6; j++)
                if (matrix[i][j] == c) return new int[]{i, j};
        return null;
    }

    private static String prepareText(String text) {
        text = text.toUpperCase().replaceAll("[^A-Z0-9]", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append(text.charAt(i));
            if (i + 1 < text.length() && text.charAt(i) == text.charAt(i + 1)) {
                sb.append('X');
            }
        }
        if (sb.length() % 2 != 0) sb.append('X');
        return sb.toString();
    }

    public static String encrypt(String text, String key) {
        char[][] matrix = generateMatrix(key);
        String prepared = prepareText(text);
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < prepared.length(); i += 2) {
            int[] p1 = findPosition(matrix, prepared.charAt(i));
            int[] p2 = findPosition(matrix, prepared.charAt(i + 1));

            if (p1[0] == p2[0]) {
                result.append(matrix[p1[0]][(p1[1] + 1) % 6]);
                result.append(matrix[p2[0]][(p2[1] + 1) % 6]);
            } else if (p1[1] == p2[1]) {
                result.append(matrix[(p1[0] + 1) % 6][p1[1]]);
                result.append(matrix[(p2[0] + 1) % 6][p2[1]]);
            } else {
                result.append(matrix[p1[0]][p2[1]]);
                result.append(matrix[p2[0]][p1[1]]);
            }
        }
        return result.toString();
    }

    public static String decrypt(String cipher, String key) {
        cipher = cipher.toUpperCase().replaceAll("[^A-Z0-9]", "");
        char[][] matrix = generateMatrix(key);
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < cipher.length(); i += 2) {
            int[] p1 = findPosition(matrix, cipher.charAt(i));
            int[] p2 = findPosition(matrix, cipher.charAt(i + 1));

            if (p1[0] == p2[0]) {
                result.append(matrix[p1[0]][(p1[1] + 5) % 6]);
                result.append(matrix[p2[0]][(p2[1] + 5) % 6]);
            } else if (p1[1] == p2[1]) {
                result.append(matrix[(p1[0] + 5) % 6][p1[1]]);
                result.append(matrix[(p2[0] + 5) % 6][p2[1]]);
            } else {
                result.append(matrix[p1[0]][p2[1]]);
                result.append(matrix[p2[0]][p1[1]]);
            }
        }
        return result.toString();
    }

    public static void main(String[] args) {
        String enc = encrypt("ROOM 101", "MONARCHY");
        System.out.println("Encrypted: " + enc);
        System.out.println("Decrypted: " + decrypt(enc, "MONARCHY"));
    }
}