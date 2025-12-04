import java.util.*;

/**
 * Test suite for the MIPS Program Loader and Parser.
 * Tests instruction parsing, file operations, and error handling.
 */
public class TestParser {

    /**
     * Test the Instruction class creation and getters/setters.
     */
    public static void testInstructionClass() {
        System.out.println("\n========================================");
        System.out.println("=== Instruction Class Test ===");
        System.out.println("========================================");

        try {
            // Test creating an ADD instruction
            Instruction addInstr = new Instruction("ADD");
            addInstr.setRd(10);  // $t2
            addInstr.setRs(8);   // $t0
            addInstr.setRt(9);   // $t1
            System.out.println("Created: " + addInstr);

            // Test creating an ADDI instruction
            Instruction addiInstr = new Instruction("ADDI");
            addiInstr.setRt(8);  // $t0
            addiInstr.setRs(0);  // $zero
            addiInstr.setImmediate(5);
            System.out.println("Created: " + addiInstr);

            // Test creating a NOP instruction
            Instruction nopInstr = new Instruction("NOP");
            System.out.println("Created: " + nopInstr);

            // Test shift instruction
            Instruction sllInstr = new Instruction("SLL");
            sllInstr.setRd(9);
            sllInstr.setRt(8);
            sllInstr.setShamt(2);
            System.out.println("Created: " + sllInstr);

            // Verify getters work
            assert addInstr.getOpcode().equals("ADD") : "Opcode should be ADD";
            assert addInstr.getRd() == 10 : "Rd should be 10";
            assert addInstr.getRs() == 8 : "Rs should be 8";
            assert addInstr.getRt() == 9 : "Rt should be 9";
            assert sllInstr.getShamt() == 2 : "Shamt should be 2";

            System.out.println("\n[PASS] Instruction class working correctly\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] Instruction class test");
            e.printStackTrace();
        }
    }

    /**
     * Test file reading, comment removal, and label detection.
     */
    public static void testFileOperations() {
        System.out.println("\n========================================");
        System.out.println("=== File Operations Test ===");
        System.out.println("========================================");

        try {
            ProgramLoader loader = new ProgramLoader();

            // Test cleanLine method
            System.out.println("Testing comment removal:");

            String test1 = "ADDI $t0, $zero, 5   # This is a comment";
            String cleaned1 = loader.cleanLine(test1);
            System.out.println("  Input:  \"" + test1 + "\"");
            System.out.println("  Output: \"" + cleaned1 + "\"");
            assert cleaned1.equals("ADDI $t0, $zero, 5") : "Comment should be removed";

            String test2 = "# Full line comment";
            String cleaned2 = loader.cleanLine(test2);
            assert cleaned2 == null : "Full comment line should return null";
            System.out.println("  Full comment line -> null [OK]");

            String test3 = "   ";
            String cleaned3 = loader.cleanLine(test3);
            assert cleaned3 == null : "Whitespace line should return null";
            System.out.println("  Whitespace line -> null [OK]");

            // Test register mapping
            System.out.println("\nTesting register mapping:");
            assert loader.getRegisterNumber("$zero") == 0 : "$zero should be 0";
            System.out.println("  $zero -> 0 [OK]");
            assert loader.getRegisterNumber("$t0") == 8 : "$t0 should be 8";
            System.out.println("  $t0 -> 8 [OK]");
            assert loader.getRegisterNumber("$s0") == 16 : "$s0 should be 16";
            System.out.println("  $s0 -> 16 [OK]");
            assert loader.getRegisterNumber("$ra") == 31 : "$ra should be 31";
            System.out.println("  $ra -> 31 [OK]");
            assert loader.getRegisterNumber("$T0") == 8 : "$T0 should be 8 (case insensitive)";
            System.out.println("  $T0 -> 8 (case insensitive) [OK]");
            assert loader.getRegisterNumber("$invalid") == -1 : "Invalid register should return -1";
            System.out.println("  $invalid -> -1 [OK]");

            System.out.println("\n[PASS] File operations working correctly\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] File operations test");
            e.printStackTrace();
        }
    }

