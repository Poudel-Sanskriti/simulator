/**
 * RegisterFile - MIPS Register File Implementation (Person 2)
 *
 * Contains 32 general-purpose 32-bit registers.
 * Register $0 ($zero) is hardwired to 0 and cannot be written.
 *
 * MIPS Register Conventions:
 * $0       : constant 0
 * $1       : $at (assembler temporary)
 * $2-$3    : $v0-$v1 (return values)
 * $4-$7    : $a0-$a3 (arguments)
 * $8-$15   : $t0-$t7 (temporaries)
 * $16-$23  : $s0-$s7 (saved)
 * $24-$25  : $t8-$t9 (more temporaries)
 * $26-$27  : $k0-$k1 (kernel)
 * $28      : $gp (global pointer)
 * $29      : $sp (stack pointer)
 * $30      : $fp (frame pointer)
 * $31      : $ra (return address)
 */
public class RegisterFile {

    // 32 registers, each 32 bits (stored as int)
    private int[] registers;

    // Register names for display
    private static final String[] REG_NAMES = {
        "$zero", "$at", "$v0", "$v1", "$a0", "$a1", "$a2", "$a3",
        "$t0", "$t1", "$t2", "$t3", "$t4", "$t5", "$t6", "$t7",
        "$s0", "$s1", "$s2", "$s3", "$s4", "$s5", "$s6", "$s7",
        "$t8", "$t9", "$k0", "$k1", "$gp", "$sp", "$fp", "$ra"
    };

    /**
     * Constructor - initializes all registers to 0.
     */
    public RegisterFile() {
        registers = new int[32];
        reset();
    }

    /**
     * Reset all registers to 0.
     */
    public void reset() {
        for (int i = 0; i < 32; i++) {
            registers[i] = 0;
        }
    }

    /**
     * Read a register value.
     * @param regNum Register number (0-31)
     * @return The value stored in the register
     */
    public int read(int regNum) {
        if (regNum < 0 || regNum > 31) {
            throw new IllegalArgumentException("Invalid register number: " + regNum);
        }
        return registers[regNum];
    }

    /**
     * Write a value to a register.
     * Writes to $0 are ignored (hardwired to 0).
     * @param regNum Register number (0-31)
     * @param value Value to write
     */
    public void write(int regNum, int value) {
        if (regNum < 0 || regNum > 31) {
            throw new IllegalArgumentException("Invalid register number: " + regNum);
        }
        // $0 is hardwired to 0, ignore writes
        if (regNum != 0) {
            registers[regNum] = value;
        }
    }

    /**
     * Get the name of a register.
     * @param regNum Register number (0-31)
     * @return Register name (e.g., "$t0")
     */
    public static String getRegisterName(int regNum) {
        if (regNum < 0 || regNum > 31) {
            return "$?";
        }
        return REG_NAMES[regNum];
    }

    /**
     * Dump all register contents (for debugging).
     * Only shows non-zero registers by default.
     */
    public String dump() {
        return dump(false);
    }

    /**
     * Dump register contents.
     * @param showAll If true, show all 32 registers; if false, only non-zero ones
     */
    public String dump(boolean showAll) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Register File ===\n");

        for (int i = 0; i < 32; i++) {
            if (showAll || registers[i] != 0) {
                sb.append(String.format("  %s (R%d) = %d (0x%08X)\n",
                    REG_NAMES[i], i, registers[i], registers[i]));
            }
        }

        return sb.toString();
    }

    /**
     * Dump registers in a compact format (4 per line).
     */
    public String dumpCompact() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Registers ===\n");

        for (int i = 0; i < 32; i += 4) {
            sb.append(String.format("  %s=%d\t%s=%d\t%s=%d\t%s=%d\n",
                REG_NAMES[i], registers[i],
                REG_NAMES[i+1], registers[i+1],
                REG_NAMES[i+2], registers[i+2],
                REG_NAMES[i+3], registers[i+3]));
        }

        return sb.toString();
    }

    /**
     * Get non-zero registers as formatted string (for final output).
     */
    public String dumpNonZero() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Final Register State ===\n");

        boolean hasNonZero = false;
        for (int i = 0; i < 32; i++) {
            if (registers[i] != 0) {
                sb.append(String.format("  %-5s (R%-2d) = %-10d (0x%08X)\n",
                    REG_NAMES[i], i, registers[i], registers[i]));
                hasNonZero = true;
            }
        }

        if (!hasNonZero) {
            sb.append("  (all registers are 0)\n");
        }

        return sb.toString();
    }
}
