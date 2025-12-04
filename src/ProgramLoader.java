import java.io.*;
import java.util.*;

public class ProgramLoader {

    // Register mapping - MIPS register name to number
    private Map<String, Integer> registerMap;

    // Label mapping - label name to instruction address
    private Map<String, Integer> labelMap;

    public ProgramLoader() {
        initializeRegisterMap();
        labelMap = new HashMap<>();
    }

    /**
     * Initialize the MIPS register name to number mapping.
     * This follows standard MIPS conventions.
     */
    private void initializeRegisterMap() {
        registerMap = new HashMap<>();

        // $zero register
        registerMap.put("$zero", 0);
        registerMap.put("$0", 0);

        // $at - assembler temporary
        registerMap.put("$at", 1);
        registerMap.put("$1", 1);

        // $v0-$v1 - return values
        registerMap.put("$v0", 2);
        registerMap.put("$v1", 3);
        registerMap.put("$2", 2);
        registerMap.put("$3", 3);

        // $a0-$a3 - arguments
        registerMap.put("$a0", 4);
        registerMap.put("$a1", 5);
        registerMap.put("$a2", 6);
        registerMap.put("$a3", 7);
        registerMap.put("$4", 4);
        registerMap.put("$5", 5);
        registerMap.put("$6", 6);
        registerMap.put("$7", 7);

        // $t0-$t7 - temporaries
        registerMap.put("$t0", 8);
        registerMap.put("$t1", 9);
        registerMap.put("$t2", 10);
        registerMap.put("$t3", 11);
        registerMap.put("$t4", 12);
        registerMap.put("$t5", 13);
        registerMap.put("$t6", 14);
        registerMap.put("$t7", 15);
        registerMap.put("$8", 8);
        registerMap.put("$9", 9);
        registerMap.put("$10", 10);
        registerMap.put("$11", 11);
        registerMap.put("$12", 12);
        registerMap.put("$13", 13);
        registerMap.put("$14", 14);
        registerMap.put("$15", 15);

        // $s0-$s7 - saved temporaries
        registerMap.put("$s0", 16);
        registerMap.put("$s1", 17);
        registerMap.put("$s2", 18);
        registerMap.put("$s3", 19);
        registerMap.put("$s4", 20);
        registerMap.put("$s5", 21);
        registerMap.put("$s6", 22);
        registerMap.put("$s7", 23);
        registerMap.put("$16", 16);
        registerMap.put("$17", 17);
        registerMap.put("$18", 18);
        registerMap.put("$19", 19);
        registerMap.put("$20", 20);
        registerMap.put("$21", 21);
        registerMap.put("$22", 22);
        registerMap.put("$23", 23);

        // $t8-$t9 - more temporaries
        registerMap.put("$t8", 24);
        registerMap.put("$t9", 25);
        registerMap.put("$24", 24);
        registerMap.put("$25", 25);

        // $k0-$k1 - kernel registers
        registerMap.put("$k0", 26);
        registerMap.put("$k1", 27);
        registerMap.put("$26", 26);
        registerMap.put("$27", 27);

        // $gp - global pointer
        registerMap.put("$gp", 28);
        registerMap.put("$28", 28);

        // $sp - stack pointer
        registerMap.put("$sp", 29);
        registerMap.put("$29", 29);

        // $fp - frame pointer
        registerMap.put("$fp", 30);
        registerMap.put("$30", 30);

        // $ra - return address
        registerMap.put("$ra", 31);
        registerMap.put("$31", 31);
    }

    /**
     * Convert a register name to its number.
     * Returns -1 if the register name is invalid.
     */
    public int getRegisterNumber(String regName) {
        if (regName == null) {
            return -1;
        }

        Integer regNum = registerMap.get(regName.toLowerCase());
        return (regNum != null) ? regNum : -1;
    }

    /**
     * Reads a file and returns all lines as a list of strings.
     */
    public List<String> readFile(String filename) throws IOException {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        return lines;
    }

    /**
     * Cleans a line by removing comments and trimming whitespace.
     * Returns null if the line is blank after cleaning.
     */
    public String cleanLine(String line) {
        if (line == null) {
            return null;
        }

        // Remove comments (everything after #)
        int commentIndex = line.indexOf('#');
        if (commentIndex != -1) {
            line = line.substring(0, commentIndex);
        }

        // Trim whitespace
        line = line.trim();

        // Return null if the line is now empty
        if (line.isEmpty()) {
            return null;
        }

        return line;
    }

