package ru.DmN.bpl;

import org.jetbrains.annotations.ApiStatus;
import ru.DmN.bpl.annotations.Const;
import ru.DmN.bpl.annotations.NoExpression;
import ru.DmN.bpl.annotations.SingleLine;

/**
 * Флуэнт-построитель доступа к полям для байткод-процессора.
 * <p>
 * Методы {@code get*}, {@code set*} в исходном коде выбрасывают
 * {@link NotProcessedInsertionException} — они являются маркерами, которые
 * {@link ClassProcessor} заменяет на реальные инструкции ASM ({@code GETFIELD},
 * {@code PUTFIELD}, {@code GETSTATIC}, {@code PUTSTATIC}) при обработке класса.
 * </p>
 * <p>
 * Пример:
 * <pre>
 * {@code
 * Object value = new FieldBuilder("java/lang/System", "out", "Ljava/io/PrintStream;").getA();
 * new FieldBuilder("ru/dmn/MyClass", "counter", "I").set(42);
 * }
 * </pre>
 * </p>
 */
@SuppressWarnings("unused")
@SingleLine
public final class FieldBuilder {
    @ApiStatus.Internal
    public static final String CLASS_NAME = FieldBuilder.class.getName().replace('.', '/');

    /**
     * @param owner "Класс-Владелец" поля
     * @param name Имя поля
     * @param desc Дескриптор поля
     */
    public FieldBuilder(@Const String owner, @Const String name, @Const String desc) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    /**
     * @param owner "Класс-Владелец" поля
     * @param name Имя поля
     * @param desc Дескриптор поля
     * @param instance Объект
     */
    public FieldBuilder(@Const String owner, @Const String name, @Const String desc, @NoExpression Object instance) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression Object value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression double value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression float value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression long value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression int value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression short value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression byte value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void set(@NoExpression boolean value) {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public Object getA() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public double getD() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public float getF() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public long getL() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public int getI() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public char getC() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public short getS() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public byte getB() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public boolean getZ() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }

    public void get() {
        throw new ru.DmN.bpl.exceptions.NotProcessedInsertionException("Не обработанная вставка!");
    }
}
