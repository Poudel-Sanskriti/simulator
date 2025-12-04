# Memory instructions test
# Tests: LW, SW

# Set up base address and values
ADDI $t0, $zero, 100     # $t0 = base address 100
ADDI $t1, $zero, 42      # $t1 = value to store
ADDI $t2, $zero, 99      # $t2 = another value

# Store words to memory
SW $t1, 0($t0)           # mem[100] = 42
SW $t2, 4($t0)           # mem[104] = 99
SW $t1, 8($t0)           # mem[108] = 42

# Load words from memory
LW $s0, 0($t0)           # $s0 = mem[100] = 42
LW $s1, 4($t0)           # $s1 = mem[104] = 99
LW $s2, 8($t0)           # $s2 = mem[108] = 42

# Store and load with different offsets
ADDI $s3, $zero, 200     # $s3 = new base address
SW $s0, 12($s3)          # mem[212] = 42
LW $s4, 12($s3)          # $s4 = mem[212] = 42