    /**
     * Reads a file and returns cleaned lines (no comments, no blank lines).
     */
    public List<String> readAndCleanFile(String filename) throws IOException {
        List<String> rawLines = readFile(filename);
        List<String> cleanedLines = new ArrayList<>();

        for (String line : rawLines) {
            String cleaned = cleanLine(line);
            if (cleaned != null) {
                cleanedLines.add(cleaned);
            }
        }

        return cleanedLines;
    }

    /**
     * First pass: detect all labels and store their instruction addresses.
     * Labels are lines ending with ':' like "loop:"
     * Returns cleaned lines with labels removed.
     */
    private List<String> detectLabels(List<String> lines) {
        List<String> cleanedLines = new ArrayList<>();
        int instructionIndex = 0;

        for (String line : lines) {
            // Check if line contains a label
            if (line.contains(":")) {
                // Extract label name (everything before ':')
                int colonIndex = line.indexOf(':');
                String label = line.substring(0, colonIndex).trim();

                // Store label -> instruction address mapping
                labelMap.put(label, instructionIndex);

                // Check if there's an instruction after the label on same line
                String restOfLine = line.substring(colonIndex + 1).trim();
                if (!restOfLine.isEmpty()) {
                    cleanedLines.add(restOfLine);
                    instructionIndex++;
                }
                // If label is on its own line, don't increment instructionIndex yet
            } else {
                // Regular instruction line
                cleanedLines.add(line);
                instructionIndex++;
            }
        }

        return cleanedLines;
    }

    /**
     * Get the PC address for a label.
     * Returns -1 if label not found.
     */
    public int getLabelAddress(String label) {
        Integer address = labelMap.get(label);
        return (address != null) ? address * 4 : -1;  // Convert to byte address
    }

