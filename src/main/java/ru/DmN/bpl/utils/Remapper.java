package ru.DmN.bpl.utils;

import org.objectweb.asm.Handle;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Утилита для замены имени владельца (класса) в инструкциях метода.
 * <p>
 * Заменяет строго по точному совпадению имени владельца, без подстроковой замены,
 * чтобы не испортить смежные имена (например, {@code Foo} не заменит {@code FooBar}).
 * </p>
 */
public final class Remapper {

    private Remapper() {
    }

    /**
     * Заменяет все вхождения владельца {@code o} на {@code n} в инструкциях метода.
     *
     * @param method Метод, в котором производится замена
     * @param o      Имя владельца для замены (внутреннее имя класса, например {@code ru/DmN/Old})
     * @param n      Новое имя владельца (например {@code ru/DmN/New})
     */
    public static void remap(org.objectweb.asm.tree.MethodNode method, String o, String n) {
        for (var instance : method.instructions) {
            if (instance instanceof FieldInsnNode node) {
                if (node.owner.equals(o))
                    node.owner = n;
            } else if (instance instanceof MethodInsnNode node) {
                if (node.owner.equals(o))
                    node.owner = n;
            } else if (instance instanceof LdcInsnNode node) {
                if (node.cst instanceof String str && str.equals(o)) {
                    node.cst = n;
                } else if (node.cst instanceof org.objectweb.asm.ConstantDynamic cd) {
                    var bsm = cd.getBootstrapMethod();
                    String newDesc = cd.getDescriptor();
                    boolean changed = false;

                    // Бутстрап-метод
                    if (bsm != null && bsm.getOwner().equals(o)) {
                        bsm = new Handle(bsm.getTag(), n, bsm.getName(), bsm.getDesc(), bsm.isInterface());
                        changed = true;
                    }

                    // Дескриптор
                    if (newDesc != null && newDesc.contains(o)) {
                        newDesc = newDesc.replace(o, n);
                        changed = true;
                    }

                    if (changed) {
                        node.cst = new org.objectweb.asm.ConstantDynamic(cd.getName(), newDesc, bsm);
                    }
                }
            } else if (instance instanceof InvokeDynamicInsnNode node) {
                if (node.bsm.getOwner().equals(o)) {
                    node.bsm = new Handle(node.bsm.getTag(), n, node.bsm.getName(), node.bsm.getDesc(), node.bsm.isInterface());
                }
                for (int i = 0; i < node.bsmArgs.length; i++) {
                    var arg = node.bsmArgs[i];
                    if (arg instanceof String str && str.equals(o)) {
                        node.bsmArgs[i] = n;
                    } else if (arg instanceof Handle handle && handle.getOwner().equals(o)) {
                        node.bsmArgs[i] = new Handle(handle.getTag(), n, handle.getName(), handle.getDesc(), handle.isInterface());
                    }
                }
            } else if (instance instanceof TypeInsnNode node) {
                if (node.desc.equals(o))
                    node.desc = n;
            }
        }
    }
}
