/**
 * ALU - Arithmetic Logic Unit (Person 3)
 *
 * Performs all arithmetic and logical operations for the MIPS processor.
 * Used in the EX (Execute) stage of the pipeline.
 *
 * Supported operations:
 * - ADD: Signed integer addition
 * - SUB: Signed integer subtraction
 * - MUL: Integer multiplication
 * - AND: Bitwise AND
 * - OR:  Bitwise OR
 * - SLL: Shift left logical
 * - SRL: Shift right logical
 */
public class ALU {

    // Result of the last ALU operation
    private int result;

    // Zero flag: true if result is 0 (used for BEQ)
    private boolean zeroFlag;

    /**
     * Constructor.
     */
    public ALU() {
        result = 0;
        zeroFlag = true;
    }

    /**
     * Execute an ALU operation.
     *
     * @param aluOp   ALU operation code (from ControlSignals)
     * @param input1  First operand (rs value)
     * @param input2  Second operand (rt value or immediate)
     * @param shamt   Shift amount (for SLL/SRL only)
     * @return        Result of the operation
     */
    public int execute(int aluOp, int input1, int input2, int shamt) {
        switch (aluOp) {
            case ControlSignals.ALU_ADD:
                result = input1 + input2;
                break;

            case ControlSignals.ALU_SUB:
                result = input1 - input2;
                break;

            case ControlSignals.ALU_MUL:
                result = input1 * input2;
                break;

            case ControlSignals.ALU_AND:
                result = input1 & input2;
                break;

            case ControlSignals.ALU_OR:
                result = input1 | input2;
                break;

            case ControlSignals.ALU_SLL:
                // Shift left logical: input2 << shamt
                // Note: For SLL, we shift the rt value (input2 position in standard call)
                // But typically we pass rt as input1 for shifts
                result = input1 << shamt;
                break;

            case ControlSignals.ALU_SRL:
                // Shift right logical: input1 >>> shamt (unsigned shift)
                result = input1 >>> shamt;
                break;

            case ControlSignals.ALU_NOP:
            default:
                result = 0;
                break;
        }

        // Set zero flag (used for BEQ comparison)
        zeroFlag = (result == 0);

        return result;
    }

    /**
     * Simplified execute for non-shift operations.
     */
    public int execute(int aluOp, int input1, int input2) {
        return execute(aluOp, input1, input2, 0);
    }

    /**
     * Get the result of the last operation.
     */
    public int getResult() {
        return result;
    }

    /**
     * Get the zero flag (true if last result was 0).
     * Used for BEQ: branch is taken if zeroFlag is true after SUB.
     */
    public boolean isZero() {
        return zeroFlag;
    }

    /**
     * Check if two values are equal (for BEQ).
     * Performs subtraction and checks if result is zero.
     */
    public boolean checkEqual(int val1, int val2) {
        execute(ControlSignals.ALU_SUB, val1, val2);
        return zeroFlag;
    }

    /**
     * Calculate branch target address.
     * BEQ target = PC + 4 + (offset * 4)
     * But since our parser already calculates the absolute target,
     * we just return the pre-calculated targetPC from the instruction.
     *
     * @param currentPC   Current program counter
     * @param offset      Branch offset (in instructions, not bytes)
     * @return            Target address
     */
    public static int calculateBranchTarget(int currentPC, int offset) {
        // PC + 4 + offset*4 (offset is in instructions)
        return currentPC + 4 + (offset * 4);
    }

    /**
     * Get ALU operation name for debugging.
     */
    public static String getOperationName(int aluOp) {
        switch (aluOp) {
            case ControlSignals.ALU_ADD: return "ADD";
            case ControlSignals.ALU_SUB: return "SUB";
            case ControlSignals.ALU_MUL: return "MUL";
            case ControlSignals.ALU_AND: return "AND";
            case ControlSignals.ALU_OR:  return "OR";
            case ControlSignals.ALU_SLL: return "SLL";
            case ControlSignals.ALU_SRL: return "SRL";
            case ControlSignals.ALU_NOP: return "NOP";
            default: return "UNKNOWN";
        }
    }

    /**
     * String representation of last operation for debugging.
     */
    @Override
    public String toString() {
        return String.format("ALU[result=%d, zero=%b]", result, zeroFlag);
    }
}