    /**
     * Parse a single instruction line into an Instruction object.
     * Supports all MIPS instructions: ADD, ADDI, SUB, MUL, AND, OR, SLL, SRL, LW, SW, BEQ, J, NOP
     */
    public Instruction parseInstruction(String line, int lineNumber) throws Exception {
        // Remove commas and split by whitespace
        String[] tokens = line.replaceAll(",", " ").split("\\s+");

        if (tokens.length == 0) {
            throw new Exception("Empty instruction at line " + lineNumber);
        }

        String opcode = tokens[0].toUpperCase();
        Instruction instr = new Instruction(opcode);

        // Parse ADDI: ADDI $rt, $rs, immediate
        if (opcode.equals("ADDI")) {
            if (tokens.length != 4) {
                throw new Exception("ADDI requires 3 operands at line " + lineNumber + ": " + line);
            }

            int rt = getRegisterNumber(tokens[1]);
            int rs = getRegisterNumber(tokens[2]);
            int immediate = Integer.parseInt(tokens[3]);

            if (rt == -1) {
                throw new Exception("Invalid register " + tokens[1] + " at line " + lineNumber);
            }
            if (rs == -1) {
                throw new Exception("Invalid register " + tokens[2] + " at line " + lineNumber);
            }

            instr.setRt(rt);
            instr.setRs(rs);
            instr.setImmediate(immediate);
        }
        // Parse R-type: ADD, SUB, MUL, AND, OR
        // Format: OP $rd, $rs, $rt
        else if (opcode.equals("ADD") || opcode.equals("SUB") || opcode.equals("MUL") ||
                 opcode.equals("AND") || opcode.equals("OR")) {
            if (tokens.length != 4) {
                throw new Exception(opcode + " requires 3 operands at line " + lineNumber + ": " + line);
            }

            int rd = getRegisterNumber(tokens[1]);
            int rs = getRegisterNumber(tokens[2]);
            int rt = getRegisterNumber(tokens[3]);

            if (rd == -1) {
                throw new Exception("Invalid register " + tokens[1] + " at line " + lineNumber);
            }
            if (rs == -1) {
                throw new Exception("Invalid register " + tokens[2] + " at line " + lineNumber);
            }
            if (rt == -1) {
                throw new Exception("Invalid register " + tokens[3] + " at line " + lineNumber);
            }

            instr.setRd(rd);
            instr.setRs(rs);
            instr.setRt(rt);
        }
        // Parse Shift instructions: SLL, SRL
        // Format: OP $rd, $rt, shamt
        else if (opcode.equals("SLL") || opcode.equals("SRL")) {
            if (tokens.length != 4) {
                throw new Exception(opcode + " requires 3 operands at line " + lineNumber + ": " + line);
            }

            int rd = getRegisterNumber(tokens[1]);
            int rt = getRegisterNumber(tokens[2]);
            int shamt = Integer.parseInt(tokens[3]);

            if (rd == -1) {
                throw new Exception("Invalid register " + tokens[1] + " at line " + lineNumber);
            }
            if (rt == -1) {
                throw new Exception("Invalid register " + tokens[2] + " at line " + lineNumber);
            }

            instr.setRd(rd);
            instr.setRt(rt);
            instr.setShamt(shamt);
        }
        // Parse Memory instructions: LW, SW
        // Format: OP $rt, offset($rs)
        else if (opcode.equals("LW") || opcode.equals("SW")) {
            if (tokens.length != 3) {
                throw new Exception(opcode + " requires 2 operands at line " + lineNumber + ": " + line);
            }

            int rt = getRegisterNumber(tokens[1]);

            // Parse offset($rs) format
            // Example: "4($t0)" -> offset=4, rs=$t0
            String offsetAndBase = tokens[2];

            // Find opening parenthesis
            int openParen = offsetAndBase.indexOf('(');
            int closeParen = offsetAndBase.indexOf(')');

            if (openParen == -1 || closeParen == -1) {
                throw new Exception("Invalid memory format at line " + lineNumber + ": " + line);
            }

            String offsetStr = offsetAndBase.substring(0, openParen);
            String baseReg = offsetAndBase.substring(openParen + 1, closeParen);

            int offset = Integer.parseInt(offsetStr);
            int rs = getRegisterNumber(baseReg);

            if (rt == -1) {
                throw new Exception("Invalid register " + tokens[1] + " at line " + lineNumber);
            }
            if (rs == -1) {
                throw new Exception("Invalid register " + baseReg + " at line " + lineNumber);
            }

            instr.setRt(rt);
            instr.setRs(rs);
            instr.setImmediate(offset);  // Store offset in immediate field
        }
        // Parse Branch: BEQ $rs, $rt, label
        else if (opcode.equals("BEQ")) {
            if (tokens.length != 4) {
                throw new Exception("BEQ requires 3 operands at line " + lineNumber + ": " + line);
            }

            int rs = getRegisterNumber(tokens[1]);
            int rt = getRegisterNumber(tokens[2]);
            String label = tokens[3];

            if (rs == -1) {
                throw new Exception("Invalid register " + tokens[1] + " at line " + lineNumber);
            }
            if (rt == -1) {
                throw new Exception("Invalid register " + tokens[2] + " at line " + lineNumber);
            }

            // Resolve label to target PC
            int targetPC = getLabelAddress(label);
            if (targetPC == -1) {
                throw new Exception("Undefined label '" + label + "' at line " + lineNumber);
            }

            instr.setRs(rs);
            instr.setRt(rt);
            instr.setTargetPC(targetPC);
        }
        // Parse Jump: J label
        else if (opcode.equals("J")) {
            if (tokens.length != 2) {
                throw new Exception("J requires 1 operand at line " + lineNumber + ": " + line);
            }

            String label = tokens[1];

            // Resolve label to target PC
            int targetPC = getLabelAddress(label);
            if (targetPC == -1) {
                throw new Exception("Undefined label '" + label + "' at line " + lineNumber);
            }

            instr.setTargetPC(targetPC);
        }
        // Parse NOP: No operation
        else if (opcode.equals("NOP")) {
            // NOP has no operands, instruction already created
            // All fields remain at default (0)
        } else {
            throw new Exception("Unsupported instruction: " + opcode + " at line " + lineNumber);
        }

        return instr;
    }

    /**
     * Validate the loaded program for common errors.
     */
    private void validateProgram(List<Instruction> instructions) throws Exception {
        for (int i = 0; i < instructions.size(); i++) {
            Instruction instr = instructions.get(i);

            // Validate branch/jump targets are within bounds
            if (instr.getOpcode().equals("BEQ") || instr.getOpcode().equals("J")) {
                int target = instr.getTargetPC() / 4;
                if (target < 0 || target >= instructions.size()) {
                    throw new Exception("Invalid branch/jump target at instruction " + i +
                                      ": target PC=" + instr.getTargetPC() +
                                      " is out of bounds (0-" + (instructions.size() * 4 - 4) + ")");
                }
            }
        }
    }

    /**
     * Load and parse a complete program.
     * Two-pass approach: first detect labels, then parse instructions.
     */
    public List<Instruction> loadProgram(String filename) throws Exception {
        List<String> rawLines = readAndCleanFile(filename);

        // First pass: detect labels
        List<String> lines = detectLabels(rawLines);

        // Second pass: parse instructions
        List<Instruction> instructions = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Instruction instr = parseInstruction(lines.get(i), i + 1);
            instructions.add(instr);
        }

        // Validate program integrity
        validateProgram(instructions);

        return instructions;
    }
}
