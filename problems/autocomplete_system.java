import java.util.*;

// Node of Trie
class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    boolean isEnd;
    int frequency;
}

// Trie implementation
class Trie {
    private TrieNode root = new TrieNode();

    public void insert(String word) {
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            node = node.children.computeIfAbsent(c, k -> new TrieNode());
        }
        node.isEnd = true;
        node.frequency++; // track how many times it's inserted (popularity)
    }

    public List<Map.Entry<String, Integer>> searchPrefix(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) return new ArrayList<>();
            node = node.children.get(c);
        }

        List<Map.Entry<String, Integer>> results = new ArrayList<>();
        dfs(node, new StringBuilder(prefix), results);
        return results;
    }

    private void dfs(TrieNode node, StringBuilder current, List<Map.Entry<String, Integer>> results) {
        if (node.isEnd) {
            results.add(Map.entry(current.toString(), node.frequency));
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            current.append(entry.getKey());
            dfs(entry.getValue(), current, results);
            current.deleteCharAt(current.length() - 1);
        }
    }
}

// Main Autocomplete System
class AutocompleteSystem {
    private Trie trie = new Trie();

    public void addWord(String word) {
        trie.insert(word.toLowerCase());
    }

    public List<String> getSuggestions(String prefix, int k) {
        List<Map.Entry<String, Integer>> words = trie.searchPrefix(prefix.toLowerCase());

        PriorityQueue<Map.Entry<String, Integer>> pq = new PriorityQueue<>(
            (a, b) -> a.getValue().equals(b.getValue())
                ? a.getKey().compareTo(b.getKey())
                : b.getValue() - a.getValue()
        );

        pq.addAll(words);

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty() && result.size() < k) {
            result.add(pq.poll().getKey());
        }
        return result;
    }
}

// Demo
public class AutocompleteDemo {
    public static void main(String[] args) {
        AutocompleteSystem system = new AutocompleteSystem();
        system.addWord("apple");
        system.addWord("app");
        system.addWord("application");
        system.addWord("app");
        system.addWord("applet");
        system.addWord("banana");
        system.addWord("band");
        system.addWord("bandwidth");

        System.out.println(system.getSuggestions("app", 3));
        System.out.println(system.getSuggestions("ban", 2));
    }
}
