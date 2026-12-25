package ru.DmN.bpl;

import org.objectweb.asm.ConstantDynamic;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import ru.DmN.bpl.exceptions.ProcessException;
import ru.DmN.bpl.utils.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ClassProcessor extends ClassNode {
    /** Состояние на время обработки {@link #visitEnd()}. */
    private boolean classBytecodeProcessor;
    private String classOldName;          // cnm — старое имя класса (до TRename)
    private Map<String, String> descriptorMap; // dm — карта замен дескрипторов
    private List<MethodNode> methodsToRemove;  // mfr — методы, помеченные на удаление

    public ClassProcessor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visitEnd() {
        super.visitEnd();
        resetState();
        processClassAnnotations();
        processFieldAnnotations();
        processMethodAnnotations();
        flushRemovedMethods();
    }

    /**
     * Сбрасывает всё состояние обработки перед началом нового класса.
     */
    private void resetState() {
        classBytecodeProcessor = false;
        classOldName = null;
        descriptorMap = new HashMap<>();
        methodsToRemove = new ArrayList<>();
    }

    /**
     * Удаляет все методы, помеченные на удаление ({@code @Delete}, {@code @MakeClassInit},
     * {@code @MakeConstructor} и т.п.) из списка методов класса.
     */
    private void flushRemovedMethods() {
        methodsToRemove.forEach(this.methods::remove);
    }

    // ---------------------------------------------------------------------
    // Класс-уровневые аннотации
    // ---------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private void processClassAnnotations() {
        var annotations = CollectionsHelper.combine(this.visibleAnnotations, this.invisibleAnnotations);
        for (AnnotationNode annotationNode : annotations) {
            var desc = processDescriptor(annotationNode.desc);
            if (desc.startsWith("ru/DmN/bpl/annotations/")) {
                var simpleName = desc.substring(desc.lastIndexOf('/') + 1);
                var data = wrapAnnData(annotationNode.values);
                AnnotationValidator.validateClassAnnotation(simpleName, data);
                processClassAnnotation(simpleName, data);
            }
        }
    }

    private void processClassAnnotation(String simpleName, Map<String, Object> data) {
        switch (simpleName) {
            case "BytecodeProcessor" -> {
                classBytecodeProcessor = true;
                System.err.println("DEBUG set classBytecodeProcessor=true for class=" + this.name);
            }
            case "Extends" -> processExtends(data);
            case "TRename" -> processTRename(data);
            case "DescMap" -> processDescMap(data);
            case "Annotations" -> processClassAnnotationsAdd(data);
            case "Modifiers" -> this.access = (int) data.get("value");
        }
    }

    @SuppressWarnings("unchecked")
    private void processExtends(Map<String, Object> data) {
        if (data.containsKey("extend"))
            this.superName = (String) data.get("extend");
        if (data.containsKey("deleteImpls") && (boolean) data.get("deleteImpls"))
            this.interfaces = new ArrayList<>();
        if (data.containsKey("impl"))
            this.interfaces.addAll((List<String>) data.get("impl"));
    }

    @SuppressWarnings("unchecked")
    private void processTRename(Map<String, Object> data) {
        classOldName = this.name;
        this.name = (String) data.get("value");
    }

    @SuppressWarnings("unchecked")
    private void processDescMap(Map<String, Object> data) {
        var odesc = (List<String>) data.get("odesc");
        var ndesc = (List<String>) data.get("ndesc");
        AnnotationValidator.validateListsSameSize(odesc, ndesc, "@DescMap");
        for (int j = 0; j < odesc.size(); j++)
            descriptorMap.put(odesc.get(j), ndesc.get(j));
    }

    @SuppressWarnings("unchecked")
    private void processClassAnnotationsAdd(Map<String, Object> data) {
        if (this.visibleAnnotations == null)
            this.visibleAnnotations = new ArrayList<>();
        ((List<String>) data.get("value")).forEach(d -> this.visibleAnnotations.add(new AnnotationNode(d)));
    }

    // ---------------------------------------------------------------------
    // Поле-уровневые аннотации
    // ---------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private void processFieldAnnotations() {
        var ffr = new ArrayList<FieldNode>();
        fields:
        for (var field : this.fields) {
            for (var annotation : CollectionsHelper.combine(field.visibleAnnotations, field.invisibleAnnotations)) {
                var desc = processDescriptor(annotation.desc);
                if (desc.startsWith("ru/DmN/bpl/annotations/")) {
                    var simpleName = desc.substring(desc.lastIndexOf('/') + 1);
                    var data = wrapAnnData(annotation.values);
                    AnnotationValidator.validateFieldAnnotation(simpleName, data);
                    switch (simpleName) {
                        case "Delete" -> {
                            ffr.add(field);
                            continue fields;
                        }
                        case "Annotations" -> {
                            if (field.visibleAnnotations == null)
                                field.visibleAnnotations = new ArrayList<>();
                            ((List<String>) data.get("value")).forEach(d -> field.visibleAnnotations.add(new AnnotationNode(d)));
                        }
                        case "FMRename" -> {
                            if (data.containsKey("name"))
                                field.name = (String) data.get("name");
                            if (data.containsKey("desc"))
                                field.desc = (String) data.get("desc");
                            if (data.containsKey("sign"))
                                field.signature = (String) data.get("sign");
                        }
                        case "Modifiers" -> field.access = (int) data.get("value");
                    }
                }
            }
        }
        ffr.forEach(this.fields::remove);
    }

    // ---------------------------------------------------------------------
    // Метод-уровневые аннотации
    // ---------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private void processMethodAnnotations() {
        methods:
        for (int i = 0; i < this.methods.size(); i++) {
            var method = this.methods.get(i);
            var methodBytecodeProcessor = classBytecodeProcessor;
            var deletes = new ArrayList<DeleteAnnotation>();

            for (var annotation : CollectionsHelper.combine(method.visibleAnnotations, method.invisibleAnnotations)) {
                var desc = processDescriptor(annotation.desc);
                if (desc.startsWith("ru/DmN/bpl/annotations/")) {
                    var data = wrapAnnData(annotation.values);
                    var simpleName = desc.substring(desc.lastIndexOf('/') + 1);
                    AnnotationValidator.validateMethodAnnotation(simpleName, data, method.name);
                    int adjust = processMethodAnnotation(simpleName, method, i, data, deletes);
                    i += adjust;
                    if (method.name.equals("<deleted>")) // маркер @Delete
                        continue methods;
                }
            }

            if (methodBytecodeProcessor)
                this.processBytecode(method, deletes);

            if (classOldName != null)
                remap(method, classOldName, this.name);
            for (var entry : descriptorMap.entrySet())
                remap(method, entry.getKey(), entry.getValue());
        }
    }

    /**
     * Обрабатывает аннотацию на методе и возвращает корректировку для внешнего счётчика i
     * (например, -1 если метод перед текущим был удалён).
     */
    private int processMethodAnnotation(String simpleName, MethodNode method, int index, Map<String, Object> data, List<DeleteAnnotation> deletes) {
        switch (simpleName) {
            case "ExtendSL" -> {
                if (data.containsKey("stack"))
                    method.maxStack += (int) data.get("stack");
                if (data.containsKey("local"))
                    method.maxLocals += (int) data.get("local");
                return 0;
            }
            case "BytecodeProcessor" -> {
                // уже учтено через methodBytecodeProcessor = classBytecodeProcessor
                return 0;
            }
            case "MakeConstructor" -> {
                return processMakeConstructor(method, index) ? -1 : 0;
            }
            case "MakeClassInit" -> {
                processMakeClassInit(method);
                return 0;
            }
            case "Delete" -> {
                methodsToRemove.add(method);
                method.name = "<deleted>"; // маркер для прерывания внешнего цикла
                return 0;
            }
            case "DeleteLines" -> {
                processDeleteLines(data, deletes);
                return 0;
            }
            case "Annotations" -> {
                processMethodAnnotationsAdd(method, data);
                return 0;
            }
            case "FMRename" -> {
                processMethodFMRename(method, data);
                return 0;
            }
            case "Modifiers" -> {
                method.access = (int) data.get("value");
                return 0;
            }
            default -> {
                return 0;
            }
        }
    }

    /**
     * Обрабатывает {@code @MakeConstructor}: удаляет существующий {@code <init>} с таким же дескриптором
     * и переименовывает текущий метод в {@code <init>}.
     *
     * @return {@code true}, если удалённый метод имел индекс <= текущего (требуется скорректировать i)
     */
    private boolean processMakeConstructor(MethodNode method, int index) {
        for (int j = 0; j < this.methods.size(); j++) {
            var it = this.methods.get(j);
            if (it.name.equals("<init>") && it.desc.equals(method.desc)) {
                this.methods.remove(j);
                method.name = "<init>";
                return j <= index;
            }
        }
        method.name = "<init>";
        return false;
    }

    private void processMakeClassInit(MethodNode method) {
        for (var m : this.methods) {
            if (m.name.equals("<clinit>")) {
                methodsToRemove.add(m);
                break;
            }
        }
        method.name = "<clinit>";
    }

    @SuppressWarnings("unchecked")
    private void processDeleteLines(Map<String, Object> data, List<DeleteAnnotation> deletes) {
        var starts = (List<Integer>) data.get("start");
        var ends = (List<Integer>) data.get("end");
        int count = Math.min(starts != null ? starts.size() : 0, ends != null ? ends.size() : 0);
        for (int j = 0; j < count; j++) {
            AnnotationValidator.validateDeleteRange(starts.get(j), ends.get(j));
            deletes.add(new DeleteAnnotation(starts.get(j), ends.get(j)));
        }
    }

    @SuppressWarnings("unchecked")
    private void processMethodAnnotationsAdd(MethodNode method, Map<String, Object> data) {
        if (method.visibleAnnotations == null)
            method.visibleAnnotations = new ArrayList<>();
        ((List<String>) data.get("value")).forEach(d -> method.visibleAnnotations.add(new AnnotationNode(d)));
    }

    @SuppressWarnings("unchecked")
    private void processMethodFMRename(MethodNode method, Map<String, Object> data) {
        if (data.containsKey("name"))
            method.name = (String) data.get("name");
        if (data.containsKey("desc")) {
            method.desc = (String) data.get("desc");
            if (data.containsKey("sign")) {
                method.signature = (String) data.get("sign");
            } else {
                method.signature = method.desc;
            }
        } else if (data.containsKey("sign")) {
            method.signature = (String) data.get("sign");
        }
    }

    /**
     * Заменяет все вхождения владельца {@code o} на {@code n} в инструкциях метода.
     * Делегируется {@link Remapper}.
     *
     * @param method Метод для замены
     * @param o      Старое имя владельца (внутреннее имя класса)
     * @param n      Новое имя владельца
     */
    public static void remap(MethodNode method, String o, String n) {
        Remapper.remap(method, o, n);
    }

    /**
     * Обрабатывает байткод метода: заменяет маркеры из {@link BytecodeUtils} и {@link CallBuilder} /
     * {@link FieldBuilder} на реальные инструкции ASM.
     *
     * @param method  Метод для обработки
     * @param deletes Диапазоны удаления из {@link DeleteLines}
     */
    public void processBytecode(MethodNode method, List<DeleteAnnotation> deletes) {
        var labels = new LabelMap();
        var instructions = method.instructions;

        for (int i = 0; i < instructions.size(); i++) {
            var instr0 = instructions.get(i);
            if (instr0 instanceof LineNumberNode instr) {
                for (var delete : deletes) {
                    if (delete.start >= instr.line) {
                        AbstractInsnNode instr1 = instr;
                        while (i + 2 < instructions.size()) {
                            instructions.remove(instr1);
                            instr1 = instructions.get(i);
                            if (instr1 instanceof LineNumberNode instr2 && instr2.line >= delete.end) {
                                break;
                            }
                        }
                        instructions.remove(instr1);
                    }
                }
            } else if (instr0 instanceof MethodInsnNode instr) {
                if (instr.owner.equals(BytecodeUtils.CLASS_NAME)) {
                    switch (instr.name) {
                        case "spec$startDelete" -> i = handleSpecStartDelete(instr, i, instructions);
                        case "spec$fakeUsage" -> i = handleSpecFakeUsage(i, instructions);
                        case "spec$label" -> i = handleSpecLabel(method, instr, i, instructions, labels);
                        case "spec$opcode" -> i = handleSpecOpcode(method, instr, i, instructions);
                        case "ldc$mh" -> i = handleLdcMh(method, instr, i, instructions);
                        case "ldc$mt" -> i = handleLdcMt(method, instr, i, instructions);
                        case "ldc$class" -> i = handleLdcClass(method, instr, i, instructions);
                        case "load" -> instructions.remove(instr);
                        case "jmp" -> i = handleJmp(method, instr, i, instructions, labels);
                        case "alloc" -> i = handleAlloc(method, instr, i, instructions);
                        case "athrow" -> replaceOpcode(method, instr, Opcodes.ATHROW);
                        case "checkcast" -> i = handleCheckcast(method, instr, i, instructions);
                        case "instanceOf" -> i = handleInstanceOf(method, instr, i, instructions);
                        case "monitorenter" -> replaceOpcode(method, instr, Opcodes.MONITORENTER);
                        case "monitorexit" -> replaceOpcode(method, instr, Opcodes.MONITOREXIT);
                        // Arrays
                        case "arraylength" -> replaceOpcode(method, instr, Opcodes.ARRAYLENGTH);
                        case "baload" -> replaceOpcode(method, instr, Opcodes.BALOAD);
                        case "caload" -> replaceOpcode(method, instr, Opcodes.CALOAD);
                        case "daload" -> replaceOpcode(method, instr, Opcodes.DALOAD);
                        case "faload" -> replaceOpcode(method, instr, Opcodes.FALOAD);
                        case "iaload" -> replaceOpcode(method, instr, Opcodes.IALOAD);
                        case "laload" -> replaceOpcode(method, instr, Opcodes.LALOAD);
                        case "saload" -> replaceOpcode(method, instr, Opcodes.SALOAD);
                        case "aaload" -> replaceOpcode(method, instr, Opcodes.AALOAD);
                        case "bastore" -> replaceOpcode(method, instr, Opcodes.BASTORE);
                        case "castore" -> replaceOpcode(method, instr, Opcodes.CASTORE);
                        case "dastore" -> replaceOpcode(method, instr, Opcodes.DASTORE);
                        case "fastore" -> replaceOpcode(method, instr, Opcodes.FASTORE);
                        case "iastore" -> replaceOpcode(method, instr, Opcodes.IASTORE);
                        case "lastore" -> replaceOpcode(method, instr, Opcodes.LASTORE);
                        case "sastore" -> replaceOpcode(method, instr, Opcodes.SASTORE);
                        case "aastore" -> replaceOpcode(method, instr, Opcodes.AASTORE);
                        // Returns
                        case "ret" -> replaceOpcode(method, instr, Opcodes.RETURN);
                        case "areturn" -> replaceOpcode(method, instr, Opcodes.ARETURN);
                        case "ireturn" -> replaceOpcode(method, instr, Opcodes.IRETURN);
                        case "lreturn" -> replaceOpcode(method, instr, Opcodes.LRETURN);
                        case "freturn" -> replaceOpcode(method, instr, Opcodes.FRETURN);
                        case "dreturn" -> replaceOpcode(method, instr, Opcodes.DRETURN);
                        case "breturn" -> replaceOpcode(method, instr, 174); // Opcodes.BRETURN
                        case "sreturn" -> replaceOpcode(method, instr, 175); // Opcodes.SRETURN
                        case "creturn" -> replaceOpcode(method, instr, 176); // Opcodes.CRETURN
                        // Stack
                        case "nop" -> replaceOpcode(method, instr, Opcodes.NOP);
                        case "pop" -> replaceOpcode(method, instr, Opcodes.POP);
                        case "pop2" -> replaceOpcode(method, instr, Opcodes.POP2);
                        case "dup" -> replaceOpcode(method, instr, Opcodes.DUP);
                        case "dup2" -> replaceOpcode(method, instr, Opcodes.DUP2);
                        case "dupX1" -> replaceOpcode(method, instr, Opcodes.DUP_X1);
                        case "dupX2" -> replaceOpcode(method, instr, Opcodes.DUP_X2);
                        case "dup2X1" -> replaceOpcode(method, instr, Opcodes.DUP2_X1);
                        case "dup2X2" -> replaceOpcode(method, instr, Opcodes.DUP2_X2);
                        case "swap" -> replaceOpcode(method, instr, Opcodes.SWAP);
                        // Null comparisons
                        case "ifnull" -> i = handleNullJump(method, instr, i, instructions, labels, Opcodes.IFNULL);
                        case "ifnonnull" -> i = handleNullJump(method, instr, i, instructions, labels, Opcodes.IFNONNULL);
                        case "if_acmpnull" -> i = handleNullJump(method, instr, i, instructions, labels, 198); // Opcodes.IF_ACMPNULL
                        case "if_acmpnonnull" -> i = handleNullJump(method, instr, i, instructions, labels, 199); // Opcodes.IF_ACMPNONNULL
                        // Conversions
                        case "i2b" -> replaceOpcode(method, instr, Opcodes.I2B);
                        case "i2c" -> replaceOpcode(method, instr, Opcodes.I2C);
                        case "i2d" -> replaceOpcode(method, instr, Opcodes.I2D);
                        case "i2f" -> replaceOpcode(method, instr, Opcodes.I2F);
                        case "i2l" -> replaceOpcode(method, instr, Opcodes.I2L);
                        case "i2s" -> replaceOpcode(method, instr, Opcodes.I2S);
                        case "l2d" -> replaceOpcode(method, instr, Opcodes.L2D);
                        case "l2f" -> replaceOpcode(method, instr, Opcodes.L2F);
                        case "l2i" -> replaceOpcode(method, instr, Opcodes.L2I);
                        case "f2d" -> replaceOpcode(method, instr, Opcodes.F2D);
                        case "f2i" -> replaceOpcode(method, instr, Opcodes.F2I);
                        case "f2l" -> replaceOpcode(method, instr, Opcodes.F2L);
                        case "d2f" -> replaceOpcode(method, instr, Opcodes.D2F);
                        case "d2i" -> replaceOpcode(method, instr, Opcodes.D2I);
                        case "d2l" -> replaceOpcode(method, instr, Opcodes.D2L);
                        default -> throw new ProcessException(
                                "Неизвестная вставка BytecodeUtils: " + instr.name,
                                method.name,
                                instr
                        );
                    }
                }
            } else if (instr0 instanceof TypeInsnNode instr) {
                if (instr.desc.equals(CallBuilder.CLASS_NAME)) {
                    i = handleCallBuilder(method, i, instructions);
                } else if (instr.desc.equals(FieldBuilder.CLASS_NAME)) {
                    i = handleFieldBuilder(method, i, instructions);
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Обработчики вызовов BytecodeUtils
    // ---------------------------------------------------------------------

    private int handleSpecStartDelete(MethodInsnNode start, int index, InsnList instructions) {
        AbstractInsnNode current = start;
        while (index + 2 < instructions.size()) {
            instructions.remove(current);
            current = instructions.get(index);
            if (current instanceof MethodInsnNode end
                    && end.owner.equals(BytecodeUtils.CLASS_NAME)
                    && end.name.equals("spec$endDelete")) {
                break;
            }
        }
        instructions.remove(current);
        return index;
    }

    private int handleSpecFakeUsage(int index, InsnList instructions) {
        instructions.remove(instructions.get(index));
        instructions.remove(instructions.get(--index));
        return index;
    }

    private int handleSpecLabel(MethodNode method, MethodInsnNode call, int index,
                                InsnList instructions, LabelMap labels) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, labels.get(((LdcInsnNode) inst).cst));
        return index;
    }

    private int handleSpecOpcode(MethodNode method, MethodInsnNode call, int index,
                                 InsnList instructions) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, new InsnNode((Integer) parseObject(inst)));
        return index;
    }

    private int handleLdcMh(MethodNode method, MethodInsnNode call, int index,
                            InsnList instructions) {
        var inst0 = popPreceding(instructions, index); // IsInterface
        index = inst0.nextIndex;
        var inst1 = popPreceding(instructions, index); // Desc
        index = inst1.nextIndex;
        var inst2 = popPreceding(instructions, index); // Name
        index = inst2.nextIndex;
        var inst3 = popPreceding(instructions, index); // Owner
        index = inst3.nextIndex;
        var inst4 = popPreceding(instructions, index); // Tag
        index = inst4.nextIndex;

        replaceOpcode(
                method,
                call,
                new LdcInsnNode(
                        new Handle(
                                (int) parseObject(inst4.node),
                                (String) parseObject(inst3.node),
                                (String) parseObject(inst2.node),
                                (String) parseObject(inst1.node),
                                (int) parseObject(inst0.node) == 1
                        )
                )
        );
        return index;
    }

    private int handleLdcMt(MethodNode method, MethodInsnNode call, int index,
                            InsnList instructions) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, new LdcInsnNode(Type.getType((String) ((LdcInsnNode) inst).cst)));
        return index;
    }

    private int handleLdcClass(MethodNode method, MethodInsnNode call, int index,
                               InsnList instructions) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, new LdcInsnNode(Type.getType("L" + ((LdcInsnNode) inst).cst + ";")));
        return index;
    }

    private int handleJmp(MethodNode method, MethodInsnNode call, int index,
                          InsnList instructions, LabelMap labels) {
        int opcode = Opcodes.GOTO;
        // Если вызов был jmp(String, int), ближе к вызову находится opcode
        if ("(Ljava/lang/String;I)V".equals(call.desc)) {
            var opcodeInst = instructions.get(--index);
            instructions.remove(opcodeInst);
            opcode = parseInt(opcodeInst);
        }

        var nameInst = instructions.get(--index);
        var name = (String) ((LdcInsnNode) nameInst).cst;
        instructions.remove(nameInst);

        replaceOpcode(method, call, new JumpInsnNode(opcode, labels.get(name)));
        return index;
    }

    private static int parseInt(AbstractInsnNode node) {
        if (node.getOpcode() >= Opcodes.ICONST_0 && Opcodes.ICONST_5 >= node.getOpcode())
            return node.getOpcode() - Opcodes.ICONST_0;
        if (node instanceof IntInsnNode i)
            return i.operand;
        if (node instanceof LdcInsnNode ldc && ldc.cst instanceof Integer)
            return (Integer) ldc.cst;
        throw new ProcessException("Не удалось распознать целое число инструкции: " + node, null, node);
    }

    /**
     * Обрабатывает условные переходы с проверкой на null (ifnull, ifnonnull, if_acmpnull, if_acmpnonnull).
     * Ожидает, что перед вызовом находится LdcInsnNode с именем метки.
     */
    private int handleNullJump(MethodNode method, MethodInsnNode call, int index,
                               InsnList instructions, LabelMap labels, int opcode) {
        var nameInst = instructions.get(--index);
        var name = (String) ((LdcInsnNode) nameInst).cst;
        instructions.remove(nameInst);
        replaceOpcode(method, call, new JumpInsnNode(opcode, labels.get(name)));
        return index;
    }

    private int handleAlloc(MethodNode method, MethodInsnNode call, int index,
                            InsnList instructions) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, new TypeInsnNode(Opcodes.NEW, (String) ((LdcInsnNode) inst).cst));
        return index;
    }

    private int handleCheckcast(MethodNode method, MethodInsnNode call, int index,
                                InsnList instructions) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, new TypeInsnNode(Opcodes.CHECKCAST, (String) ((LdcInsnNode) inst).cst));
        return index;
    }

    private int handleInstanceOf(MethodNode method, MethodInsnNode call, int index,
                                 InsnList instructions) {
        var inst = instructions.get(--index);
        instructions.remove(inst);
        replaceOpcode(method, call, new TypeInsnNode(Opcodes.INSTANCEOF, (String) ((LdcInsnNode) inst).cst));
        return index;
    }

    // ---------------------------------------------------------------------
    // Обработчики CallBuilder / FieldBuilder
    // ---------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private int handleCallBuilder(MethodNode method, int index, InsnList instructions) {
        instructions.remove(instructions.get(index)); // TypeInsnNode NEW CallBuilder
        instructions.remove(instructions.get(index)); // MethodInsnNode вызова конструктора

        var nameInstr = instructions.get(index);
        var name = (String) ((LdcInsnNode) nameInstr).cst;
        instructions.remove(nameInstr);

        var descInstr = instructions.get(index);
        var desc = (String) ((LdcInsnNode) descInstr).cst;
        instructions.remove(descInstr);

        var clazzInstr = instructions.get(index);
        var clazz = (String) ((LdcInsnNode) clazzInstr).cst;
        instructions.remove(clazzInstr);

        instructions.remove(instructions.get(index));
        var actions = Action$parse(method, index, CallBuilderAction::new);
        for (int j = 0; j < actions.size(); j++) {
            var action = actions.get(j);
            var aname = action.method.name;
            switch (aname) {
                case "alloc" -> {
                    var node = new TypeInsnNode(Opcodes.NEW, clazz);
                    method.instructions.set(action.method, node);
                    method.instructions.insert(node, new InsnNode(Opcodes.DUP));
                }
                case "arg" -> instructions.remove(action.method);
                case "invokeDynamic" -> {
                    var atomicJ = new AtomicInteger(j);
                    buildIndyLdc(method, actions, action, atomicJ, InvokeDynamicInsnNode::new, name, desc, clazz);
                    j = atomicJ.get();
                }
                case "ldc" -> {
                    var atomicJ = new AtomicInteger(j);
                    buildIndyLdc(method, actions, action, atomicJ,
                            (n, d, b, a) -> new LdcInsnNode(new ConstantDynamic(n, d, b, a)),
                            name, desc, clazz);
                    j = atomicJ.get();
                }
                default -> {
                    if (aname.startsWith("end"))
                        instructions.remove(action.method);
                    else if (aname.startsWith("invoke")) {
                        handleCallBuilderInvoke(method, j, action, clazz, name, desc, instructions);
                    }
                }
            }
        }
        return index;
    }

    private void handleCallBuilderInvoke(MethodNode method, int j, CallBuilderAction action,
                                         String clazz, String name, String desc, InsnList instructions) {
        boolean isInterface;
        int opcode;
        if (action.method.name.equals("invokeInterface")) {
            isInterface = true;
            opcode = Opcodes.INVOKEINTERFACE;
        } else {
            isInterface = action.parameters.size() == 1
                    && action.parameters.get(0).getOpcode() != Opcodes.ICONST_0;
            opcode = switch (action.method.name) {
                case "invokeVirtual" -> Opcodes.INVOKEVIRTUAL;
                case "invokeStatic" -> Opcodes.INVOKESTATIC;
                case "invokeSpecial" -> Opcodes.INVOKESPECIAL;
                default -> throw new ProcessException(
                        "Не удалось распознать тип вызова: " + action.method.name,
                        method.name,
                        action.method
                );
            };
        }
        instructions.set(action.method, new MethodInsnNode(opcode, clazz, name, desc, isInterface));
        action.parameters.forEach(instructions::remove);
    }

    @SuppressWarnings("unchecked")
    private int handleFieldBuilder(MethodNode method, int index, InsnList instructions) {
        instructions.remove(instructions.get(index)); // TypeInsnNode NEW FieldBuilder
        instructions.remove(instructions.get(index)); // MethodInsnNode вызова конструктора

        var ownerInstr = instructions.get(index);
        var owner = (String) ((LdcInsnNode) ownerInstr).cst;
        instructions.remove(ownerInstr);

        var nameInstr = instructions.get(index);
        var name = (String) ((LdcInsnNode) nameInstr).cst;
        instructions.remove(nameInstr);

        var descInstr = instructions.get(index);
        var desc = (String) ((LdcInsnNode) descInstr).cst;
        instructions.remove(descInstr);

        var isStaticInstr = instructions.get(index);
        boolean isStatic;
        if (isStaticInstr instanceof MethodInsnNode) {
            isStatic = true;
            instructions.remove(isStaticInstr);
        } else {
            isStatic = false;
            instructions.remove(instructions.get(++index));
        }

        var actions = Action$parse(method, index, FieldBuilderAction::new);
        for (FieldBuilderAction action : actions) {
            if (action.method.name.startsWith("get"))
                replaceOpcode(method, action.method,
                        new FieldInsnNode(isStatic ? Opcodes.GETSTATIC : Opcodes.GETFIELD, owner, name, desc));
            else
                replaceOpcode(method, action.method,
                        new FieldInsnNode(isStatic ? Opcodes.PUTSTATIC : Opcodes.PUTFIELD, owner, name, desc));
        }
        return index;
    }

    /**
     * Построить invokedynamic или ldc ConstantDynamic из действий CallBuilder.
     */
    protected static void buildIndyLdc(MethodNode method, List<CallBuilderAction> actions, CallBuilderAction action, AtomicInteger j, BuildIndyLdcNode builder, String name_, String desc_, String clazz_) {
        var args = new Object[action.parameters.size() < 3 ? 0 : (int) parseObject(action.parameters.get(2))];
        for (int k = 0; k < args.length; k++) {
            var act = actions.get(j.incrementAndGet());
            act.parameters.forEach(method.instructions::remove);
            args[k] = parseObject(act.parameters.get(0));
        }
        j.set(j.get() - args.length);
        var inst = builder.build(
                name_,
                desc_,
                new Handle(
                        Opcodes.H_INVOKESTATIC,
                        clazz_,
                        (String) ((LdcInsnNode) action.parameters.get(0)).cst, // bootstrap name
                        (String) ((LdcInsnNode) action.parameters.get(1)).cst, // bootstrap desc
                        false
                ),
                args
        );
        action.parameters.forEach(method.instructions::remove);
        replaceOpcode(method, actions.get(j.getAndIncrement()).method, inst);
        method.instructions.remove(actions.get(j.get()).method);
    }

    /**
     * Извлекает значение константы из инструкции.
     *
     * @param node Инструкция (ICONST_*, IntInsnNode или LdcInsnNode)
     * @return Значение константы
     * @throws ProcessException если тип инструкции не поддерживается
     */
    public static Object parseObject(AbstractInsnNode node) {
        if (node.getOpcode() >= Opcodes.ICONST_0 && Opcodes.ICONST_5 >= node.getOpcode())
            return node.getOpcode() - Opcodes.ICONST_0;
        if (node instanceof IntInsnNode i)
            return i.operand;
        if (node instanceof LdcInsnNode ldc)
            return ldc.cst;
        throw new ProcessException("Не удалось распознать константу инструкции: " + node, null, node);
    }

    /**
     * Парсит последовательность действий CallBuilder/FieldBuilder до маркера завершения (end*).
     */
    public static <T extends AbstractAction> List<T> Action$parse(MethodNode method, int i, AbstractAction.Factory<T> factory) {
        var actions = new ArrayList<T>();
        var k = new AtomicInteger(i);
        do {
            actions.add(Action$parse(method, k, factory));
        } while (!actions.get(actions.size() - 1).isEnd());
        return actions;
    }

    /**
     * Парсит одно действие CallBuilder/FieldBuilder, собирая параметры до MethodInsnNode.
     */
    public static <T extends AbstractAction> T Action$parse(MethodNode method, AtomicInteger i, AbstractAction.Factory<T> factory) {
        var list = new ArrayList<AbstractInsnNode>();
        while (true) {
            var instr = method.instructions.get(i.getAndIncrement());
            if (instr instanceof MethodInsnNode node)
                return factory.construct(list, node);
            if (instr.getOpcode() == -1)
                continue;
            list.add(instr);
        }
    }

    /**
     * Заменяет инструкцию на {@link InsnNode} с заданным опкодом.
     */
    public static void replaceOpcode(MethodNode node, AbstractInsnNode old, int opcode) {
        node.instructions.set(old, new InsnNode(opcode));
    }

    /**
     * Заменяет инструкцию на другую инструкцию.
     */
    public static void replaceOpcode(MethodNode node, AbstractInsnNode old, AbstractInsnNode n) {
        node.instructions.set(old, n);
    }

    /**
     * Преобразует список элементов аннотации (переменное количество пар ключ-значение) в {@link Map}.
     *
     * @param data Список элементов аннотации
     * @return Карта ключ-значение
     * @throws ProcessException если количество элементов нечётное
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> wrapAnnData(List<Object> data) {
        Map<String, Object> map = new HashMap<>();
        if (data != null) {
            if (data.size() % 2 != 0)
                throw new ProcessException("Аннотация содержит нечётное количество элементов: " + data);
            for (int i = 0; i < data.size(); i += 2)
                map.put((String) data.get(i), data.get(i + 1));
        }
        return map;
    }

    /**
     * Убирает окружающие {@code L} и {@code ;} из дескриптора аннотации.
     *
     * @param descriptor Дескриптор аннотации, например {@code Lru/DmN/Foo;}
     * @return Внутреннее имя класса, например {@code ru/DmN/Foo}
     */
    public static String processDescriptor(String descriptor) {
        return descriptor.substring(1, descriptor.length() - 1);
    }

    /**
     * Результат извлечения предшествующей инструкции (пропуская метки/LineNumber с opcode == -1).
     */
    private static final class PopResult {
        final AbstractInsnNode node;
        final int nextIndex;

        PopResult(AbstractInsnNode node, int nextIndex) {
            this.node = node;
            this.nextIndex = nextIndex;
        }
    }

    /**
     * Извлекает предшествующую инструкцию с индекса {@code i}, пропуская узлы с opcode == -1.
     * После вызова {@code i} должен быть установлен в {@link PopResult#nextIndex}.
     */
    private static PopResult popPreceding(InsnList instructions, int i) {
        while (i > 0 && instructions.get(i - 1).getOpcode() == -1)
            i--;
        if (i <= 0)
            throw new ProcessException("Неожиданный конец инструкций при извлечении операнда", null, instructions.get(Math.max(0, i - 1)));
        var removed = instructions.get(--i);
        instructions.remove(removed);
        return new PopResult(removed, i);
    }

    /**
     * Функциональный интерфейс для построения invokedynamic или ConstantDynamic узла.
     */
    @FunctionalInterface
    public interface BuildIndyLdcNode {
        /**
         * Построить инструкцию.
         *
         * @param name               Имя метода/константы
         * @param descriptor         Дескриптор
         * @param bootstrapMethodHandle Дескриптор бутстрап-метода
         * @param bootstrapMethodArguments Аргументы бутстрап-метода
         * @return Построенная инструкция
         */
        AbstractInsnNode build(String name, String descriptor, Handle bootstrapMethodHandle,
                               Object... bootstrapMethodArguments);
    }
}
