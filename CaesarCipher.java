public class CaesarCipher {

    // ── ENCRYPT ──────────────────────────────────────────────
    public static String encrypt(String text, int key) {
        key = ((key % 26) + 26) % 26;
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isUpperCase(ch)) {
                result.append((char) ((ch - 'A' + key) % 26 + 'A'));
            } else if (Character.isLowerCase(ch)) {
                result.append((char) ((ch - 'a' + key) % 26 + 'a'));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    // ── DECRYPT ──────────────────────────────────────────────
    public static String decrypt(String text, int key) {
        return encrypt(text, 26 - (key % 26));
    }

    // ── VIGENERE ENCRYPT ─────────────────────────────────────
    public static String vigenereEncrypt(String text, String keyword) {
        keyword = keyword.toUpperCase().replaceAll("[^A-Z]", "");
        if (keyword.isEmpty()) return text;
        StringBuilder result = new StringBuilder();
        int ki = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isLetter(ch)) {
                int shift = keyword.charAt(ki % keyword.length()) - 'A';
                result.append(encrypt(String.valueOf(ch), shift));
                ki++;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    // ── VIGENERE DECRYPT ─────────────────────────────────────
    public static String vigenereDecrypt(String text, String keyword) {
        keyword = keyword.toUpperCase().replaceAll("[^A-Z]", "");
        if (keyword.isEmpty()) return text;
        StringBuilder result = new StringBuilder();
        int ki = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isLetter(ch)) {
                int shift = keyword.charAt(ki % keyword.length()) - 'A';
                result.append(decrypt(String.valueOf(ch), shift));
                ki++;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    // ── BRUTE FORCE ──────────────────────────────────────────
    public static String[][] bruteForce(String cipherText) {
        String[][] results = new String[25][2];
        for (int k = 1; k <= 25; k++) {
            results[k - 1][0] = "Key " + k;
            results[k - 1][1] = decrypt(cipherText, k);
        }
        return results;
    }

    // ── FREQUENCY ANALYSIS ───────────────────────────────────
    public static int[] letterFrequency(String text) {
        int[] freq = new int[26];
        for (int i = 0; i < text.length(); i++) {
            char ch = Character.toUpperCase(text.charAt(i));
            if (ch >= 'A' && ch <= 'Z') {
                freq[ch - 'A']++;
            }
        }
        return freq;
    }
}