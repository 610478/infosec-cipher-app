public class GeneralShiftCipher {

    public static String encrypt(String text, int shift) {
        StringBuilder result = new StringBuilder();
        shift = ((shift % 26) + 26) % 26;

        for (char ch : text.toCharArray()) {
            if (Character.isUpperCase(ch)) {
                result.append((char) ((ch - 'A' + shift) % 26 + 'A'));
            } else if (Character.isLowerCase(ch)) {
                result.append((char) ((ch - 'a' + shift) % 26 + 'a'));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    public static String decrypt(String cipher, int shift) {
        return encrypt(cipher, -shift);
    }

    public static void main(String[] args) {
        String enc = encrypt("Cyber Security", 5);
        System.out.println("Encrypted: " + enc);
        System.out.println("Decrypted: " + decrypt(enc, 5));
    }
}