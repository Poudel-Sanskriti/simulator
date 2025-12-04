/**
 * Memory - MIPS Data Memory Implementation (Person 2)
 *
 * Simulates the data memory for load (LW) and store (SW) instructions.
 * Memory is word-addressed (4 bytes per word).
 * Addresses must be word-aligned (divisible by 4).
 *
 * Default memory size: 4096 words (16KB)
 */
public class Memory {

    // Memory array (each element is a 32-bit word)
    private int[] memory;

    // Size in words
    private int size;

    // Track which addresses have been written (for dump)
    private boolean[] written;

    /**
     * Constructor with default size (4096 words = 16KB).
     */
    public Memory() {
        this(4096);
    }

    /**
     * Constructor with custom size.
     * @param sizeInWords Number of words in memory
     */
    public Memory(int sizeInWords) {
        this.size = sizeInWords;
        this.memory = new int[sizeInWords];
        this.written = new boolean[sizeInWords];
        reset();
    }

    /**
     * Reset all memory to 0.
     */
    public void reset() {
        for (int i = 0; i < size; i++) {
            memory[i] = 0;
            written[i] = false;
        }
    }

    /**
     * Convert byte address to word index.
     * @param address Byte address (must be word-aligned)
     * @return Word index
     */
    private int addressToIndex(int address) {
        if (address < 0) {
            throw new IllegalArgumentException("Negative memory address: " + address);
        }
        if (address % 4 != 0) {
            throw new IllegalArgumentException(
                "Memory address not word-aligned: " + address + " (must be divisible by 4)");
        }

        int index = address / 4;
        if (index >= size) {
            throw new IllegalArgumentException(
                "Memory address out of bounds: " + address + " (max: " + (size * 4 - 4) + ")");
        }

        return index;
    }

    /**
     * Load a word from memory (LW instruction).
     * @param address Byte address (must be word-aligned)
     * @return The 32-bit word at that address
     */
    public int loadWord(int address) {
        int index = addressToIndex(address);
        return memory[index];
    }

    /**
     * Store a word to memory (SW instruction).
     * @param address Byte address (must be word-aligned)
     * @param value The 32-bit word to store
     */
    public void storeWord(int address, int value) {
        int index = addressToIndex(address);
        memory[index] = value;
        written[index] = true;
    }

    /**
     * Get memory size in words.
     */
    public int getSize() {
        return size;
    }

    /**
     * Get memory size in bytes.
     */
    public int getSizeInBytes() {
        return size * 4;
    }

    /**
     * Check if an address has been written to.
     */
    public boolean isWritten(int address) {
        int index = addressToIndex(address);
        return written[index];
    }

    /**
     * Dump memory contents in a range.
     * @param startAddress Start byte address (word-aligned)
     * @param endAddress End byte address (word-aligned, exclusive)
     */
    public String dump(int startAddress, int endAddress) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Memory Dump ===\n");

        int startIndex = startAddress / 4;
        int endIndex = Math.min(endAddress / 4, size);

        for (int i = startIndex; i < endIndex; i++) {
            int addr = i * 4;
            sb.append(String.format("  [%4d] = %d (0x%08X)\n",
                addr, memory[i], memory[i]));
        }

        return sb.toString();
    }

    /**
     * Dump only memory locations that have been written to.
     */
    public String dumpWritten() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Final Memory State ===\n");

        boolean hasWritten = false;
        for (int i = 0; i < size; i++) {
            if (written[i]) {
                int addr = i * 4;
                sb.append(String.format("  Mem[%4d] = %-10d (0x%08X)\n",
                    addr, memory[i], memory[i]));
                hasWritten = true;
            }
        }

        if (!hasWritten) {
            sb.append("  (no memory locations written)\n");
        }

        return sb.toString();
    }

    /**
     * Dump non-zero memory locations.
     */
    public String dumpNonZero() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Memory (non-zero) ===\n");

        boolean hasNonZero = false;
        for (int i = 0; i < size; i++) {
            if (memory[i] != 0) {
                int addr = i * 4;
                sb.append(String.format("  Mem[%4d] = %-10d (0x%08X)\n",
                    addr, memory[i], memory[i]));
                hasNonZero = true;
            }
        }

        if (!hasNonZero) {
            sb.append("  (all memory locations are 0)\n");
        }

        return sb.toString();
    }
}
