public class HillCipher {

    private static int[][] getKeyMatrix(String key) {
        key = key.toUpperCase().replaceAll("[^A-Z]", "");
        if (key.length() < 4) throw new IllegalArgumentException("Key must be 4 letters (e.g., HILL)");
        int[][] matrix = new int[2][2];
        int k = 0;
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 2; j++)
                matrix[i][j] = key.charAt(k++) - 'A';
        return matrix;
    }

    private static int modInverse(int a, int m) {
        a = ((a % m) + m) % m;
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) return x;
        }
        throw new IllegalArgumentException("Key matrix is not invertible mod 26! Try 'HILL'.");
    }

    public static String encrypt(String text, String key) {
        text = text.toUpperCase().replaceAll("[^A-Z]", "");
        if (text.length() % 2 != 0) text += "X"; 
        int[][] k = getKeyMatrix(key);
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < text.length(); i += 2) {
            int p1 = text.charAt(i) - 'A';
            int p2 = text.charAt(i + 1) - 'A';
            int c1 = (k[0][0] * p1 + k[0][1] * p2) % 26;
            int c2 = (k[1][0] * p1 + k[1][1] * p2) % 26;
            sb.append((char) (c1 + 'A')).append((char) (c2 + 'A'));
        }
        return sb.toString();
    }

    public static String decrypt(String cipher, String key) {
        cipher = cipher.toUpperCase().replaceAll("[^A-Z]", "");
        int[][] k = getKeyMatrix(key);
        int det = (k[0][0] * k[1][1] - k[0][1] * k[1][0]) % 26;
        int detInv = modInverse(det, 26);

        int[][] inv = new int[2][2];
        inv[0][0] = (k[1][1] * detInv) % 26;
        inv[0][1] = ((-k[0][1] + 26) * detInv) % 26;
        inv[1][0] = ((-k[1][0] + 26) * detInv) % 26;
        inv[1][1] = (k[0][0] * detInv) % 26;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cipher.length(); i += 2) {
            int c1 = cipher.charAt(i) - 'A';
            int c2 = cipher.charAt(i + 1) - 'A';
            int p1 = (inv[0][0] * c1 + inv[0][1] * c2) % 26;
            int p2 = (inv[1][0] * c1 + inv[1][1] * c2) % 26;
            sb.append((char) ((p1 + 26) % 26 + 'A')).append((char) ((p2 + 26) % 26 + 'A'));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        String enc = encrypt("EXAM", "HILL");
        System.out.println("Encrypted: " + enc);
        System.out.println("Decrypted: " + decrypt(enc, "HILL"));
    }
}