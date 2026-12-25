package ru.DmN.bpl.test

import org.junit.jupiter.api.Assertions
import org.objectweb.asm.Opcodes
import ru.DmN.bpl.BytecodeUtils
import ru.DmN.bpl.CallBuilder
import ru.DmN.bpl.FieldBuilder
import ru.DmN.bpl.annotations.*
import ru.DmN.uu.Unsafe
import java.lang.invoke.CallSite
import java.lang.invoke.ConstantCallSite
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType
import java.lang.reflect.Modifier

@Suppress("unused")
@BytecodeProcessor
object KotlinTests {
    @FMRename(desc = "Ljava/lang/Class;")
    @Modifiers(Modifier.PUBLIC or Modifier.STATIC or Modifier.FINAL)
    @JvmStatic
    var `test$field0`: Any? = null

    init {
        val clazz = KotlinTests::class.java
        FieldBuilder("ru/DmN/bpl/test/KotlinTests", "test\$field0", "Ljava/lang/Class;").set(clazz)
    }

    object TestClass0 {
        @JvmStatic
        fun add(a: Int, b: Int): Int {
            return a + b
        }
    }

    @JvmRecord
    data class TestClass1(@JvmField val value: Int) {
        fun add(b: Int): Int {
            return value + b
        }
    }

    class TestClass2(@JvmField var value: Int) {
        fun add(b: Int): Int {
            return value + b
        }
    }

    open class TestClass3 {
        open fun foo(): Int {
            return 21
        }
    }

    /**
     * Удаление кода через spec$startDelete / spec$endDelete
     */
    @JvmStatic
    fun test0() {
        BytecodeUtils.`spec$startDelete`()
        Assertions.fail<Any>()
        BytecodeUtils.`spec$endDelete`()
    }

    /**
     * Вставка `nop` опкода через spec$opcode
     */
    @JvmStatic
    fun test1() {
        BytecodeUtils.`spec$opcode`(0x0) // NOP
    }

    /**
     * Вставка `goto` и метки через jmp / spec$label
     */
    @JvmStatic
    fun test2() {
        var i = 0
        BytecodeUtils.`spec$label`("loop") // loop:
        i++
        if (i < 100)
            BytecodeUtils.jmp("loop") // goto loop
        Assertions.assertEquals(i, 100)
    }

    /**
     * Условный переход `ifeq` на метку
     */
    @JvmStatic
    fun test3() {
        var i = 0
        BytecodeUtils.`spec$label`("done") // done:
        BytecodeUtils.load(i) // загрузить i в стек
        BytecodeUtils.jmp("skip", Opcodes.IFEQ) // ifeq skip
        i = 42
        BytecodeUtils.`spec$label`("skip") // skip:
        Assertions.assertEquals(i, 0) // если ifeq сработал, i остался 0
    }

    /**
     * CallBuilder: статический вызов метода
     */
    @JvmStatic
    fun test4() {
        val a = 12
        val b = 21
        val c = CallBuilder("add", "(II)I", "ru/DmN/bpl/test/KotlinTests\$TestClass0")
            .arg(a)
            .arg(b)
            .invokeStatic(false)
            .endI()
        Assertions.assertEquals(a + b, c)
    }

    /**
     * CallBuilder: виртуальный вызов метода
     */
    @JvmStatic
    fun test5() {
        val a = TestClass1(4)
        val b = 202
        val c = CallBuilder("add", "(I)I", "ru/DmN/bpl/test/KotlinTests\$TestClass1")
            .arg(a)
            .arg(b)
            .invokeVirtual()
            .endI()
        Assertions.assertEquals(a.value + b, c)
    }

    /**
     * CallBuilder: invokeDynamic №1
     */
    @JvmStatic
    fun test6() {
        val a = 707
        val b = 70
        val c = CallBuilder("add", "(II)I", "ru/DmN/bpl/test/KotlinTests")
            .arg(a)
            .arg(b)
            .invokeDynamic("bootstrapA", "(Ljava/lang/invoke/MethodHandles\$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;")
            .endI()
        Assertions.assertEquals(a + b, c)
    }

