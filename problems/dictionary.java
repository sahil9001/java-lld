package problems;

import java.util.*;

public class dictionary {
    public static void main(String[] args) {
        DictonaryService dictionary = new DictonaryService();
        dictionary.addWord("ball", "A round spherical object");
        dictionary.addWord("bat", "An object which is used in cricket");
        List<String> words = dictionary.searchByPrefix("ba");
        for(String word: words) {
            System.out.println(word);
        }
    }
}

class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    boolean isEndOfWord = false;
    String meaning = null;
}
//  1. addWord(word, meaning)
//  2. fetchMeaning(word)
class Trie {
    private final TrieNode root = new TrieNode();

    public void addWord(String word, String meaning) {
        TrieNode current = root;
        for(Character ch: word.toCharArray()) {
            current = current.children.computeIfAbsent(ch, c -> new TrieNode());
        }
        current.isEndOfWord = true;
        current.meaning = meaning;
    }

    public String search(String word) {
        TrieNode node = findNode(word);
        if (node != null && node.isEndOfWord) {
            return node.meaning;
        }
        return null;
    }

    public TrieNode findNode(String word) {
        TrieNode current = root;
        for(Character ch: word.toCharArray()) {
            current = current.children.get(ch);
            if(current == null) return null;
        }
        return current;
    }

    public List<String> searchByPrefix(String prefix) {
        TrieNode node = findNode(prefix);
        List<String> results = new ArrayList<>();
        if (node != null) {
            dfs(node, prefix, results);
        }
        return results;
    }

    public List<String> searchByPattern(String pattern) {
        TrieNode node = root;
        List<String> res = new ArrayList<>();
        wildcardSearch(root, "", pattern, 0, res);
        return res;
    }

    private void dfs(TrieNode node, String prefix, List<String> results) {
        if (node.isEndOfWord) {
            results.add(prefix + " -> " + node.meaning);
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            dfs(entry.getValue(), prefix + entry.getKey(), results);
        }
    }

    public void wildcardSearch(TrieNode node, String currentWord, String pattern, int index, List<String> result) {
        if(index == currentWord.length()) {
            if(node.isEndOfWord) result.add(currentWord + "-> " + node.meaning);
            return;
        }
        Character ch = pattern.charAt(index);
        if(ch == '?') {
            for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
                wildcardSearch(entry.getValue(), currentWord + entry.getKey(), pattern, index + 1, result);
            }
        } else if (ch == '*') {
            wildcardSearch(node, currentWord, pattern, index + 1, result);
            for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
                wildcardSearch(entry.getValue(), currentWord + entry.getKey(), pattern, index, result);
            }
        } else {
            TrieNode next = node.children.get(ch);
            if (next != null) {
                wildcardSearch(next, currentWord + ch, pattern, index + 1, result);
            }
        }
    }
}

class DictonaryService {
    private final Trie trie = new Trie();

    public void addWord(String word, String meaning) {
        trie.addWord(word, meaning);
    }
    public String getMeaning(String word) {
        return trie.search(word.toLowerCase());
    }

    public List<String> searchByPrefix(String prefix) {
        return trie.searchByPrefix(prefix.toLowerCase());
    }

    public List<String> searchByPattern(String pattern) {
        return trie.searchByPattern(pattern.toLowerCase());
    }

}