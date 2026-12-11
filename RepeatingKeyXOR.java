public class RepeatingKeyXOR {

    public static String encrypt(String text, String key) {
        if (key.isEmpty()) throw new IllegalArgumentException("Key cannot be empty");
        StringBuilder hexResult = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char xorChar = (char) (text.charAt(i) ^ key.charAt(i % key.length()));
            hexResult.append(String.format("%02X", (int) xorChar));
        }
        return hexResult.toString();
    }

    public static String decrypt(String hexCipher, String key) {
        if (key.isEmpty()) throw new IllegalArgumentException("Key cannot be empty");
        StringBuilder plainText = new StringBuilder();
        for (int i = 0; i < hexCipher.length(); i += 2) {
            String hexPair = hexCipher.substring(i, i + 2);
            int cipherByte = Integer.parseInt(hexPair, 16);
            char plainChar = (char) (cipherByte ^ key.charAt((i / 2) % key.length()));
            plainText.append(plainChar);
        }
        return plainText.toString();
    }

    public static void main(String[] args) {
        String enc = encrypt("SECRET MESSAGE", "KEY");
        System.out.println("Encrypted (Hex): " + enc);
        System.out.println("Decrypted: " + decrypt(enc, "KEY"));
    }
}