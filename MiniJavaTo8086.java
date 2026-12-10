import java.util.ArrayList;
import java.util.List;

public class MiniJavaTo8086 {

    private int labelId = 0;
    private int strId = 0;

    private String activeInputBuf = null;
    private String activeLenVar = null;

    private List<String> intVarNames = new ArrayList<>();
    private List<String> intVarVals = new ArrayList<>();

    private List<String> charVarNames = new ArrayList<>();
    private List<String> charVarVals = new ArrayList<>();

    private List<String> charArrNames = new ArrayList<>();
    private List<Integer> charArrSizes = new ArrayList<>();

    private List<String> intArrNames = new ArrayList<>();
    private List<Integer> intArrSizes = new ArrayList<>();

    private List<String> strLabels = new ArrayList<>();
    private List<String> strValues = new ArrayList<>();

    private List<String> helperProcs = new ArrayList<>();

    private List<String> methodNames = new ArrayList<>();
    private List<String> methodReturnTypes = new ArrayList<>();
    private List<String> methodParamLists = new ArrayList<>();

    private List<String> breakStack = new ArrayList<>();
    private List<String> continueStack = new ArrayList<>();

    private List<String> currentExitLabels = new ArrayList<>();

    private List<String> macroCode = new ArrayList<>();
    private List<String> mainCode = new ArrayList<>();
    private List<String> procCode = new ArrayList<>();

    private String nextLabel(String base) {
        String name = base + "_" + labelId;
        labelId = labelId + 1;
        return name;
    }

