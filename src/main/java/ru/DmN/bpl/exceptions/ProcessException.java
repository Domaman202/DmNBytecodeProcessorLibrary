package ru.DmN.bpl.exceptions;

import org.objectweb.asm.tree.AbstractInsnNode;

/**
 * Исключение, выбрасываемое при ошибке обработки байткода.
 * Содержит контекст: имя метода и инструкцию, на которой произошла ошибка.
 */
public class ProcessException extends RuntimeException {

    public ProcessException(String text) {
        super(text);
    }

    public ProcessException(String text, String methodName) {
        super(buildMessage(text, methodName, null));
    }

    public ProcessException(String text, String methodName, AbstractInsnNode instruction) {
        super(buildMessage(text, methodName, instruction));
    }

    private static String buildMessage(String text, String methodName, AbstractInsnNode instruction) {
        StringBuilder sb = new StringBuilder();
        if (methodName != null && !methodName.isEmpty()) {
            sb.append("в методе '").append(methodName).append("': ");
        }
        sb.append(text);
        if (instruction != null) {
            sb.append(" [инструкция: ").append(instruction);
            if (instruction.getOpcode() >= 0) {
                sb.append(" (opcode=").append(instruction.getOpcode()).append(")");
            }
            sb.append("]");
        }
        return sb.toString();
    }
}
