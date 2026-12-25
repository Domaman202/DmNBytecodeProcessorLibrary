package ru.DmN.bpl;

import org.jetbrains.annotations.ApiStatus;
import ru.DmN.bpl.annotations.Const;
import ru.DmN.bpl.annotations.NoExpression;
import ru.DmN.bpl.annotations.SingleLine;

/**
 * Флуэнт-построитель вызовов методов для байткод-процессора.
 * <p>
 * Цепочки вызовов вида {@code new CallBuilder(name, desc, clazz).arg(...).invokeStatic(...).endI()}
 * в исходном коде выбрасывают {@link ru.DmN.bpl.exceptions.NotProcessedInsertionException} — они являются маркерами,
 * которые {@link ClassProcessor} заменяет на реальные инструкции ASM при обработке класса.
 * </p>
 * <p>
 * Пример:
 * <pre>
 * {@code
 * int result = new CallBuilder("add", "(II)I", "ru/dmn/MyClass")
 *         .arg(a)
 *         .arg(b)
 *         .invokeStatic(false)
 *         .endI();
 * }
 * </pre>
 * </p>
 */
@SuppressWarnings("unused")
@SingleLine
public final class CallBuilder {
    @ApiStatus.Internal
    public static final String CLASS_NAME = CallBuilder.class.getName().replace('.', '/');

    public CallBuilder(@Const String name, @Const String desc, @Const String clazz) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder alloc() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression Object value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression double value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression float value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression long value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression int value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression short value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression byte value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder arg(@NoExpression boolean value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder invokeVirtual() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder invokeSpecial(@Const boolean isInterface) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder invokeStatic(@Const boolean isInterface) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder invokeInterface() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder invokeDynamic(@Const String bname, @Const String bdesc) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder invokeDynamic(@Const String bname, @Const String bdesc, @Const int argc) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder ldc(@Const String name, @Const String desc, @Const String clazz, @Const String bname, @Const String bdesc) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public CallBuilder ldc(@Const String name, @Const String desc, @Const String clazz, @Const String bname, @Const String bdesc, @Const int argc) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public Object endA() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public double endD() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public float endF() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public long endL() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public int endI() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public char endC() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public short endS() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public byte endB() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public boolean endZ() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void end() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }
}