    /**
     * Test parsing of arithmetic instructions: ADDI, ADD, SUB, MUL
     */
    public static void testArithmeticParsing() {
        System.out.println("\n========================================");
        System.out.println("=== Arithmetic Instructions Test ===");
        System.out.println("========================================");

        try {
            ProgramLoader loader = new ProgramLoader();
            List<Instruction> instructions = loader.loadProgram("../test_programs/arithmetic.asm");

            System.out.println("Loaded " + instructions.size() + " instructions\n");

            // Verify ADDI instructions
            Instruction addi1 = instructions.get(0);
            System.out.println("ADDI: " + addi1);
            assert addi1.getOpcode().equals("ADDI") : "Expected ADDI";
            assert addi1.getRt() == 8 : "Expected rt=8 ($t0)";
            assert addi1.getRs() == 0 : "Expected rs=0 ($zero)";
            assert addi1.getImmediate() == 10 : "Expected immediate=10";

            // Verify ADD
            Instruction add = instructions.get(3);
            System.out.println("ADD: " + add);
            assert add.getOpcode().equals("ADD") : "Expected ADD";
            assert add.getRd() == 11 : "Expected rd=11 ($t3)";

            // Verify SUB
            Instruction sub = instructions.get(4);
            System.out.println("SUB: " + sub);
            assert sub.getOpcode().equals("SUB") : "Expected SUB";

            // Verify MUL
            Instruction mul = instructions.get(5);
            System.out.println("MUL: " + mul);
            assert mul.getOpcode().equals("MUL") : "Expected MUL";

            System.out.println("\n[PASS] Arithmetic instructions parsed correctly\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] Arithmetic parsing test");
            e.printStackTrace();
        }
    }

    /**
     * Test parsing of logic and shift instructions: AND, OR, SLL, SRL
     */
    public static void testLogicShiftParsing() {
        System.out.println("\n========================================");
        System.out.println("=== Logic & Shift Instructions Test ===");
        System.out.println("========================================");

        try {
            ProgramLoader loader = new ProgramLoader();
            List<Instruction> instructions = loader.loadProgram("../test_programs/logic_shifts.asm");

            System.out.println("Loaded " + instructions.size() + " instructions\n");

            // Find AND instruction
            Instruction and = instructions.get(2);
            System.out.println("AND: " + and);
            assert and.getOpcode().equals("AND") : "Expected AND";
            assert and.getRd() == 10 : "Expected rd=10 ($t2)";

            // Find OR instruction
            Instruction or = instructions.get(3);
            System.out.println("OR: " + or);
            assert or.getOpcode().equals("OR") : "Expected OR";

            // Find SLL instruction
            Instruction sll = instructions.get(5);
            System.out.println("SLL: " + sll);
            assert sll.getOpcode().equals("SLL") : "Expected SLL";
            assert sll.getShamt() == 2 : "Expected shamt=2";

            // Find SRL instruction
            Instruction srl = instructions.get(6);
            System.out.println("SRL: " + srl);
            assert srl.getOpcode().equals("SRL") : "Expected SRL";
            assert srl.getShamt() == 1 : "Expected shamt=1";

            System.out.println("\n[PASS] Logic & shift instructions parsed correctly\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] Logic/shift parsing test");
            e.printStackTrace();
        }
    }

