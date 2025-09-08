import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.math.BigInteger;

public class PolynomialSolver {
    public static void main(String[] args) throws Exception {
        // Read JSON array from file
        String content = new String(java.nio.file.Files.readAllBytes(
                java.nio.file.Paths.get("input.json")));

        // Split into individual test cases by counting braces
        List<String> testCases = splitJsonObjects(content);

        int caseNo = 1;
        for (String test : testCases) {
            System.out.println("Case " + caseNo + ": " + solveCase(test));
            caseNo++;
        }
    }

    // Solve a single test case and return c
    static String solveCase(String content) {
        int n = extractIntRegex(content, "\"n\"\\s*:\\s*(\\d+)");
        int k = extractIntRegex(content, "\"k\"\\s*:\\s*(\\d+)");
        int m = k - 1;

        Pattern rootPattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{[^}]*?\"base\"\\s*:\\s*\"(\\d+)\"[^}]*?\"value\"\\s*:\\s*\"([0-9a-zA-Z]+)\"");
        Matcher matcher = rootPattern.matcher(content);

        List<BigInteger> roots = new ArrayList<>();
        while (matcher.find() && roots.size() < m) {
            int base = Integer.parseInt(matcher.group(2));
            String val = matcher.group(3);
            BigInteger root = new BigInteger(val, base);
            roots.add(root);
        }

        BigInteger c = BigInteger.ONE;
        for (BigInteger r : roots) c = c.multiply(r);

        if (m % 2 == 1) c = c.negate();

        return c.toString();
    }

    // Utility: split multiple JSON objects inside an array
    static List<String> splitJsonObjects(String content) {
        List<String> objects = new ArrayList<>();
        int braceCount = 0;
        int start = -1;
        for (int i = 0; i < content.length(); i++) {
            char ch = content.charAt(i);
            if (ch == '{') {
                if (braceCount == 0) start = i;
                braceCount++;
            } else if (ch == '}') {
                braceCount--;
                if (braceCount == 0 && start != -1) {
                    objects.add(content.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return objects;
    }

    // Regex integer extractor
    static int extractIntRegex(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }
}
