# Logic and shift instructions test
# Tests: AND, OR, SLL, SRL

# Initialize values
ADDI $t0, $zero, 12      # $t0 = 12 (binary: 1100)
ADDI $t1, $zero, 10      # $t1 = 10 (binary: 1010)

# Bitwise logical operations
AND $t2, $t0, $t1        # $t2 = 12 & 10 = 8 (binary: 1000)
OR $t3, $t0, $t1         # $t3 = 12 | 10 = 14 (binary: 1110)

# Shift operations
ADDI $t4, $zero, 8       # $t4 = 8
SLL $t5, $t4, 2          # $t5 = 8 << 2 = 32 (multiply by 4)
SRL $t6, $t4, 1          # $t6 = 8 >> 1 = 4 (divide by 2)

# Shift with different amounts
SLL $t7, $t0, 4          # $t7 = 12 << 4 = 192
SRL $t8, $t0, 2          # $t8 = 12 >> 2 = 3