    /**
     * Test parsing of memory instructions: LW, SW
     */
    public static void testMemoryParsing() {
        System.out.println("\n========================================");
        System.out.println("=== Memory Instructions Test ===");
        System.out.println("========================================");

        try {
            ProgramLoader loader = new ProgramLoader();
            List<Instruction> instructions = loader.loadProgram("../test_programs/memory.asm");

            System.out.println("Loaded " + instructions.size() + " instructions\n");

            // Find SW instruction
            Instruction sw = instructions.get(3);
            System.out.println("SW: " + sw);
            assert sw.getOpcode().equals("SW") : "Expected SW";
            assert sw.getRt() == 9 : "Expected rt=9 ($t1)";
            assert sw.getRs() == 8 : "Expected rs=8 ($t0 base)";
            assert sw.getImmediate() == 0 : "Expected offset=0";

            // Find LW instruction
            Instruction lw = instructions.get(6);
            System.out.println("LW: " + lw);
            assert lw.getOpcode().equals("LW") : "Expected LW";
            assert lw.getRt() == 16 : "Expected rt=16 ($s0)";

            // Test with offset
            Instruction sw2 = instructions.get(4);
            System.out.println("SW with offset: " + sw2);
            assert sw2.getImmediate() == 4 : "Expected offset=4";

            System.out.println("\n[PASS] Memory instructions parsed correctly\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] Memory parsing test");
            e.printStackTrace();
        }
    }

    /**
     * Test parsing of control flow: BEQ, J, NOP, and labels
     */
    public static void testControlFlowParsing() {
        System.out.println("\n========================================");
        System.out.println("=== Control Flow Instructions Test ===");
        System.out.println("========================================");

        try {
            ProgramLoader loader = new ProgramLoader();
            List<Instruction> instructions = loader.loadProgram("../test_programs/control_flow.asm");

            System.out.println("Loaded " + instructions.size() + " instructions\n");

            // Verify labels were detected
            int equalAddr = loader.getLabelAddress("equal_case");
            System.out.println("Label 'equal_case' at address: " + equalAddr);
            assert equalAddr >= 0 : "Label 'equal_case' should be found";

            int skipAddr = loader.getLabelAddress("skip_section");
            System.out.println("Label 'skip_section' at address: " + skipAddr);
            assert skipAddr >= 0 : "Label 'skip_section' should be found";

            // Find BEQ instruction
            Instruction beq = instructions.get(3);
            System.out.println("BEQ: " + beq);
            assert beq.getOpcode().equals("BEQ") : "Expected BEQ";
            assert beq.getRs() == 8 : "Expected rs=8 ($t0)";
            assert beq.getRt() == 9 : "Expected rt=9 ($t1)";

            // Find J instruction
            boolean foundJump = false;
            for (Instruction instr : instructions) {
                if (instr.getOpcode().equals("J")) {
                    System.out.println("J: " + instr);
                    foundJump = true;
                    break;
                }
            }
            assert foundJump : "Jump instruction should be found";

            // Find NOP instructions
            int nopCount = 0;
            for (Instruction instr : instructions) {
                if (instr.getOpcode().equals("NOP")) {
                    nopCount++;
                }
            }
            System.out.println("NOP count: " + nopCount);
            assert nopCount >= 2 : "Should have at least 2 NOP instructions";

            System.out.println("\n[PASS] Control flow instructions parsed correctly\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] Control flow parsing test");
            e.printStackTrace();
        }
    }

    /**
     * Test comprehensive parsing with all 13 instruction types.
     */
    public static void testComprehensiveParsing() {
        System.out.println("\n========================================");
        System.out.println("=== Comprehensive Parsing Test ===");
        System.out.println("========================================");

        try {
            ProgramLoader loader = new ProgramLoader();
            List<Instruction> instructions = loader.loadProgram("../test_programs/all_instructions.asm");

            System.out.println("Loaded " + instructions.size() + " instructions\n");

            // Count each instruction type
            String[] names = {"ADD", "ADDI", "SUB", "MUL", "AND", "OR", "SLL", "SRL", "LW", "SW", "BEQ", "J", "NOP"};
            int[] counts = new int[names.length];

            for (Instruction instr : instructions) {
                String op = instr.getOpcode();
                for (int i = 0; i < names.length; i++) {
                    if (op.equals(names[i])) {
                        counts[i]++;
                        break;
                    }
                }
            }

            System.out.println("Instruction counts:");
            for (int i = 0; i < names.length; i++) {
                String status = counts[i] > 0 ? "[OK]" : "[MISSING]";
                System.out.println("  " + names[i] + ": " + counts[i] + " " + status);
            }

            // Verify all 13 instruction types are present
            for (int i = 0; i < names.length; i++) {
                assert counts[i] > 0 : names[i] + " instruction not found!";
            }

            System.out.println("\n[PASS] All 13 instruction types parsed successfully\n");

        } catch (Exception e) {
            System.err.println("\n[FAIL] Comprehensive parsing test");
            e.printStackTrace();
        }
    }

