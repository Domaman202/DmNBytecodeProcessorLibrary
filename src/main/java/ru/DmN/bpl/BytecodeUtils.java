package ru.DmN.bpl;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import ru.DmN.bpl.annotations.Const;
import ru.DmN.bpl.exceptions.NotProcessedInsertionException;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

@SuppressWarnings("unused")
public final class BytecodeUtils {
    public static final String CLASS_NAME = BytecodeUtils.class.getName().replace('.', '/');

    /**
     * Точка начала удаления кода , удаляет код до {@link BytecodeUtils#spec$endDelete()}
     */
    public static void spec$startDelete() {
        throwUnprocessed();
    }

    /**
     * Точка конца удаления кода
     */
    public static void spec$endDelete() {
        throwUnprocessed();
    }

    /**
     * Метка
     * @param name Имя метки
     */
    public static void spec$label(@NotNull @Const String name) {
        throwUnprocessed();
    }

    /**
     * Вставка опкода
     * @param opcode Код опкода
     */
    public static void spec$opcode(@Const int opcode) {
        throwUnprocessed();
    }

    /**
     * Вставка ldc для {@link MethodHandle}
     * @param tag <a href="https://docs.oracle.com/javase/specs/jvms/se9/html/jvms-4.html#jvms-4.4.8">Java спецификация</a>.
     * @param owner "Класс-Владелец"
     * @param name Имя
     * @param desc Дескриптор
     * @param isInterface Владелец - интерфейс?
     * @return Объект класса {@link MethodHandle}
     */
    public static MethodHandle ldc$mh(@Const int tag, @Const String owner, @Const String name, @Const String desc, @Const boolean isInterface) {
        return throwUnprocessed();
    }

    /**
     * Вставка ldc для {@link MethodType}
     * @param desc Дескриптор
     * @return Объект класса {@link MethodType}
     */
    public static MethodType ldc$mt(@NotNull @Const String desc) {
        return throwUnprocessed();
    }

    /**
     * Вставка ldc для {@link Class}
     * @param name Имя класса
     * @return Класс
     * @param <T> Класс
     */
    public static <T> Class<T> ldc$class(@NotNull @Const String name) {
        return throwUnprocessed();
    }

