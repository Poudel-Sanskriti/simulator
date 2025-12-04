# Arithmetic instructions test
# Tests: ADDI, ADD, SUB, MUL

# Initialize values using ADDI
ADDI $t0, $zero, 10      # $t0 = 10
ADDI $t1, $zero, 3       # $t1 = 3
ADDI $t2, $t0, 5         # $t2 = $t0 + 5 = 15

# R-type arithmetic
ADD $t3, $t0, $t1        # $t3 = 10 + 3 = 13
SUB $t4, $t0, $t1        # $t4 = 10 - 3 = 7
MUL $t5, $t0, $t1        # $t5 = 10 * 3 = 30

# Chain operations
ADD $t6, $t3, $t4        # $t6 = 13 + 7 = 20
