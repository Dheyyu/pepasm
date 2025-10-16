package bsu.cs222;

import java.util.HashMap;
import java.util.Map;

public class OpcodeTable {
    public static final Map<String, String> opcodeMap = new HashMap<>();

    static {
        opcodeMap.put("LDBA_i", "D0");
        opcodeMap.put("LDBA_d", "D4");
        opcodeMap.put("STBA_d", "F1");
        opcodeMap.put("STWA_d", "F5");
        opcodeMap.put("LDWA_i", "E0");
        opcodeMap.put("LDWA_d", "E4");
        opcodeMap.put("ANDA_i", "80");
        opcodeMap.put("ANDA_d", "84");
        opcodeMap.put("ASLA", "58");
        opcodeMap.put("ASRA", "59");
        opcodeMap.put("STOP", "00");
        opcodeMap.put("CPBA_i", "90");
        opcodeMap.put("CPBA_d", "94");
        opcodeMap.put("BRNE", "26");
    }

    private static String assembleLine(String line) {
        line = line.trim();
        if (line.equals(".END")) return "";

        String[] parts = line.split("\\s+|,\\s*");
        String instruction = parts[0];
        String operand = parts.length > 1 ? parts[1] : "";
        String mode = parts.length > 2 ? parts[2] : "";

        String key = instruction + (mode.isEmpty() ? "" : "_" + mode);
        String opcode = OpcodeTable.opcodeMap.getOrDefault(key, "??");

        StringBuilder result = new StringBuilder(opcode);

        if (!operand.isEmpty()) {
            operand = operand.replace("0x", "");
            if (operand.length() < 4) operand = String.format("%04s", operand).replace(' ', '0');
            result.append(" ").append(operand.substring(0, 2)).append(" ").append(operand.substring(2));
        }

        return result.toString();
    }
}