    /**
     * CallBuilder: invokeDynamic №2 с дополнительными аргументами
     */
    @JvmStatic
    fun test7() {
        val a = TestClass1(400)
        val b = 4
        val c = CallBuilder("add", "(Lru/DmN/bpl/test/KotlinTests\$TestClass1;I)I", "ru/DmN/bpl/test/KotlinTests")
            .arg(a)
            .arg(b)
            .invokeDynamic("bootstrap$", "(Ljava/lang/invoke/MethodHandles\$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/Class;ILjava/lang/Class;)Ljava/lang/invoke/CallSite;", 3)
            .arg(TestClass1::class.java)
            .arg(0)
            .arg(KotlinTests::class.java)
            .endI()
        Assertions.assertEquals(a.value + b, c)
    }

    /**
     * CallBuilder: alloc + invokeSpecial (создание объекта)
     */
    @JvmStatic
    fun test8() {
        val obj = CallBuilder("<init>", "(I)V", "ru/DmN/bpl/test/KotlinTests\$TestClass1")
            .alloc()
            .arg(202)
            .invokeSpecial(false)
            .endA()
        Assertions.assertEquals((obj as TestClass1).value, 202)
    }

    /**
     * FieldBuilder: получение статического поля
     */
    @JvmStatic
    fun test9() {
        val value = FieldBuilder("java/lang/System", "out", "Ljava/io/PrintStream;").a
        Assertions.assertEquals(System.out, value)
    }

    /**
     * FieldBuilder: получение обычного поля
     */
    @JvmStatic
    fun test10() {
        val obj = TestClass1(777)
        val value = FieldBuilder("ru/DmN/bpl/test/KotlinTests\$TestClass1", "value", "I", obj).i
        Assertions.assertEquals(obj.value, value)
    }

    /**
     * FieldBuilder: установка обычного поля
     */
    @JvmStatic
    fun test11() {
        val obj = TestClass2(228)
        FieldBuilder("ru/DmN/bpl/test/KotlinTests\$TestClass2", "value", "I", obj).set(337)
        Assertions.assertEquals(obj.value, 337)
    }

    /**
     * Проверка instanceof
     */
    @JvmStatic
    fun test12() {
        val f = BytecodeUtils.instanceOf(Any(), "java/lang/String")
        Assertions.assertFalse(f)
        val t = BytecodeUtils.instanceOf("", "java/lang/String")
        Assertions.assertTrue(t)
    }

    /**
     * Проверка checkcast
     */
    @JvmStatic
    fun test13() {
        val obj: Any = 12
        val i = BytecodeUtils.checkcast<Int>(obj, "java/lang/Integer")
        Assertions.assertEquals(i, 12)
    }

    /**
     * Проверка athrow (выброс исключения)
     */
    @JvmStatic
    fun test14() {
        try {
            val throwable = Throwable("Success!")
            BytecodeUtils.athrow(throwable)
            Assertions.fail<Any>()
        } catch (throwable: Throwable) {
            Assertions.assertEquals(throwable.message, "Success!")
        }
    }

    /**
     * Удаление кода через @DeleteLines
     */
    @DeleteLines(start = [246], end = [247])
    @JvmStatic
    fun test15() {
        Assertions.fail<Any>()
    }

    /**
     * Ldc: загрузка Class
     */
    @JvmStatic
    fun test16() {
        val cfn = Class.forName("java.lang.Object")
        val ldc = BytecodeUtils.`ldc$class`<Any>("java/lang/Object")
        Assertions.assertEquals(cfn, ldc)
    }

    /**
     * Ldc: загрузка MethodType
     */
    @JvmStatic
    fun test17() {
        val obj = MethodType.methodType(Void.TYPE, Int::class.javaPrimitiveType)
        val ldc = BytecodeUtils.`ldc$mt`("(I)V")
        Assertions.assertEquals(obj, ldc)
    }

    /**
     * Ldc: загрузка MethodHandle
     */
    @JvmStatic
    fun test18() {
        val obj = MethodHandles.lookup().findStatic(TestClass0::class.java, "add", MethodType.methodType(Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType))
        val ldc = BytecodeUtils.`ldc$mh`(Opcodes.H_INVOKESTATIC, "ru/DmN/bpl/test/KotlinTests\$TestClass0", "add", "(II)I", false)
        Assertions.assertNotEquals(obj, ldc) // obj ptr != ldc ptr
        Assertions.assertEquals(obj.toString(), ldc.toString()) // obj method == ldc method
    }

