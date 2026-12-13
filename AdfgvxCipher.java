import java.util.*;

public class AdfgvxCipher {

    private static final String LABELS = "ADFGVX";
    private final char[][] grid = new char[6][6];
    private final String key;

    public AdfgvxCipher(String keyword) {
        if (keyword == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }
        String cleaned = keyword.toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Key must contain at least one letter or digit.");
        }
        this.key = cleaned;

        String all = key + "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        LinkedHashSet<Character> seen = new LinkedHashSet<>();
        for (char c : all.toCharArray()) {
            seen.add(c);
        }
        Iterator<Character> it = seen.iterator();
        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 6; c++) {
                grid[r][c] = it.next();
            }
        }
    }

    public void printGrid() {
        System.out.println("    A D F G V X");
        for (int r = 0; r < 6; r++) {
            System.out.print(LABELS.charAt(r) + "   ");
            for (int c = 0; c < 6; c++) {
                System.out.print(grid[r][c] + " ");
            }
            System.out.println();
        }
    }

    private Integer[] columnOrder() {
        Integer[] order = new Integer[key.length()];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparingInt(i -> key.charAt(i)));
        return order;
    }

    public String encrypt(String plain) {
        StringBuilder pairs = new StringBuilder();
        for (char ch : plain.toUpperCase().toCharArray()) {
            boolean found = false;
            for (int r = 0; r < 6 && !found; r++) {
                for (int c = 0; c < 6; c++) {
                    if (grid[r][c] == ch) {
                        pairs.append(LABELS.charAt(r)).append(LABELS.charAt(c));
                        found = true;
                        break;
                    }
                }
            }
        }

        int k = key.length();
        String s = pairs.toString();
        StringBuilder out = new StringBuilder();
        for (int col : columnOrder()) {
            for (int i = col; i < s.length(); i += k) {
                out.append(s.charAt(i));
            }
        }
        return out.toString();
    }

    public String decrypt(String cipher) {
        if (cipher.isEmpty()) {
            return "";
        }
        int k = key.length();
        int n = cipher.length();
        int rows = (n + k - 1) / k;
        int fullCols = (n % k == 0) ? k : n % k;

        char[][] table = new char[rows][k];
        int pos = 0;
        int idx = 0;
        for (int col : columnOrder()) {
            int len = (idx < fullCols) ? rows : rows - 1;
            for (int r = 0; r < len; r++) {
                table[r][col] = cipher.charAt(pos++);
            }
            idx++;
        }

        StringBuilder pairs = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < k; c++) {
                if (table[r][c] != 0) {
                    pairs.append(table[r][c]);
                }
            }
        }

        StringBuilder plain = new StringBuilder();
        for (int i = 0; i + 1 < pairs.length(); i += 2) {
            int r = LABELS.indexOf(pairs.charAt(i));
            int c = LABELS.indexOf(pairs.charAt(i + 1));
            if (r >= 0 && c >= 0) {
                plain.append(grid[r][c]);
            }
        }
        return plain.toString();
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter key: ");
        String keyword = sc.nextLine().trim();

        AdfgvxCipher cipher = new AdfgvxCipher(keyword);
        System.out.println();
        cipher.printGrid();

        System.out.print("\nChoose (E)ncrypt or (D)ecrypt: ");
        String choice = sc.nextLine().trim().toUpperCase();

        System.out.print("Enter text: ");
        String text = sc.nextLine();

        if (choice.startsWith("E")) {
            System.out.println("Ciphertext: " + cipher.encrypt(text));
        } else {
            System.out.println("Plaintext: " + cipher.decrypt(text.toUpperCase().replaceAll("\\s", "")));
        }

        sc.close();
    }
}