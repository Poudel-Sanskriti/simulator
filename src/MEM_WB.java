// Pipeline register between MEM (Memory Access)
// and WB (Writeback) stages.
// The MEM stage fills this with:
// - Value loaded from memory (for LW)
// - ALU result (for R-type or ADDI)
// - Destination register number
// - Control signals (RegWrite, MemToReg)
// The WB stage reads this on the next cycle.
// No logic here — only storage.
public class MEM_WB {

    // The instruction being processed
    public Instruction instruction;

    // Data fetched from memory (LW)
    public int memoryData;

    // ALU result passed from EX (used when MemToReg == false)
    public int aluResult;

    // Destination register number to write in WB stages
    public int writeReg;

    // Control signals needed for WB
    public ControlSignals control;

    // Bubble/NOP flag
    public boolean isNOP;

    // Constructor — initialize to NOP
    public MEM_WB() {
        clear();
    }

    // Clear the pipeline register — insert NOP
    public void clear() {
        instruction = null;

        memoryData = 0;
        aluResult = 0;
        writeReg = 0;

        control = new ControlSignals();
        isNOP = true;
    }

    // Load values from MEM stage into this pipeline register
    public void set(
        Instruction instr,
        int memoryData,
        int aluResult,
        int writeReg,
        ControlSignals control
    ) {
        this.instruction = instr;

        this.memoryData = memoryData;
        this.aluResult = aluResult;
        this.writeReg = writeReg;

        this.control = control;

        this.isNOP = (instr == null);
    }
}