    /**
     * Множественное наследование через @Extends
     */
    @JvmStatic
    fun test19() {
        val obj0 = TestClass3()
        val obj1 = TestClass4()
        Assertions.assertEquals(obj0.foo(), 21)
        Unsafe.unsafe.putLong(TestClass4::class.java, 16L, Unsafe.unsafe.getLong(Runnable::class.java, 16L))
        Assertions.assertTrue(TestClass4::class.java.isInterface)
        Assertions.assertEquals(obj1.foo(), 33)
    }

    /**
     * Операция `dup` + `pop` — стек остаётся чистым
     */
    @JvmStatic
    fun test20() {
        val obj = Any()
        BytecodeUtils.load(obj)
        BytecodeUtils.dup()
        BytecodeUtils.pop()
        Assertions.assertNotNull(obj)
    }

    /**
     * Операция `arraylength` + `pop` — стек остаётся чистым
     */
    @JvmStatic
    fun test21() {
        val arr = intArrayOf(1, 2, 3)
        BytecodeUtils.load(arr)
        BytecodeUtils.arraylength(arr)
        BytecodeUtils.pop()
        Assertions.assertEquals(3, arr.size)
    }

    /**
     * Проверка `ifnull` — переход на метку если null
     */
    @JvmStatic
    fun test22() {
        val obj: Any? = null
        BytecodeUtils.load(obj)
        BytecodeUtils.jmp("isNull22", Opcodes.IFNULL)
        Assertions.fail<Any>("должно перейти на метку")
        BytecodeUtils.`spec$label`("isNull22")
        Assertions.assertNull(obj)
    }

    /**
     * Проверка `ifnonnull` — переход на метку если не null
     */
    @JvmStatic
    fun test23() {
        val obj = Any()
        BytecodeUtils.load(obj)
        BytecodeUtils.jmp("notNull23", Opcodes.IFNONNULL)
        Assertions.fail<Any>("не должно перейти")
        BytecodeUtils.`spec$label`("notNull23")
        Assertions.assertNotNull(obj)
    }

    /**
     * Сохранение элемента массива `iastore`
     */
    @JvmStatic
    fun test24() {
        val arr = IntArray(5)
        BytecodeUtils.iastore(arr, 2, 99)
        Assertions.assertEquals(99, arr[2])
    }

    @JvmStatic
    fun test777() {
        println("All kotlin success!")
    }

    @JvmStatic
    fun bootstrapA(lookup: MethodHandles.Lookup, name: String?, type: MethodType?): CallSite =
        ConstantCallSite(lookup.findStatic(TestClass0::class.java, name, type))

    @JvmStatic
    fun `bootstrap$`(lookup: MethodHandles.Lookup, name: String, type: MethodType, clazz: Class<*>?, calltype: Int, caller: Class<*>?): CallSite =
        ConstantCallSite(
            when {
                name == "<init>" -> lookup.findConstructor(clazz, type)
                calltype == 0 -> lookup.findVirtual(clazz, name, type.dropParameterTypes(0, 1))
                calltype == 1 -> lookup.findStatic(clazz, name, type)
                calltype == 2 -> lookup.findSpecial(clazz, name, type.dropParameterTypes(0, 1), caller)
                else -> throw IllegalStateException("Unexpected value: $calltype")
            }
        )

    @BytecodeProcessor
    @Extends(extend = "ru/DmN/bpl/test/KotlinTests\$TestClass3")
    class TestClass4 {
        @Modifiers(Modifier.PUBLIC)
        @MakeConstructor
        fun init() {
            CallBuilder("<init>", "()V", "ru/DmN/bpl/test/KotlinTests\$TestClass3")
                .arg(this)
                .invokeSpecial(false)
                .end()
        }

        fun foo(): Int =
            CallBuilder("foo", "()I", "ru/DmN/bpl/test/KotlinTests\$TestClass3")
                .arg(this)
                .invokeSpecial(false)
                .endI() + 12
    }
}
