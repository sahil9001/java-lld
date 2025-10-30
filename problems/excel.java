package lld;

import java.util.*;

public class excel {
    
}


class Cell {
    private Integer value; // null if formula
    private Map<String, Integer> formulaMap; // dependency -> count

    public Cell() {
        this.value = null;
        this.formulaMap = null;
    }

    public void setValue(int val) {
        this.value = val;
        this.formulaMap = null;
    }

    public void setFormula(Map<String, Integer> map) {
        this.formulaMap = map;
        this.value = null;
    }

    public int getValue(Excel e) {
        if (value != null) return value;
        int sum = 0;
        for (String key : formulaMap.keySet()) {
            sum += e.getValueByKey(key) * formulaMap.get(key);
        }
        return sum;
    }
}

class Excel {
    private Map<String, Cell> cells;
    public Excel() {
        this.cells = new HashMap<>();
    }
    private String key(int r, int c) {
        return "" + r + c;
    }

    public void set(int r, int c, int val) {
        String key = key(r,c);
        Cell cell = new Cell();
        cell.setValue(val);
        cells.put(key, cell);
    }

    public int get(int r, int c) {
        String key = key(r, c);
        Cell cell = cells.get(key);
        return cell.getValue(this);
    }

    public int sum(int r, char c, String[] strs) {
        String key = key(r, c);
        Cell cell = cells.getOrDefault(key, new Cell());
        Map<String, Integer> formulaMap = new HashMap<>();

        for (String s : strs) {
            if (!s.contains(":")) {
                formulaMap.put(s, formulaMap.getOrDefault(s, 0) + 1);
            } else {
                String[] parts = s.split(":");
                String start = parts[0];
                String end = parts[1];
                List<String> rangeCells = getCellsInRange(start, end);
                for (String cellKey : rangeCells) {
                    formulaMap.put(cellKey, formulaMap.getOrDefault(cellKey, 0) + 1);
                }
            }
        }
        cell.setFormula(formulaMap);
        cells.put(key, cell);
        return cell.getValue(this);
    }

    private List<String> getCellsInRange(String start, String end) {
        List<String> res = new ArrayList<>();
        char sc = start.charAt(0);
        int sr = Integer.parseInt(start.substring(1));
        char ec = end.charAt(0);
        int er = Integer.parseInt(end.substring(1));

        for (char c = sc; c <= ec; c++) {
            for (int r = sr; r <= er; r++) {
                res.add("" + c + r);
            }
        }
        return res;
    }

    // Helper to get value of a given cell key
    public int getValueByKey(String key) {
        if (!cells.containsKey(key)) return 0;
        return cells.get(key).getValue(this);
    }
}