    private int indexOfName(List<String> names, String target) {
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equals(target)) {
                return i;
            }
        }
        return -1;
    }

    private void setVarEntry(List<String> names, List<String> vals, String name, String val) {
        int idx = indexOfName(names, name);

        if (idx == -1) {
            names.add(name);
            vals.add(val);
        } else {
            vals.set(idx, val);
        }
    }

    private void addArrayEntry(List<String> names, List<Integer> sizes, String name, int size) {
        int idx = indexOfName(names, name);

        if (idx == -1) {
            names.add(name);
            sizes.add(size);
        } else {
            sizes.set(idx, size);
        }
    }

    private int getArraySize(List<String> names, List<Integer> sizes, String name) {
        int idx = indexOfName(names, name);

        if (idx == -1) {
            return 0;
        }

        return sizes.get(idx);
    }

    private void addHelperProc(String procName) {
        for (int i = 0; i < helperProcs.size(); i++) {
            if (helperProcs.get(i).equals(procName)) {
                return;
            }
        }

        helperProcs.add(procName);
    }

    private boolean hasHelperProc(String procName) {
        return indexOfName(helperProcs, procName) != -1;
    }

    private String addStringLiteral(String rawText) {
        String label = "STR_" + strId;
        strId = strId + 1;

        strLabels.add(label);
        strValues.add(rawText + "$");

        return label;
    }

    private boolean isCharVar(String name) {
        return indexOfName(charVarNames, name.trim()) != -1;
    }

    private boolean isIntVar(String name) {
        return indexOfName(intVarNames, name.trim()) != -1;
    }

    private boolean isCharArr(String name) {
        return indexOfName(charArrNames, name.trim()) != -1;
    }

    private boolean isIntArr(String name) {
        return indexOfName(intArrNames, name.trim()) != -1;
    }

    private int findMethodIndex(String name) {
        return indexOfName(methodNames, name.trim());
    }

    private String currentExitLabel() {
        if (currentExitLabels.isEmpty()) {
            return null;
        }
        return currentExitLabels.get(currentExitLabels.size() - 1);
    }

    public String translate(String javaSource) {
        labelId = 0;
        strId = 0;
        activeInputBuf = null;
        activeLenVar = null;

        intVarNames.clear();
        intVarVals.clear();
        charVarNames.clear();
        charVarVals.clear();
        charArrNames.clear();
        charArrSizes.clear();
        intArrNames.clear();
        intArrSizes.clear();
        strLabels.clear();
        strValues.clear();
        helperProcs.clear();
        methodNames.clear();
        methodReturnTypes.clear();
        methodParamLists.clear();
        breakStack.clear();
        continueStack.clear();
        currentExitLabels.clear();
        macroCode.clear();
        mainCode.clear();
        procCode.clear();

        String[] lines = javaSource.split("\\R");

        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();

            if (isCustomMethodHeader(trimmed)) {
                preRegisterCustomMethodHeader(trimmed);
            }
        }

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();

            if (line.isEmpty()) {
                continue;
            }

            if (isBoilerplateLine(line)) {
                continue;
            }

            if (isCustomMethodHeader(line)) {
                i = parseCustomMethod(lines, i);
                continue;
            }

            if (line.startsWith("char[] ") && line.contains("= new char[") && line.endsWith("];")) {
                parseCharArrayDecl(line);
                continue;
            }

            if (line.startsWith("int[] ") && line.contains("= new int[") && line.endsWith("];")) {
                parseIntArrayDecl(line);
                continue;
            }

            if (line.startsWith("int ") && line.endsWith(".length();") && line.contains("=")) {
                parseLengthFromLine(line);
                continue;
            }

            int nextIdx = parseStatement(lines, i, mainCode);
            i = nextIdx;
        }

        return assembleOutput();
    }

    private boolean isBoilerplateLine(String line) {
        if (line.startsWith("import ")) {
            return true;
        }

        if (line.startsWith("public class ") || line.startsWith("class ")) {
            return true;
        }

        if (line.contains("public static void main(")) {
            return true;
        }

        if (line.contains("new Scanner(") || (line.startsWith("Scanner ") && line.endsWith(";"))) {
            return true;
        }

        if (line.startsWith("String ") && line.contains(".nextLine()")) {
            return true;
        }

        if (line.startsWith("if (") && line.contains("== null)")) {
            return true;
        }

        if (line.endsWith(".close();")) {
            return true;
        }

        if (line.equals("}") && mainCode.isEmpty() && procCode.isEmpty()) {
            return true;
        }

        return false;
    }

    private boolean isCustomMethodHeader(String line) {
        if (line.contains("public static void main(")) {
            return false;
        }

        if (!line.endsWith(") {")) {
            return false;
        }

        int parenIdx = line.indexOf('(');
        if (parenIdx == -1) {
            return false;
        }

        String beforeParen = line.substring(0, parenIdx).trim();
        return beforeParen.startsWith("static ") || beforeParen.startsWith("public static ");
    }

    private void preRegisterCustomMethodHeader(String line) {
        int openParen = line.indexOf('(');
        int closeParen = line.lastIndexOf(')');

        String prefix = line.substring(0, openParen).trim();
        String paramsRaw = line.substring(openParen + 1, closeParen).trim();

        String[] prefixTokens = prefix.split("\\s+");
        String returnType = prefixTokens[prefixTokens.length - 2];
        String methodName = prefixTokens[prefixTokens.length - 1];

        if (findMethodIndex(methodName) != -1) {
            return;
        }

        methodNames.add(methodName);
        methodReturnTypes.add(returnType);
        methodParamLists.add(paramsRaw);

        if (!paramsRaw.isEmpty()) {
            String[] paramItems = paramsRaw.split(",");

            for (int p = 0; p < paramItems.length; p++) {
                String item = paramItems[p].trim();
                String[] parts = item.split("\\s+");
                String pType = parts[0].trim();
                String pName = parts[1].trim();

                if (pType.equals("char")) {
                    setVarEntry(charVarNames, charVarVals, pName, "0");
                } else {
                    setVarEntry(intVarNames, intVarVals, pName, "0");
                }
            }
        }
    }

    private int parseCustomMethod(String[] lines, int startIndex) {
        String header = lines[startIndex].trim();
        int openParen = header.indexOf('(');
        int closeParen = header.lastIndexOf(')');

        String prefix = header.substring(0, openParen).trim();
        String paramsRaw = header.substring(openParen + 1, closeParen).trim();

        String[] prefixTokens = prefix.split("\\s+");
        String returnType = prefixTokens[prefixTokens.length - 2];
        String methodName = prefixTokens[prefixTokens.length - 1];

        if (findMethodIndex(methodName) == -1) {
            methodNames.add(methodName);
            methodReturnTypes.add(returnType);
            methodParamLists.add(paramsRaw);
        }

        List<String> paramNames = new ArrayList<>();
        List<String> paramTypes = new ArrayList<>();

        if (!paramsRaw.isEmpty()) {
            String[] paramItems = paramsRaw.split(",");
            for (int p = 0; p < paramItems.length; p++) {
                String item = paramItems[p].trim();
                String[] parts = item.split("\\s+");
                String pType = parts[0].trim();
                String pName = parts[1].trim();
                paramTypes.add(pType);
                paramNames.add(pName);

                if (pType.equals("char")) {
                    setVarEntry(charVarNames, charVarVals, pName, "0");
                } else {
                    setVarEntry(intVarNames, intVarVals, pName, "0");
                }
            }
        }

        String macroName = "LOAD_" + methodName.toUpperCase() + "_ARGS";
        StringBuilder macroHeader = new StringBuilder();
        macroHeader.append(macroName).append(" MACRO ");

        for (int p = 0; p < paramNames.size(); p++) {
            if (p > 0) {
                macroHeader.append(", ");
            }
            macroHeader.append("P").append(p);
        }

        macroCode.add(macroHeader.toString());

        for (int p = 0; p < paramNames.size(); p++) {
            String pName = paramNames.get(p);
            String pType = paramTypes.get(p);
            String argMacroParam = "P" + p;

            if (pType.equals("char")) {
                macroCode.add("    MOV AX, " + argMacroParam);
                macroCode.add("    MOV " + pName + ", AL");
            } else {
                macroCode.add("    MOV AX, " + argMacroParam);
                macroCode.add("    MOV " + pName + ", AX");
            }
        }

        macroCode.add("ENDM");
        macroCode.add("");

        String procLabel = methodName.toUpperCase();
        String exitLabel = procLabel + "_EXIT";
        currentExitLabels.add(exitLabel);

        procCode.add(procLabel + " PROC");
        procCode.add("    PUSH BX");
        procCode.add("    PUSH CX");
        procCode.add("    PUSH DX");
        procCode.add("");

        int i = startIndex + 1;
        int depth = 1;

        while (i < lines.length && depth > 0) {
            String cur = lines[i].trim();

            if (cur.equals("}")) {
                depth = depth - 1;
                if (depth == 0) {
                    break;
                }
                i = i + 1;
                continue;
            }

            i = parseStatement(lines, i, procCode) + 1;
        }

        procCode.add(exitLabel + ":");
        procCode.add("    POP DX");
        procCode.add("    POP CX");
        procCode.add("    POP BX");
        procCode.add("    RET");
        procCode.add(procLabel + " ENDP");
        procCode.add("");

        currentExitLabels.remove(currentExitLabels.size() - 1);

        return i;
    }

    private int parseSizeOrDefault(String sizeToken, int fallbackSize) {
        String trimmed = sizeToken.trim();
        if (trimmed.isEmpty()) {
            return fallbackSize;
        }

        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                return fallbackSize;
            }
        }

        int parsed = Integer.parseInt(trimmed);
        if (parsed <= 0) {
            return fallbackSize;
        }
        return parsed;
    }

    private void parseCharArrayDecl(String line) {
        int eqIdx = line.indexOf('=');
        String name = line.substring("char[] ".length(), eqIdx).trim();

        int openB = line.indexOf('[', eqIdx);
        int closeB = line.indexOf(']', openB);
        String sizeToken = line.substring(openB + 1, closeB).trim();
        int size = parseSizeOrDefault(sizeToken, 64);

        addArrayEntry(charArrNames, charArrSizes, name, size);

        if (activeInputBuf == null) {
            activeInputBuf = name;
        }
    }

    private void parseIntArrayDecl(String line) {
        int eqIdx = line.indexOf('=');
        String name = line.substring("int[] ".length(), eqIdx).trim();

        int openB = line.indexOf('[', eqIdx);
        int closeB = line.indexOf(']', openB);
        String sizeToken = line.substring(openB + 1, closeB).trim();
        int size = parseSizeOrDefault(sizeToken, 64);

        addArrayEntry(intArrNames, intArrSizes, name, size);
    }

    private void parseLengthFromLine(String line) {
        int eqIdx = line.indexOf('=');
        String lenName = line.substring("int ".length(), eqIdx).trim();

        setVarEntry(intVarNames, intVarVals, lenName, "0");
        activeLenVar = lenName;

        if (activeInputBuf != null) {
            int maxLen = getArraySize(charArrNames, charArrSizes, activeInputBuf) - 1;
            emitReadLineLoop(activeInputBuf, maxLen, lenName, mainCode);
        }
    }

    private void emitReadLineLoop(String bufName, int maxLen, String lenVar, List<String> target) {
        String loopStart = nextLabel("READ_START");
        String loopDone = nextLabel("READ_DONE");

        target.add("    MOV " + lenVar + ", 0");
        target.add("");

        target.add(loopStart + ":");
        target.add("    MOV AH, 01h");
        target.add("    INT 21h");
        target.add("");

        target.add("    CMP AL, 13");
        target.add("    JE " + loopDone);
        target.add("");

        target.add("    MOV BX, " + lenVar);
        target.add("    MOV " + bufName + "[BX], AL");
        target.add("    INC " + lenVar);
        target.add("");

        target.add("    MOV AX, " + lenVar);
        target.add("    CMP AX, " + maxLen);
        target.add("    JL " + loopStart);
        target.add("");

        target.add(loopDone + ":");
        target.add("");
    }

    private boolean isSingleCharInputExpr(String rhs) {
        String trimmed = rhs.trim();

        if (trimmed.equals("System.in.read()") || trimmed.equals("(char) System.in.read()")) {
            return true;
        }

        if (trimmed.endsWith(".next().charAt(0)")) {
            return true;
        }

        return false;
    }

    private void emitReadSingleCharToVar(String varName, List<String> target) {
        String retryLabel = nextLabel("READ_CH_RETRY");

        addHelperProc("PRINT_CRLF");

        target.add(retryLabel + ":");
        target.add("    MOV AH, 01h");
        target.add("    INT 21h");
        target.add("");

        target.add("    CMP AL, 13");
        target.add("    JE " + retryLabel);
        target.add("    CMP AL, 10");
        target.add("    JE " + retryLabel);
        target.add("");

        if (isCharVar(varName)) {
            target.add("    MOV " + varName + ", AL");
        } else {
            target.add("    MOV AH, 0");
            target.add("    MOV " + varName + ", AX");
        }
        target.add("");

        target.add("    CALL PRINT_CRLF");
        target.add("");
    }

    private void emitReadSingleCharToArray(String arrName, String idxExpr, List<String> target) {
        String retryLabel = nextLabel("READ_ARR_CH_RETRY");

        addHelperProc("PRINT_CRLF");

        emitExprToAx(idxExpr, target);
        target.add("    PUSH AX");
        target.add("");

        target.add(retryLabel + ":");
        target.add("    MOV AH, 01h");
        target.add("    INT 21h");
        target.add("");

        target.add("    CMP AL, 13");
        target.add("    JE " + retryLabel);
        target.add("    CMP AL, 10");
        target.add("    JE " + retryLabel);
        target.add("");

        target.add("    MOV AH, 0");
        target.add("    PUSH AX");
        target.add("");

        target.add("    POP DX");
        target.add("    POP BX");
        target.add("    MOV AL, DL");
        target.add("    MOV " + arrName + "[BX], AL");
        target.add("");

        target.add("    CALL PRINT_CRLF");
        target.add("");
    }

    private void emitReadIntToVar(String varName, List<String> target) {
        String loopStart = nextLabel("READ_INT_START");
        String loopDone = nextLabel("READ_INT_DONE");

        target.add("    MOV " + varName + ", 0");
        target.add("");

        target.add(loopStart + ":");
        target.add("    MOV AH, 01h");
        target.add("    INT 21h");
        target.add("");

        target.add("    CMP AL, 13");
        target.add("    JE " + loopDone);
        target.add("");

        target.add("    CMP AL, '0'");
        target.add("    JL " + loopDone);
        target.add("    CMP AL, '9'");
        target.add("    JG " + loopDone);
        target.add("");

        target.add("    SUB AL, '0'");
        target.add("    MOV AH, 0");
        target.add("    MOV BX, AX");
        target.add("");

        target.add("    MOV AX, " + varName);
        target.add("    MOV CX, 10");
        target.add("    MUL CX");
        target.add("    ADD AX, BX");
        target.add("    MOV " + varName + ", AX");
        target.add("");

        target.add("    JMP " + loopStart);
        target.add("");

        target.add(loopDone + ":");
        target.add("");
    }

    private void emitPrintArg(String arg, List<String> target) {
        String trimmedArg = arg.trim();

        if (trimmedArg.startsWith("\"") && trimmedArg.endsWith("\"")) {
            String text = trimmedArg.substring(1, trimmedArg.length() - 1);
            String lbl = addStringLiteral(text);

            target.add("    LEA DX, " + lbl);
            target.add("    MOV AH, 09h");
            target.add("    INT 21h");
            target.add("");
        } else if (trimmedArg.startsWith("'") && trimmedArg.endsWith("'")) {
            target.add("    MOV DL, " + trimmedArg);
            target.add("    MOV AH, 02h");
            target.add("    INT 21h");
            target.add("");
        } else if (trimmedArg.startsWith("(char) ")) {
            String innerExpr = trimmedArg.substring("(char) ".length()).trim();
            emitExprToAx(innerExpr, target);

            target.add("    MOV DL, AL");
            target.add("    MOV AH, 02h");
            target.add("    INT 21h");
            target.add("");
        } else if (isCharVar(trimmedArg)) {
            target.add("    MOV DL, " + trimmedArg);
            target.add("    MOV AH, 02h");
            target.add("    INT 21h");
            target.add("");
        } else if (trimmedArg.contains("[") && trimmedArg.endsWith("]")
                && isCharArr(trimmedArg.substring(0, trimmedArg.indexOf('[')).trim())) {
            emitArrayReadToAx(trimmedArg, target);

            target.add("    MOV DL, AL");
            target.add("    MOV AH, 02h");
            target.add("    INT 21h");
            target.add("");
        } else {
            addHelperProc("PRINT_INT");
            emitExprToAx(trimmedArg, target);

            target.add("    PUSH AX");
            target.add("    CALL PRINT_INT");
            target.add("    POP BX");
            target.add("");
        }
    }

    private boolean isMethodCallExpr(String expr) {
        String trimmed = expr.trim();
        int openParen = trimmed.indexOf('(');
        if (openParen <= 0 || !trimmed.endsWith(")")) {
            return false;
        }
        String name = trimmed.substring(0, openParen).trim();
        return findMethodIndex(name) != -1;
    }

    private void emitMethodCallToAx(String callExpr, List<String> target) {
        String trimmed = callExpr.trim();
        int openParen = trimmed.indexOf('(');
        int closeParen = trimmed.lastIndexOf(')');

        String methodName = trimmed.substring(0, openParen).trim();
        String argsRaw = trimmed.substring(openParen + 1, closeParen).trim();

        String macroName = "LOAD_" + methodName.toUpperCase() + "_ARGS";
        String procLabel = methodName.toUpperCase();

        if (argsRaw.isEmpty()) {
            target.add("    " + macroName);
        } else {
            String[] argItems = argsRaw.split(",");
            StringBuilder callLine = new StringBuilder();
            callLine.append("    ").append(macroName).append(" ");

            for (int i = 0; i < argItems.length; i++) {
                String oneArg = argItems[i].trim();
                if (isCharVar(oneArg)) {
                    target.add("    MOV AH, 0");
                    target.add("    MOV AL, " + oneArg);
                    target.add("    PUSH AX");
                } else {
                    emitExprToAx(oneArg, target);
                    target.add("    PUSH AX");
                }
            }

            for (int i = argItems.length - 1; i >= 0; i--) {
                String regTmp = (i == 0) ? "DX" : ((i == 1) ? "CX" : "BX");
                target.add("    POP " + regTmp);
            }

            for (int i = 0; i < argItems.length; i++) {
                if (i > 0) {
                    callLine.append(", ");
                }
                String regTmp = (i == 0) ? "DX" : ((i == 1) ? "CX" : "BX");
                callLine.append(regTmp);
            }

            target.add(callLine.toString());
        }

        target.add("    CALL " + procLabel);
        target.add("");
    }

    private boolean isIncDecExpr(String expr) {
        String trimmed = expr.trim();

        if (trimmed.endsWith("++") || trimmed.endsWith("--")) {
            String operand = trimmed.substring(0, trimmed.length() - 2).trim();
            return !operand.isEmpty();
        }

        if (trimmed.startsWith("++") || trimmed.startsWith("--")) {
            String operand = trimmed.substring(2).trim();
            return !operand.isEmpty();
        }

        return false;
    }

    private void emitIncDecExpr(String expr, List<String> target) {
        String trimmed = expr.trim();
        boolean isInc = false;
        String operand = "";

        if (trimmed.endsWith("++")) {
            isInc = true;
            operand = trimmed.substring(0, trimmed.length() - 2).trim();
        } else if (trimmed.endsWith("--")) {
            isInc = false;
            operand = trimmed.substring(0, trimmed.length() - 2).trim();
        } else if (trimmed.startsWith("++")) {
            isInc = true;
            operand = trimmed.substring(2).trim();
        } else if (trimmed.startsWith("--")) {
            isInc = false;
            operand = trimmed.substring(2).trim();
        } else {
            throw new IllegalArgumentException("Unsupported increment/decrement expression: " + expr);
        }

        if (operand.contains("[") && operand.endsWith("]")) {
            int openB = operand.indexOf('[');
            int closeB = operand.indexOf(']');
            String arrName = operand.substring(0, openB).trim();
            String idxExpr = operand.substring(openB + 1, closeB).trim();

            if (isIntArr(arrName)) {
                emitExprToAx(idxExpr, target);
                target.add("    MOV BX, 2");
                target.add("    MUL BX");
                target.add("    MOV BX, AX");
                target.add("    MOV AX, " + arrName + "[BX]");
                target.add(isInc ? "    INC AX" : "    DEC AX");
                target.add("    MOV " + arrName + "[BX], AX");
                target.add("");
                return;
            }

            emitExprToAx(idxExpr, target);
            target.add("    MOV BX, AX");
            target.add("    MOV AL, " + arrName + "[BX]");
            target.add(isInc ? "    INC AL" : "    DEC AL");
            target.add("    MOV " + arrName + "[BX], AL");
            target.add("");
            return;
        }

        if (isCharVar(operand)) {
            target.add("    MOV AL, " + operand);
            target.add(isInc ? "    INC AL" : "    DEC AL");
            target.add("    MOV " + operand + ", AL");
            target.add("");
            return;
        }

        if (!isIntVar(operand)) {
            setVarEntry(intVarNames, intVarVals, operand, "0");
        }

        target.add(isInc ? "    INC " + operand : "    DEC " + operand);
        target.add("");
    }

    private int parseStatement(String[] lines, int index, List<String> target) {
        String line = lines[index].trim();

        if (line.isEmpty() || line.equals("{")) {
            return index;
        }

        if (isBoilerplateLine(line)) {
            return index;
        }

        if (line.equals("break;")) {
            if (breakStack.isEmpty()) {
                throw new IllegalArgumentException("break outside of loop");
            }
            String targetLabel = breakStack.get(breakStack.size() - 1);
            target.add("    JMP " + targetLabel);
            target.add("");
            return index;
        }

        if (line.equals("continue;")) {
            if (continueStack.isEmpty()) {
                throw new IllegalArgumentException("continue outside of loop");
            }
            String targetLabel = continueStack.get(continueStack.size() - 1);
            target.add("    JMP " + targetLabel);
            target.add("");
            return index;
        }

        if (line.startsWith("return") && line.endsWith(";")) {
            String retExpr = line.substring("return".length(), line.length() - 1).trim();
            if (!retExpr.isEmpty()) {
                emitExprToAx(retExpr, target);
            }
            String exitLbl = currentExitLabel();
            if (exitLbl != null) {
                target.add("    JMP " + exitLbl);
            } else {
                target.add("    MOV AH, 4Ch");
                target.add("    INT 21h");
            }
            target.add("");
            return index;
        }

        if (line.startsWith("for (") && line.endsWith(") {")) {
            return parseForLoop(lines, index, target);
        }

        if (line.startsWith("if (") && line.endsWith(") {")) {
            return parseIfElse(lines, index, target);
        }

        if (line.startsWith("while (") && line.endsWith(") {")) {
            return parseWhileLoop(lines, index, target);
        }

        if (line.equals("System.out.println();")) {
            addHelperProc("PRINT_CRLF");
            target.add("    CALL PRINT_CRLF");
            target.add("");
            return index;
        }

        if (line.startsWith("System.out.println(") && line.endsWith(");")) {
            String arg = line.substring("System.out.println(".length(), line.length() - 2).trim();

            if (!arg.isEmpty()) {
                emitPrintArg(arg, target);
            }

            addHelperProc("PRINT_CRLF");
            target.add("    CALL PRINT_CRLF");
            target.add("");
            return index;
        }

        if (line.startsWith("System.out.print(") && line.endsWith(");")) {
            String arg = line.substring("System.out.print(".length(), line.length() - 2).trim();
            emitPrintArg(arg, target);
            return index;
        }

        if (line.startsWith("int[] ") && line.contains("= new int[") && line.endsWith("];")) {
            parseIntArrayDecl(line);
            return index;
        }

        if (line.startsWith("char[] ") && line.contains("= new char[") && line.endsWith("];")) {
            parseCharArrayDecl(line);
            return index;
        }

        if (line.startsWith("int ") && line.endsWith(";")) {
            emitIntDecl(line, target);
            return index;
        }

        if (line.startsWith("char ") && line.endsWith(";")) {
            emitCharDecl(line, target);
            return index;
        }

        if (!line.contains("=") && line.endsWith(");") && isMethodCallExpr(line.substring(0, line.length() - 1))) {
            emitMethodCallToAx(line.substring(0, line.length() - 1), target);
            return index;
        }

        if (!line.contains("=") && line.endsWith(";") && isIncDecExpr(line.substring(0, line.length() - 1))) {
            emitIncDecExpr(line.substring(0, line.length() - 1), target);
            return index;
        }

        if (line.contains("=") && line.endsWith(";")) {
            emitAssignment(line, target);
            return index;
        }

        if (line.equals("}")) {
            return index;
        }

        throw new IllegalArgumentException("Unsupported Java line: " + line);
    }

    private boolean isCharAtCopyLoopBlock(String[] lines, int startIndex) {
        if (activeLenVar == null) {
            return false;
        }

        int i = startIndex + 1;
        int depth = 1;

        while (i < lines.length && depth > 0) {
            String cur = lines[i].trim();

            if (cur.contains(".charAt(") && !cur.contains(".next()") && !cur.contains("System.in")) {
                return true;
            }

            if (cur.endsWith("{")) {
                depth = depth + 1;
            }

            if (cur.equals("}")) {
                depth = depth - 1;
            }

            if (depth > 0) {
                i = i + 1;
            }
        }

        return false;
    }

    private int skipBraceBlock(String[] lines, int startIndex) {
        int i = startIndex + 1;
        int depth = 1;

        while (i < lines.length && depth > 0) {
            String cur = lines[i].trim();

            if (cur.endsWith("{")) {
                depth = depth + 1;
            }

            if (cur.equals("}")) {
                depth = depth - 1;
            }

            if (depth > 0) {
                i = i + 1;
            }
        }

        return i;
    }

    private int parseForLoop(String[] lines, int startIndex, List<String> target) {
        if (isCharAtCopyLoopBlock(lines, startIndex)) {
            return skipBraceBlock(lines, startIndex);
        }

        String header = lines[startIndex].trim();
        String inside = header.substring("for (".length(), header.length() - ") {".length()).trim();

        String[] parts = inside.split(";");
        String initPart = parts[0].trim();
        String condPart = parts[1].trim();
        String stepPart = parts[2].trim();

        if (initPart.startsWith("int ")) {
            emitIntDecl(initPart + ";", target);
        } else if (!initPart.isEmpty()) {
            emitAssignment(initPart + ";", target);
        }

        String startLabel = nextLabel("FOR_START");
        String stepLabel = nextLabel("FOR_STEP");
        String endLabel = nextLabel("FOR_END");

        breakStack.add(endLabel);
        continueStack.add(stepLabel);

        target.add(startLabel + ":");
        emitConditionJumpOnFalse(condPart, endLabel, target);

        int i = startIndex + 1;

        while (i < lines.length && !lines[i].trim().equals("}")) {
            i = parseStatement(lines, i, target) + 1;
        }

        target.add(stepLabel + ":");
        emitForStep(stepPart, target);

        target.add("    JMP " + startLabel);
        target.add(endLabel + ":");
        target.add("");

        breakStack.remove(breakStack.size() - 1);
        continueStack.remove(continueStack.size() - 1);

        return i;
    }

    private void emitForStep(String step, List<String> target) {
        String trimmed = step.trim();

        if (isIncDecExpr(trimmed)) {
            emitIncDecExpr(trimmed, target);
            return;
        }

        if (trimmed.contains("=")) {
            emitAssignment(trimmed + ";", target);
            return;
        }

        throw new IllegalArgumentException("Unsupported for-loop step: " + step);
    }

    private int parseIfElse(String[] lines, int startIndex, List<String> target) {
        String endLabel = nextLabel("ENDIF");
        int endLineIdx = parseIfChainBranch(lines, startIndex, endLabel, target);

        target.add(endLabel + ":");
        target.add("");

        return endLineIdx;
    }

    private int parseIfChainBranch(String[] lines, int headerIndex, String endLabel, List<String> target) {
        String header = lines[headerIndex].trim();
        String cond = "";

        if (header.startsWith("if (") && header.endsWith(") {")) {
            cond = header.substring("if (".length(), header.length() - ") {".length()).trim();
        } else if (header.startsWith("} else if (") && header.endsWith(") {")) {
            cond = header.substring("} else if (".length(), header.length() - ") {".length()).trim();
        } else {
            throw new IllegalArgumentException("Unsupported if/else-if header: " + header);
        }

        String nextBranchLabel = nextLabel("ELSE");
        emitConditionJumpOnFalse(cond, nextBranchLabel, target);

        int i = headerIndex + 1;
        int depth = 1;

        while (i < lines.length && depth > 0) {
            String current = lines[i].trim();

            if (depth == 1 && current.startsWith("} else if (") && current.endsWith(") {")) {
                target.add("    JMP " + endLabel);
                target.add("");

                target.add(nextBranchLabel + ":");
                target.add("");

                return parseIfChainBranch(lines, i, endLabel, target);
            }

            if (depth == 1 && current.equals("} else {")) {
                target.add("    JMP " + endLabel);
                target.add("");

                target.add(nextBranchLabel + ":");
                target.add("");

                i = i + 1;

                while (i < lines.length && depth > 0) {
                    String elseLine = lines[i].trim();

                    if (elseLine.equals("}")) {
                        depth = depth - 1;
                        if (depth == 0) {
                            break;
                        }
                        i = i + 1;
                        continue;
                    }

                    int parsedIdx = parseStatement(lines, i, target);
                    i = parsedIdx + 1;
                }

                return i;
            }

            if (current.equals("}")) {
                depth = depth - 1;
                if (depth == 0) {
                    target.add(nextBranchLabel + ":");
                    target.add("");
                    break;
                }
                i = i + 1;
                continue;
            }

            int parsedIdx = parseStatement(lines, i, target);
            i = parsedIdx + 1;
        }

        return i;
    }

    private int parseWhileLoop(String[] lines, int startIndex, List<String> target) {
        String header = lines[startIndex].trim();
        String cond = header.substring("while (".length(), header.length() - ") {".length()).trim();

        String startLabel = nextLabel("LOOP_START");
        String endLabel = nextLabel("LOOP_END");

        breakStack.add(endLabel);
        continueStack.add(startLabel);

        target.add(startLabel + ":");
        emitConditionJumpOnFalse(cond, endLabel, target);

        int i = startIndex + 1;

        while (i < lines.length && !lines[i].trim().equals("}")) {
            i = parseStatement(lines, i, target) + 1;
        }

        target.add("    JMP " + startLabel);
        target.add(endLabel + ":");
        target.add("");

        breakStack.remove(breakStack.size() - 1);
        continueStack.remove(continueStack.size() - 1);

        return i;
    }

    private void emitConditionJumpOnFalse(String cond, String falseLabel, List<String> target) {
        String trimmedCond = cond.trim();

        if (trimmedCond.equals("true")) {
            target.add("");
            return;
        }

        if (trimmedCond.equals("false")) {
            target.add("    JMP " + falseLabel);
            target.add("");
            return;
        }

        String op = "";

        if (trimmedCond.contains("<=")) {
            op = "<=";
        } else if (trimmedCond.contains(">=")) {
            op = ">=";
        } else if (trimmedCond.contains("!=")) {
            op = "!=";
        } else if (trimmedCond.contains("==")) {
            op = "==";
        } else if (trimmedCond.contains("<")) {
            op = "<";
        } else if (trimmedCond.contains(">")) {
            op = ">";
        } else {
            emitExprToAx(trimmedCond, target);
            target.add("    CMP AX, 0");
            target.add("    JE " + falseLabel);
            target.add("");
            return;
        }

        int opPos = trimmedCond.indexOf(op);
        String left = trimmedCond.substring(0, opPos).trim();
        String right = trimmedCond.substring(opPos + op.length()).trim();

        emitExprToAx(left, target);
        target.add("    PUSH AX");

        emitExprToAx(right, target);
        target.add("    MOV BX, AX");
        target.add("    POP AX");
        target.add("    CMP AX, BX");

        if (op.equals("<")) {
            target.add("    JGE " + falseLabel);
        } else if (op.equals("<=")) {
            target.add("    JG " + falseLabel);
        } else if (op.equals(">")) {
            target.add("    JLE " + falseLabel);
        } else if (op.equals(">=")) {
            target.add("    JL " + falseLabel);
        } else if (op.equals("==")) {
            target.add("    JNE " + falseLabel);
        } else if (op.equals("!=")) {
            target.add("    JE " + falseLabel);
        }

        target.add("");
    }

    private void emitIntDecl(String line, List<String> target) {
        String body = line.substring("int ".length(), line.length() - 1).trim();

        if (body.contains("=")) {
            int eqIdx = body.indexOf('=');
            String name = body.substring(0, eqIdx).trim();
            String expr = body.substring(eqIdx + 1).trim();

            setVarEntry(intVarNames, intVarVals, name, "0");

            if (isSingleCharInputExpr(expr)) {
                emitReadSingleCharToVar(name, target);
                return;
            }

            if (expr.contains(".nextInt()")) {
                emitReadIntToVar(name, target);
                return;
            }

            emitExprToAx(expr, target);
            target.add("    MOV " + name + ", AX");
            target.add("");
        } else {
            setVarEntry(intVarNames, intVarVals, body.trim(), "0");
        }
    }

    private void emitCharDecl(String line, List<String> target) {
        String body = line.substring("char ".length(), line.length() - 1).trim();

        if (body.contains("=")) {
            int eqIdx = body.indexOf('=');
            String name = body.substring(0, eqIdx).trim();
            String expr = body.substring(eqIdx + 1).trim();

            setVarEntry(charVarNames, charVarVals, name, "0");

            if (isSingleCharInputExpr(expr)) {
                emitReadSingleCharToVar(name, target);
                return;
            }

            emitExprToAx(expr, target);
            target.add("    MOV " + name + ", AL");
            target.add("");
        } else {
            setVarEntry(charVarNames, charVarVals, body.trim(), "0");
        }
    }

    private void emitStoreToVar(String name, List<String> target) {
        if (isCharVar(name)) {
            target.add("    MOV " + name + ", AL");
        } else {
            if (!isIntVar(name)) {
                setVarEntry(intVarNames, intVarVals, name, "0");
            }
            target.add("    MOV " + name + ", AX");
        }
        target.add("");
    }

    private void emitAssignment(String line, List<String> target) {
        String body = line.substring(0, line.length() - 1).trim();
        int eqIdx = body.indexOf('=');
        String lhs = body.substring(0, eqIdx).trim();
        String rhs = body.substring(eqIdx + 1).trim();

        if (isSingleCharInputExpr(rhs)) {
            if (lhs.contains("[") && lhs.endsWith("]")) {
                int openB = lhs.indexOf('[');
                int closeB = lhs.indexOf(']');
                String arrName = lhs.substring(0, openB).trim();
                String idxExpr = lhs.substring(openB + 1, closeB).trim();
                emitReadSingleCharToArray(arrName, idxExpr, target);
            } else {
                if (!isCharVar(lhs) && !isIntVar(lhs)) {
                    setVarEntry(intVarNames, intVarVals, lhs, "0");
                }
                emitReadSingleCharToVar(lhs, target);
            }
            return;
        }

        if (rhs.contains(".nextInt()")) {
            if (!isCharVar(lhs) && !isIntVar(lhs)) {
                setVarEntry(intVarNames, intVarVals, lhs, "0");
            }
            emitReadIntToVar(lhs, target);
            return;
        }

        if (lhs.contains("[") && lhs.endsWith("]")) {
            int openB = lhs.indexOf('[');
            int closeB = lhs.indexOf(']');
            String arrName = lhs.substring(0, openB).trim();
            String idxExpr = lhs.substring(openB + 1, closeB).trim();

            if (isIntArr(arrName)) {
                emitExprToAx(rhs, target);
                target.add("    PUSH AX");

                emitExprToAx(idxExpr, target);
                target.add("    MOV BX, 2");
                target.add("    MUL BX");
                target.add("    MOV BX, AX");
                target.add("    POP AX");
                target.add("    MOV " + arrName + "[BX], AX");
                target.add("");
                return;
            }

            emitExprToAx(rhs, target);
            target.add("    PUSH AX");

            emitExprToAx(idxExpr, target);
            target.add("    MOV BX, AX");
            target.add("    POP AX");
            target.add("    MOV " + arrName + "[BX], AL");
            target.add("");
            return;
        }

        emitExprToAx(rhs, target);
        emitStoreToVar(lhs, target);
    }

    private void emitArrayReadToAx(String expr, List<String> target) {
        int openB = expr.indexOf('[');
        int closeB = expr.indexOf(']');
        String arrName = expr.substring(0, openB).trim();
        String idxExpr = expr.substring(openB + 1, closeB).trim();

        emitExprToAx(idxExpr, target);

        if (isIntArr(arrName)) {
            target.add("    MOV BX, 2");
            target.add("    MUL BX");
            target.add("    MOV BX, AX");
            target.add("    MOV AX, " + arrName + "[BX]");
            return;
        }

        target.add("    MOV BX, AX");
        target.add("    MOV AH, 0");
        target.add("    MOV AL, " + arrName + "[BX]");
    }

    private void emitLoadOperandToAx(String operand, List<String> target) {
        String op = operand.trim();

        if (op.contains("[") && op.endsWith("]")) {
            emitArrayReadToAx(op, target);
            return;
        }

        if (isMethodCallExpr(op)) {
            emitMethodCallToAx(op, target);
            return;
        }

        if (isCharVar(op)) {
            target.add("    MOV AH, 0");
            target.add("    MOV AL, " + op);
        } else {
            target.add("    MOV AX, " + op);
        }
    }

    private void emitOperandOpAx(char foundOp, String operand, List<String> target) {
        String op = operand.trim();

        if (isCharVar(op) || (op.contains("[") && op.endsWith("]")) || isMethodCallExpr(op)) {
            target.add("    PUSH AX");
            emitLoadOperandToAx(op, target);
            target.add("    MOV BX, AX");
            target.add("    POP AX");
            op = "BX";
        }

        if (foundOp == '+') {
            target.add("    ADD AX, " + op);
        } else if (foundOp == '-') {
            target.add("    SUB AX, " + op);
        } else if (foundOp == '*') {
            target.add("    MOV BX, " + op);
            target.add("    MUL BX");
        } else if (foundOp == '/') {
            target.add("    MOV DX, 0");
            target.add("    MOV BX, " + op);
            target.add("    DIV BX");
        } else if (foundOp == '%') {
            target.add("    MOV DX, 0");
            target.add("    MOV BX, " + op);
            target.add("    DIV BX");
            target.add("    MOV AX, DX");
        }
    }

    private void emitExprToAx(String expr, List<String> target) {
        String trimmed = expr.trim();

        if (trimmed.contains("[") && trimmed.endsWith("]")) {
            emitArrayReadToAx(trimmed, target);
            return;
        }

        if (isMethodCallExpr(trimmed)) {
            emitMethodCallToAx(trimmed, target);
            return;
        }

        char[] ops = {'+', '-', '*', '/', '%'};
        int foundPos = -1;
        char foundOp = 0;

        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);

            for (int j = 0; j < ops.length; j++) {
                if (c == ops[j]) {
                    foundPos = i;
                    foundOp = c;
                    break;
                }
            }

            if (foundPos != -1) {
                break;
            }
        }

        if (foundPos == -1) {
            emitLoadOperandToAx(trimmed, target);
            return;
        }

        String left = trimmed.substring(0, foundPos).trim();
        String right = trimmed.substring(foundPos + 1).trim();

        emitLoadOperandToAx(left, target);
        emitOperandOpAx(foundOp, right, target);
    }

    private String assembleOutput() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < macroCode.size(); i++) {
            sb.append(macroCode.get(i)).append("\n");
        }

        if (!macroCode.isEmpty()) {
            sb.append("\n");
        }

        sb.append(".MODEL SMALL\n");
        sb.append(".STACK 100h\n\n");
        sb.append(".DATA\n");

        for (int i = 0; i < intVarNames.size(); i++) {
            sb.append("    ").append(intVarNames.get(i)).append(" DW ").append(intVarVals.get(i)).append("\n");
        }

        for (int i = 0; i < charVarNames.size(); i++) {
            sb.append("    ").append(charVarNames.get(i)).append(" DB ").append(charVarVals.get(i)).append("\n");
        }

        for (int i = 0; i < charArrNames.size(); i++) {
            sb.append("    ").append(charArrNames.get(i)).append(" DB ").append(charArrSizes.get(i)).append(" DUP(0)\n");
        }

        for (int i = 0; i < intArrNames.size(); i++) {
            sb.append("    ").append(intArrNames.get(i)).append(" DW ").append(intArrSizes.get(i)).append(" DUP(0)\n");
        }

        if (hasHelperProc("PRINT_CRLF")) {
            sb.append("    CRLF_STR DB 13, 10, '$'\n");
        }

        for (int i = 0; i < strLabels.size(); i++) {
            sb.append("    ").append(strLabels.get(i)).append(" DB '").append(strValues.get(i)).append("'\n");
        }

        sb.append("\n");
        sb.append("MAIN PROC\n");
        sb.append("    MOV AX, @DATA\n");
        sb.append("    MOV DS, AX\n\n");

        for (int i = 0; i < mainCode.size(); i++) {
            sb.append(mainCode.get(i)).append("\n");
        }

        sb.append("    MOV AH, 4Ch\n");
        sb.append("    INT 21h\n");
        sb.append("MAIN ENDP\n\n");

        for (int i = 0; i < procCode.size(); i++) {
            sb.append(procCode.get(i)).append("\n");
        }

        if (hasHelperProc("PRINT_CRLF")) {
            sb.append(buildPrintCrlfProc()).append("\n");
        }

        if (hasHelperProc("PRINT_INT")) {
            sb.append(buildPrintIntProc()).append("\n");
        }

        sb.append("END MAIN\n");

        return sb.toString();
    }

    private String buildPrintCrlfProc() {
        StringBuilder p = new StringBuilder();

        p.append("PRINT_CRLF PROC\n");
        p.append("    PUSH AX\n");
        p.append("    PUSH DX\n\n");

        p.append("    LEA DX, CRLF_STR\n");
        p.append("    MOV AH, 09h\n");
        p.append("    INT 21h\n\n");

        p.append("    POP DX\n");
        p.append("    POP AX\n");
        p.append("    RET\n");
        p.append("PRINT_CRLF ENDP\n");

        return p.toString();
    }

    private String buildPrintIntProc() {
        StringBuilder p = new StringBuilder();

        p.append("PRINT_INT PROC\n");
        p.append("    PUSH BP\n");
        p.append("    MOV BP, SP\n");
        p.append("    PUSH AX\n");
        p.append("    PUSH BX\n");
        p.append("    PUSH CX\n");
        p.append("    PUSH DX\n\n");

        p.append("    MOV AX, [BP+4]\n");
        p.append("    MOV CX, 0\n");
        p.append("    MOV BX, 10\n\n");

        p.append("    CMP AX, 0\n");
        p.append("    JNE DIV_LOOP\n\n");

        p.append("    MOV DL, '0'\n");
        p.append("    MOV AH, 02h\n");
        p.append("    INT 21h\n");
        p.append("    JMP PRINT_DONE\n\n");

        p.append("DIV_LOOP:\n");
        p.append("    CMP AX, 0\n");
        p.append("    JE POP_LOOP\n\n");

        p.append("    MOV DX, 0\n");
        p.append("    DIV BX\n");
        p.append("    ADD DL, '0'\n");
        p.append("    PUSH DX\n");
        p.append("    INC CX\n");
        p.append("    JMP DIV_LOOP\n\n");

        p.append("POP_LOOP:\n");
        p.append("    CMP CX, 0\n");
        p.append("    JE PRINT_DONE\n\n");

        p.append("    POP DX\n");
        p.append("    MOV AH, 02h\n");
        p.append("    INT 21h\n");
        p.append("    DEC CX\n");
        p.append("    JMP POP_LOOP\n\n");

        p.append("PRINT_DONE:\n");
        p.append("    POP DX\n");
        p.append("    POP CX\n");
        p.append("    POP BX\n");
        p.append("    POP AX\n");
        p.append("    POP BP\n");
        p.append("    RET\n");
        p.append("PRINT_INT ENDP\n");

        return p.toString();
    }

    public static void main(String[] args) {
        String sampleJava = "";

        MiniJavaTo8086 translator = new MiniJavaTo8086();
        String asm = translator.translate(sampleJava);

        System.out.println(asm);
    }
}