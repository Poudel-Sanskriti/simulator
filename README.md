# MIPS Pipeline Simulator

A 5-stage pipelined MIPS processor simulator for CS3339, Fall 2025.

## Overview

This simulator executes MIPS assembly programs instruction-by-instruction through a 5-stage pipeline (IF → ID → EX → MEM → WB) and displays the final register and memory state. It includes a debug mode that shows cycle-by-cycle pipeline state, registers, and control signals.

## Supported Instructions (13 total)

| Type | Instructions | Description |
|------|--------------|-------------|
| Arithmetic | ADD, ADDI, SUB, MUL | Integer arithmetic operations |
| Logic | AND, OR | Bitwise logical operations |
| Shift | SLL, SRL | Shift left/right logical |
| Memory | LW, SW | Load/store word |
| Control | BEQ, J, NOP | Branch, jump, no-operation |

## Project Structure

```
mips-simulator-fall25/
├── src/
│   ├── MIPSSimulator.java    # Main entry point
│   ├── Pipeline.java         # 5-stage pipeline engine
│   ├── Instruction.java      # Instruction data class
│   ├── ProgramLoader.java    # Assembly file parser
│   ├── RegisterFile.java     # 32 MIPS registers
│   ├── Memory.java           # Data memory
│   ├── ALU.java              # Arithmetic Logic Unit
│   ├── ControlSignals.java   # Control unit signals
│   ├── IF_ID.java            # IF/ID pipeline register
│   ├── ID_EX.java            # ID/EX pipeline register
│   ├── EX_MEM.java           # EX/MEM pipeline register
│   ├── MEM_WB.java           # MEM/WB pipeline register
│   └── TestParser.java       # Parser test suite
│
└── test_programs/
    ├── hazard_free_test.asm  # Complete test (all 13 instructions)
    ├── all_instructions.asm  # Comprehensive test
    ├── arithmetic.asm        # Arithmetic tests
    ├── logic_shifts.asm      # Logic/shift tests
    ├── memory.asm            # Memory tests
    └── control_flow.asm      # Control flow tests
```

## Building

```bash
cd src
javac *.java
```

## Running the Simulator

```bash
# Run simulator (normal mode - shows final state only)
java MIPSSimulator <program.asm>

# Run simulator with debug mode (shows cycle-by-cycle pipeline state)
java MIPSSimulator <program.asm> --debug
java MIPSSimulator <program.asm> -d
```

### Examples

```bash
# Run the hazard-free test program
java MIPSSimulator ../test_programs/hazard_free_test.asm

# Run with debug output
java MIPSSimulator ../test_programs/hazard_free_test.asm --debug

# Run arithmetic test
java MIPSSimulator ../test_programs/arithmetic.asm
```

## Output

### Normal Mode
Displays final state after execution:
- Register file contents (non-zero registers)
- Memory contents (written locations)
- Total cycle count

### Debug Mode
After each cycle, displays:
- Current cycle number
- Pipeline stages (which instruction is in IF, ID, EX, MEM, WB)
- Pipeline register contents (IF/ID, ID/EX, EX/MEM, MEM/WB)
- Control signals for current instruction
- Register file state

## Pipeline Architecture

```
┌────────┐   ┌────────┐   ┌────────┐   ┌────────┐   ┌────────┐
│   IF   │──▶│   ID   │──▶│   EX   │──▶│  MEM   │──▶│   WB   │
│ Fetch  │   │ Decode │   │Execute │   │ Memory │   │WriteBk │
└────────┘   └────────┘   └────────┘   └────────┘   └────────┘
         IF/ID       ID/EX       EX/MEM       MEM/WB
         Register    Register    Register     Register
```

### Pipeline Registers

| Register | Contents |
|----------|----------|
| IF/ID | Instruction, PC |
| ID/EX | Register values, immediate, control signals |
| EX/MEM | ALU result, write data, branch info |
| MEM/WB | Memory data, ALU result, destination register |

## Testing the Parser

```bash
java -ea TestParser all           # Run all tests
java -ea TestParser arithmetic    # Test arithmetic parsing
java -ea TestParser memory        # Test memory parsing
java -ea TestParser control       # Test control flow
java -ea TestParser comprehensive # Test all 13 instructions
```

## Input Format

Assembly files should use standard MIPS syntax:
```asm
# Comments start with #
ADDI $t0, $zero, 10    # $t0 = 10
ADD $t1, $t0, $t0      # $t1 = $t0 + $t0
SW $t1, 0($t0)         # mem[$t0] = $t1
LW $s0, 0($t0)         # $s0 = mem[$t0]
BEQ $t0, $t1, label    # branch if $t0 == $t1
J label                # jump to label
label: NOP             # label definition
```

**Note:** Input programs should be hazard-free (use NOPs between dependent instructions) as the simulator does not implement forwarding or hazard detection.

## Team

- Person 1: Program Loader & Parser
- Person 2: Register File & Memory System
- Person 3: ALU & Control Unit
- Person 4: Pipeline Engine
