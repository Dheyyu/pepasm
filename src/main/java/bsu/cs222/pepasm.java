package bsu.cs222;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.ArrayList;

public class pepasm {
    public static void main(String[] args) {

        // Check if exactly one command-line argument (filename) is provided
        if (args.length != 1) {
            System.err.println("Error: You need to have one argument");
            return;
        }

        // Store the filename from the command-line argument as a string
        String filePath = args[0];

        try {
            String line;
            ArrayList<String> machineCode = new ArrayList<>();
            Map<String, Integer> labels = new HashMap<>();
            ArrayList<String> lines = new ArrayList<>();

            // First pass: collect labels and lines
            File myFile = new File(args[0]);
            Scanner fileScanner = new Scanner(myFile);
            int address = 0;

            while (fileScanner.hasNextLine()) {
                line = fileScanner.nextLine().trim();

                // Remove comments (anything after semicolon)
                if (line.contains(";")) {
                    line = line.substring(0, line.indexOf(";")).trim();
                }

                // Skip empty lines and .END
                if (line.isEmpty() || line.equals(".END")) {
                    continue;
                }

                // Check for label
                if (line.contains(":")) {
                    String[] labelSplit = line.split(":", 2);
                    String label = labelSplit[0].trim();
                    labels.put(label, address);

                    // If there's an instruction after the label on the same line, keep it
                    if (labelSplit.length > 1 && !labelSplit[1].trim().isEmpty()) {
                        line = labelSplit[1].trim();
                    } else {
                        continue;
                    }
                }

                // Add instructions to list for second pass
                lines.add(line);

                // Calculate address (3 bytes for most, 1 byte for unary)
                String[] parts = line.split("\\s+|,\\s*");
                String instruction = parts[0].toUpperCase();
                if (instruction.equals("STOP") || instruction.equals("ASLA") || instruction.equals("ASRA")) {
                    address += 1;
                } else {
                    address += 3;
                }
            }
            fileScanner.close();

            // Second pass: assemble with label resolution
            for (String ln : lines) {
                String assembled = assembleLine(ln, labels);
                if (!assembled.isEmpty()) {
                    machineCode.add(assembled);
                }
            }

            // Print without trailing space
            for (int i = 0; i < machineCode.size(); i++) {
                System.out.print(machineCode.get(i));
                if (i < machineCode.size() - 1) {
                    System.out.print(" ");
                }
            }
            System.out.println();
        }
        catch (FileNotFoundException e) {
            System.err.println("File not found: " + filePath);
        }
    }

    private static String assembleLine(String line, Map<String, Integer> labels) {
        if (line.isEmpty() || line.equals(".END")){
            return "";
        }

        // Parse the instruction into components
        String[] parts = line.split("\\s+|,\\s*");
        String instruction = parts[0].toUpperCase();
        String operand = parts.length > 1 ? parts[1] : "";
        String mode = parts.length > 2 ? parts[2].toLowerCase() : "";

        // Create lookup key for opcode tables
        String key = instruction + (mode.isEmpty() ? "" : "_" + mode);
        String opcode = OpcodeTable.getOpcode(key);

        // If instuction mode combination not found, print error and skip
        if (opcode == null) {
            System.err.println("Unknown instruction or mode: " + line);
            return  "";
        }

        StringBuilder result = new StringBuilder(opcode);

        if (!operand.isEmpty()) {
            // Check if operand is a label
            if (labels.containsKey(operand)) {
                int address = labels.get(operand);
                operand = String.format("%04X", address);
            } else {
                operand = operand.replace("0x", "").replace("0X", "").toUpperCase();
            }

            // Pad with leading zeros to make it 4 characters
            while (operand.length() < 4) {
                operand = "0" + operand;
            }

            // If longer than 4, take the last 4 characters
            if (operand.length() > 4) {
                operand = operand.substring(operand.length() - 4);
            }

            result.append(" ").append(operand.substring(0, 2)).append(" ").append(operand.substring(2));
        }
        return result.toString();
    }

    static class OpcodeTable{
        private static final Map<String, String> opcodeMap = new HashMap<>();

        static {
            opcodeMap.put("LDBA_i", "D0");
            opcodeMap.put("LDBA_d", "D1");
            opcodeMap.put("STBA_d", "F1");
            opcodeMap.put("STWA_d", "E1");
            opcodeMap.put("LDWA_i", "C0");
            opcodeMap.put("LDWA_d", "C1");
            opcodeMap.put("ANDA_i", "80");
            opcodeMap.put("ANDA_d", "81");
            opcodeMap.put("ADDA_i", "60");
            opcodeMap.put("ADDA_d", "61");
            opcodeMap.put("ASLA", "0A");
            opcodeMap.put("ASRA", "0C");
            opcodeMap.put("STOP", "00");
            opcodeMap.put("CPBA_i", "B0");
            opcodeMap.put("CPBA_d", "B1");
            opcodeMap.put("BRNE_i", "1A");
        }

        public static String getOpcode(String key) {
            return opcodeMap.get(key);
        }
    }
}