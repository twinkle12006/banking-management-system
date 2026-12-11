package com.banking.util;

import java.util.List;

/**
 * Simple console table formatter.
 *
 * <p>Keeps the UI code clean by separating formatting from logic.
 */
public class TablePrinter {

    /**
     * Prints a bordered table to stdout.
     *
     * @param headers column headings
     * @param rows    each inner list is one row; cell count must match headers
     */
    public static void print(List<String> headers, List<List<String>> rows) {
        // Calculate column widths
        int[] widths = new int[headers.size()];
        for (int i = 0; i < headers.size(); i++) {
            widths[i] = headers.get(i).length();
        }
        for (List<String> row : rows) {
            for (int i = 0; i < row.size() && i < widths.length; i++) {
                String cell = row.get(i);
                if (cell != null && cell.length() > widths[i]) {
                    widths[i] = cell.length();
                }
            }
        }

        String separator = buildSeparator(widths);
        System.out.println(separator);
        System.out.println(buildRow(headers, widths));
        System.out.println(separator);
        for (List<String> row : rows) {
            System.out.println(buildRow(row, widths));
        }
        System.out.println(separator);
    }

    private static String buildSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static String buildRow(List<String> cells, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++) {
            String cell = (i < cells.size() && cells.get(i) != null) ? cells.get(i) : "";
            sb.append(String.format(" %-" + widths[i] + "s |", cell));
        }
        return sb.toString();
    }

    private TablePrinter() {}
}
