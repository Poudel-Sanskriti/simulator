// Pipeline register between IF (Instruction Fetch)
// and ID (Instruction Decode) stages.
// This class DOES NOT perform any logic.
// It only stores the values produced in IF so that
// the ID stage can safely use them in the next cycle.

public class IF_ID {
    // The fetched instruction from instruction memory (Person 1)
    public Instruction instruction;

    // The PC of this instruction (value of PC at fetch time)
    public int pc;

    // Marks this pipeline register as containing a NOP
    // Very useful for flushing pipeline during branches/jumps
    public boolean isNOP;

    // Constructor initializes the pipeline register to NOP
    public IF_ID() {
        clear();
    }

    // Clear the register = insert a bubble (NOP)
    public void clear() {
        instruction = null;
        pc = 0;
        isNOP = true;
    }

    // Load new values from the IF stage
    public void set(Instruction instr, int pc) {
        this.instruction = instr;
        this.pc = pc;
        this.isNOP = (instr == null);   // if null instruction, treat as NOP
    }
}