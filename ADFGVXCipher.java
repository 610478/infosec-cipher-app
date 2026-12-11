import java.util.*;

public class ADFGVXCipher {

    // 6x6 Polybius Square (A-Z aur 0-9)
    private static final char[][] SQUARE = {
        {'P', 'H', '0', 'Q', 'G', '6'},
        {'4', 'M', 'E', 'A', '1', 'Y'},
        {'L', '2', 'N', 'O', 'F', 'D'},
        {'X', 'K', 'R', '3', 'C', 'V'},
        {'S', '5', 'Z', 'W', '7', 'B'},
        {'J', '9', 'U', 'T', 'I', '8'}
    };

    private static final char[] HEADERS = {'A', 'D', 'F', 'G', 'V', 'X'};

    // Step 1: Plaintext ko ADFGVX pairs mein badalna
    private static String substitute(String text) {
        StringBuilder sb = new StringBuilder();
        text = text.toUpperCase().replaceAll("[^A-Z0-9]", "");

        for (char c : text.toCharArray()) {
            for (int r = 0; r < 6; r++) {
                for (int col = 0; col < 6; col++) {
                    if (SQUARE[r][col] == c) {
                        sb.append(HEADERS[r]).append(HEADERS[col]);
                    }
                }
            }
        }
        return sb.toString();
    }

    // Step 2: Columnar Transposition (Encryption)
    public static String encrypt(String plaintext, String key) {
        String sub = substitute(plaintext);
        key = key.toUpperCase();
        int cols = key.length();
        int rows = (int) Math.ceil((double) sub.length() / cols);

        char[][] grid = new char[rows][cols];
        int index = 0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (index < sub.length()) {
                    grid[r][c] = sub.charAt(index++);
                } else {
                    grid[r][c] = 'X'; // Padding
                }
            }
        }

        // Key ke characters ko alphabetically sort karna
        Integer[] order = getColumnOrder(key);
        StringBuilder cipher = new StringBuilder();

        for (int col : order) {
            for (int r = 0; r < rows; r++) {
                cipher.append(grid[r][col]);
            }
        }
        return cipher.toString();
    }

    // Decryption
    public static String decrypt(String ciphertext, String key) {
        key = key.toUpperCase();
        int cols = key.length();
        int rows = ciphertext.length() / cols;

        char[][] grid = new char[rows][cols];
        Integer[] order = getColumnOrder(key);
        int index = 0;

        for (int col : order) {
            for (int r = 0; r < rows; r++) {
                grid[r][col] = ciphertext.charAt(index++);
            }
        }

        StringBuilder sub = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                sub.append(grid[r][c]);
            }
        }

        // Pairs ko wapas characters mein badalna
        StringBuilder plaintext = new StringBuilder();
        for (int i = 0; i < sub.length() - 1; i += 2) {
            int r = new String(HEADERS).indexOf(sub.charAt(i));
            int c = new String(HEADERS).indexOf(sub.charAt(i + 1));
            if (r != -1 && c != -1) {
                plaintext.append(SQUARE[r][c]);
            }
        }
        return plaintext.toString();
    }

    // Key ke mutabiq columns ka order nikalna
    private static Integer[] getColumnOrder(String key) {
        Integer[] order = new Integer[key.length()];
        for (int i = 0; i < key.length(); i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparingInt(key::charAt));
        return order;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Plaintext likhein (A-Z, 0-9): ");
        String message = sc.nextLine();

        System.out.print("Keyword likhein: ");
        String key = sc.nextLine();

        String encrypted = encrypt(message, key);
        System.out.println("Encrypted Text: " + encrypted);

        String decrypted = decrypt(encrypted, key);
        System.out.println("Decrypted Text: " + decrypted);

        sc.close();
    }
}
    