    /**
     * Загружает в стек объект
     * @param value Объект
     */
    public static void load(@Nullable Object value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(double value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(float value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(long value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(int value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(char value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(short value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(byte value) {
        throwUnprocessed();
    }

    /**
     * Загружает в стек число
     * @param value Число
     */
    public static void load(boolean value) {
        throwUnprocessed();
    }

    /**
     * Вставка безусловного перехода на метку (GOTO)
     * @param name Имя метки
     */
    public static void jmp(@NotNull @Const String name) {
        throwUnprocessed();
    }

    /**
     * Вставка условного перехода на метку
     * @param name Имя метки
     * @param opcode Опкод перехода (например, {@link Opcodes#IFEQ}, {@link Opcodes#IFNE}, {@link Opcodes#GOTO})
     */
    public static void jmp(@NotNull @Const String name, @Const int opcode) {
        throwUnprocessed();
    }

    /**
     * Длина массива (arraylength)
     */
    public static int arraylength(@NotNull Object array) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (baload)
     * @param array Массив
     * @param index Индекс
     */
    public static byte baload(@NotNull byte[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (caload)
     * @param array Массив
     * @param index Индекс
     */
    public static char caload(@NotNull char[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (daload)
     * @param array Массив
     * @param index Индекс
     */
    public static double daload(@NotNull double[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (faload)
     * @param array Массив
     * @param index Индекс
     */
    public static float faload(@NotNull float[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (iaload)
     * @param array Массив
     * @param index Индекс
     */
    public static int iaload(@NotNull int[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (laload)
     * @param array Массив
     * @param index Индекс
     */
    public static long laload(@NotNull long[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (saload)
     * @param array Массив
     * @param index Индекс
     */
    public static short saload(@NotNull short[] array, int index) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Загрузка элемента массива (aaload)
     * @param array Массив
     * @param index Индекс
     */
    @SuppressWarnings("unchecked")
    public static <T> T aaload(@NotNull Object[] array, int index) {
        throwUnprocessed();
        return null;
    }

    /**
     * Сохранение элемента массива (bastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void bastore(@NotNull byte[] array, int index, byte value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (castore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void castore(@NotNull char[] array, int index, char value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (dastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void dastore(@NotNull double[] array, int index, double value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (fastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void fastore(@NotNull float[] array, int index, float value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (iastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void iastore(@NotNull int[] array, int index, int value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (lastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void lastore(@NotNull long[] array, int index, long value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (sastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void sastore(@NotNull short[] array, int index, short value) {
        throwUnprocessed();
    }

    /**
     * Сохранение элемента массива (aastore)
     * @param array Массив
     * @param index Индекс
     * @param value Значение
     */
    public static void aastore(@NotNull Object[] array, int index, @Nullable Object value) {
        throwUnprocessed();
    }

    /// NEW
    public static <T> T alloc(@NotNull @Const String clazz) {
        return throwUnprocessed();
    }

    /**
     * Кидает исключение
     * @param throwable Исключение
     */
    public static void athrow(@NotNull Throwable throwable) {
        throwUnprocessed();
    }

    /**
     * Проводит приведение типов
     * @param obj Объект
     * @param desc Дескриптор (к чему приводить)
     * @return Приведённый к типу объект
     * @param <T> Тип к которому будет приведён объект
     */
    public static <T> T checkcast(@Nullable Object obj, @NotNull @Const String desc) {
        return throwUnprocessed();
    }

    /**
     * Вставка instanceof
     * @param obj Объект
     * @param desc Дескриптор (с чем сравнивать)
     * @return instanceof desc
     */
    public static boolean instanceOf(@Nullable Object obj, @NotNull @Const String desc) {
        return throwUnprocessed();
    }

    /**
     * Synchronized (начало)
     * @param ref Объект
     */
    public static void monitorenter(@NotNull Object ref) {
        throwUnprocessed();
    }

    /**
     * Synchronized (Конец)
     * @param ref Объект
     */
    public static void monitorexit(@NotNull Object ref) {
        throwUnprocessed();
    }

    // ==================== Возвраты ====================

    public static void ret() {
        throwUnprocessed();
    }

    public static void areturn(@Nullable Object value) {
        throwUnprocessed();
    }

    public static void ireturn(int value) {
        throwUnprocessed();
    }

    public static void lreturn(long value) {
        throwUnprocessed();
    }

    public static void freturn(float value) {
        throwUnprocessed();
    }

    public static void dreturn(double value) {
        throwUnprocessed();
    }

    public static void breturn(byte value) {
        throwUnprocessed();
    }

    public static void sreturn(short value) {
        throwUnprocessed();
    }

    public static void creturn(char value) {
        throwUnprocessed();
    }

    // ==================== Стек ====================

    public static void nop() {
        throwUnprocessed();
    }

    public static void pop() {
        throwUnprocessed();
    }

    public static void pop2() {
        throwUnprocessed();
    }

    public static void dup() {
        throwUnprocessed();
    }

    public static void dup2() {
        throwUnprocessed();
    }

    public static void dupX1() {
        throwUnprocessed();
    }

    public static void dupX2() {
        throwUnprocessed();
    }

    public static void dup2X1() {
        throwUnprocessed();
    }

    public static void dup2X2() {
        throwUnprocessed();
    }

    public static void swap() {
        throwUnprocessed();
    }

    // ==================== Сравнение с null ====================

    public static void ifnull(@NotNull @Const String name) {
        throwUnprocessed();
    }

    public static void ifnonnull(@NotNull @Const String name) {
        throwUnprocessed();
    }

    public static void if_acmpnull(@NotNull @Const String name) {
        throwUnprocessed();
    }

    public static void if_acmpnonnull(@NotNull @Const String name) {
        throwUnprocessed();
    }

    // ==================== Conversions ====================

    public static int i2b(int value) {
        throwUnprocessed();
        return 0;
    }

    public static int i2c(int value) {
        throwUnprocessed();
        return 0;
    }

    public static int i2d(int value) {
        throwUnprocessed();
        return 0;
    }

    public static int i2f(int value) {
        throwUnprocessed();
        return 0;
    }

    public static int i2l(int value) {
        throwUnprocessed();
        return 0;
    }

    public static int i2s(int value) {
        throwUnprocessed();
        return 0;
    }

    public static long l2d(long value) {
        throwUnprocessed();
        return 0;
    }

    public static long l2f(long value) {
        throwUnprocessed();
        return 0;
    }

    public static int l2i(long value) {
        throwUnprocessed();
        return 0;
    }

    public static float f2d(float value) {
        throwUnprocessed();
        return 0;
    }

    public static float f2i(float value) {
        throwUnprocessed();
        return 0;
    }

    public static float f2l(float value) {
        throwUnprocessed();
        return 0;
    }

    public static double d2f(double value) {
        throwUnprocessed();
        return 0;
    }

    public static double d2i(double value) {
        throwUnprocessed();
        return 0;
    }

    public static double d2l(double value) {
        throwUnprocessed();
        return 0;
    }

    public static int i2int(int value) {
        throwUnprocessed();
        return 0;
    }

    /**
     * Выбрасывает {@link NotProcessedInsertionException} с fresh stack trace,
     * указывающим на место вызова, а не на место создания исключения.
     */
    @ApiStatus.Internal
    private static <T> T throwUnprocessed() {
        throw new NotProcessedInsertionException("Не обработанная вставка!");
    }
}
