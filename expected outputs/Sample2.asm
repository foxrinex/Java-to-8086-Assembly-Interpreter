.MODEL SMALL
.STACK 100h

.DATA
    upper DW 0
    count DW 0
    ch DB 0
    CRLF_STR DB 13, 10, '$'
    STR_0 DB 'Enter lowercase letter: $'
    STR_1 DB 'Uppercase: $'
    STR_2 DB 'Enter count: $'

MAIN PROC
    MOV AX, @DATA
    MOV DS, AX

    LEA DX, STR_0
    MOV AH, 09h
    INT 21h

    MOV AH, 01h
    INT 21h

    MOV ch, AL

    CALL PRINT_CRLF

    MOV AH, 0
    MOV AL, ch
    SUB AX, 32
    MOV upper, AX

    LEA DX, STR_1
    MOV AH, 09h
    INT 21h

    MOV AX, upper
    MOV DL, AL
    MOV AH, 02h
    INT 21h

    CALL PRINT_CRLF

    LEA DX, STR_2
    MOV AH, 09h
    INT 21h

    MOV count, 0

READ_INT_START_0:
    MOV AH, 01h
    INT 21h

    CMP AL, 13
    JE READ_INT_DONE_1

    CMP AL, '0'
    JL READ_INT_DONE_1
    CMP AL, '9'
    JG READ_INT_DONE_1

    SUB AL, '0'
    MOV AH, 0
    MOV BX, AX

    MOV AX, count
    MOV CX, 10
    MUL CX
    ADD AX, BX
    MOV count, AX

    JMP READ_INT_START_0

READ_INT_DONE_1:

    CALL PRINT_CRLF

LOOP_START_2:
    MOV AX, count
    PUSH AX
    MOV AX, 0
    MOV BX, AX
    POP AX
    CMP AX, BX
    JLE LOOP_END_3

    MOV AX, count
    PUSH AX
    CALL PRINT_INT
    POP BX

    MOV DL, ' '
    MOV AH, 02h
    INT 21h

    MOV AX, count
    SUB AX, 1
    MOV count, AX

    JMP LOOP_START_2
LOOP_END_3:

    MOV AH, 4Ch
    INT 21h
MAIN ENDP

PRINT_CRLF PROC
    PUSH AX
    PUSH DX

    LEA DX, CRLF_STR
    MOV AH, 09h
    INT 21h

    POP DX
    POP AX
    RET
PRINT_CRLF ENDP

PRINT_INT PROC
    PUSH BP
    MOV BP, SP
    PUSH AX
    PUSH BX
    PUSH CX
    PUSH DX

    MOV AX, [BP+4]
    MOV CX, 0
    MOV BX, 10

    CMP AX, 0
    JNE DIV_LOOP

    MOV DL, '0'
    MOV AH, 02h
    INT 21h
    JMP PRINT_DONE

DIV_LOOP:
    CMP AX, 0
    JE POP_LOOP

    MOV DX, 0
    DIV BX
    ADD DL, '0'
    PUSH DX
    INC CX
    JMP DIV_LOOP

POP_LOOP:
    CMP CX, 0
    JE PRINT_DONE

    POP DX
    MOV AH, 02h
    INT 21h
    DEC CX
    JMP POP_LOOP

PRINT_DONE:
    POP DX
    POP CX
    POP BX
    POP AX
    POP BP
    RET
PRINT_INT ENDP

END MAIN