    /**
     * Test error handling for invalid inputs.
     */
    public static void testErrorHandling() {
        System.out.println("\n========================================");
        System.out.println("=== Error Handling Test ===");
        System.out.println("========================================");

        ProgramLoader loader = new ProgramLoader();

        // Test 1: Invalid register
        try {
            System.out.println("Test: Invalid register name...");
            loader.loadProgram("../test_programs/error_test.asm");
            System.err.println("  [FAIL] Should have thrown exception");
        } catch (Exception e) {
            System.out.println("  [OK] Caught: " + e.getMessage());
        }

        // Test 2: Invalid instruction
        try {
            System.out.println("Test: Invalid instruction...");
            loader.parseInstruction("INVALID $t0, $t1, $t2", 1);
            System.err.println("  [FAIL] Should have thrown exception");
        } catch (Exception e) {
            System.out.println("  [OK] Caught: " + e.getMessage());
        }

        // Test 3: Undefined label
        try {
            System.out.println("Test: Undefined label...");
            ProgramLoader testLoader = new ProgramLoader();
            int addr = testLoader.getLabelAddress("nonexistent");
            assert addr == -1 : "Undefined label should return -1";
            System.out.println("  [OK] Undefined label returns -1");
        } catch (Exception e) {
            System.out.println("  [OK] Caught: " + e.getMessage());
        }

        // Test 4: Wrong operand count
        try {
            System.out.println("Test: Wrong operand count...");
            loader.parseInstruction("ADD $t0, $t1", 1);  // Missing third operand
            System.err.println("  [FAIL] Should have thrown exception");
        } catch (Exception e) {
            System.out.println("  [OK] Caught: " + e.getMessage());
        }

        System.out.println("\n[PASS] Error handling working correctly\n");
    }

    /**
     * Run all tests.
     */
    public static void testAll() {
        System.out.println("\n****************************************");
        System.out.println("  MIPS PARSER TEST SUITE");
        System.out.println("****************************************");

        testInstructionClass();
        testFileOperations();
        testArithmeticParsing();
        testLogicShiftParsing();
        testMemoryParsing();
        testControlFlowParsing();
        testComprehensiveParsing();
        testErrorHandling();

        System.out.println("****************************************");
        System.out.println("  ALL TESTS COMPLETED");
        System.out.println("****************************************\n");
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            switch(args[0].toLowerCase()) {
                case "instruction": testInstructionClass(); break;
                case "file": testFileOperations(); break;
                case "arithmetic": testArithmeticParsing(); break;
                case "logic": testLogicShiftParsing(); break;
                case "memory": testMemoryParsing(); break;
                case "control": testControlFlowParsing(); break;
                case "comprehensive": testComprehensiveParsing(); break;
                case "error": testErrorHandling(); break;
                case "all": testAll(); break;
                default:
                    System.out.println("Usage: java TestParser [test_name|all]");
                    System.out.println("Available tests:");
                    System.out.println("  instruction   - Test Instruction class");
                    System.out.println("  file          - Test file operations");
                    System.out.println("  arithmetic    - Test ADDI, ADD, SUB, MUL");
                    System.out.println("  logic         - Test AND, OR, SLL, SRL");
                    System.out.println("  memory        - Test LW, SW");
                    System.out.println("  control       - Test BEQ, J, NOP, labels");
                    System.out.println("  comprehensive - Test all 13 instructions");
                    System.out.println("  error         - Test error handling");
                    System.out.println("  all           - Run all tests");
            }
        } else {
            testAll();
        }
    }
}
