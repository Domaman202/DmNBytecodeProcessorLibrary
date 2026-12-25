# DmNBytecodeUtils (ru.DmN.bpl)

Библиотека для постобработки Java-байткода на основе [ObjectWeb ASM](https://asm.ow2.io/).
Позволяет модилифицировать классы во время загрузки с помощью аннотаций и fluent-DSL для вставки инструкций.

## Возможности

* **Аннотационная обработка классов** — `@BytecodeProcessor`, `@Extends`, `@TRename`, `@DescMap`, `@Annotations`, `@Modifiers`, `@Delete`, `@FMRename`, `@MakeConstructor`, `@MakeClassInit`, `@DeleteLines`, `@ExtendSL`.
* **Fluent-DSL для вставки инструкций** — `BytecodeUtils` (`spec$opcode`, `jmp`, `load`, `ldc$mh`, `ldc$mt`, `ldc$class`, `alloc`, `athrow`, `checkcast`, `instanceOf`, `monitorenter`, `monitorexit`), `CallBuilder` и `FieldBuilder`.
* **Управление потоком** — метки (`spec$label`), переходы (`jmp`), удаление фрагментов кода (`spec$startDelete` / `spec$endDelete`, `@DeleteLines`).
* **Динамические вызовы** — `invokeDynamic` с поддержкой бутстрап-методов, `ldc` для `MethodHandle`, `MethodType`, `Class`.
* **Работа с полями** — `FieldBuilder` для чтения/записи статических и обычных полей.

## Структура модуля

```
src/main/java/ru/DmN/bpl/
├── ClassProcessor.java      — основной байткод-процессор (наследует ClassNode)
├── BytecodeUtils.java       — маркеры для вставки инструкций в исходный код
├── CallBuilder.java         — fluent-построитель вызовов методов
├── FieldBuilder.java        — fluent-построитель доступа к полям
├── annotations/             — аннотации для настройки обработки
├── exceptions/              — ProcessException, NotProcessedInsertionException
└── utils/
    ├── AbstractAction.java  — базовый класс для парсинга действий CallBuilder/FieldBuilder
    ├── CallBuilderAction.java
    ├── CollectionsHelper.java
    ├── FieldBuilderAction.java
    ├── LabelMap.java
    └── DeleteAnnotation.java
```

## Как использовать

### Подключение

Библиотека собирается Gradle. Артект публикации: `io.github.domaman202:DmNBytecodeUtils`.

Зависимости:
* `org.ow2.asm:asm:9.11.1`
* `org.ow2.asm:asm-tree:9.11.1`
* `org.jetbrains:annotations:23.0.0`

### Обработка класса

```java
byte[] original = ...; // скомпилированный .class

ClassProcessor processor = new ClassProcessor();
new ClassReader(original).accept(processor, 0);

ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
processor.accept(writer);
byte[] modified = writer.toByteArray();
```

`ClassProcessor` расширяет `ClassNode`, поэтому `visitEnd()` вызывается после полного чтения класса — именно там применяются все аннотации.

### Примеры аннотаций

```java
@BytecodeProcessor              // пометить класс/метод для обработки
@Extends(extend = "java/lang/Object", impl = {"java/io/Serializable"})
@TRename("ru/dmn/NewName")      // переименовать класс
@DescMap(odesc = {"Old"}, ndesc = {"New"})
@Annotations("Ljava/lang/Deprecated;")
@Modifiers(Modifier.PUBLIC)
@Delete                         // удалить поле/метод
@FMRename(name = "newName", desc = "I")
@MakeConstructor                // превратить метод в конструктор <init>
@MakeClassInit                  // превратить метод в <clinit>
@DeleteLines(start = {10}, end = {20})
@ExtendSL(stack = 2, local = 1)
```

### Пример CallBuilder (вставка вызова метода)

```java
int result = new CallBuilder("add", "(II)I", "ru/dmn/MyClass")
        .arg(a)
        .arg(b)
        .invokeStatic(false)
        .endI();
```

При обработке байткода цепочка `.arg().invokeStatic().endI()` заменяется на реальные инструкции ASM (`invokeStatic` + оставление результата в стеке).

### Пример FieldBuilder (доступ к полю)

```java
Object value = new FieldBuilder("java/lang/System", "out", "Ljava/io/PrintStream;").getA();
new FieldBuilder("ru/dmn/MyClass", "counter", "I").set(42);
```

## Примечания

* Пакет `ru.DmN.bpl` сохранён с заглавных букв для обратной совместимости (не переименовывайте в `ru.dmn.bpl`, если уже используете библиотеку).
* Методы `BytecodeUtils`, `CallBuilder`, `FieldBuilder` в исходном коде выбрасывают `NotProcessedInsertionException` — это маркеры, которые заменяются на реальные инструкции во время обработки `ClassProcessor`. Если исключение дошло до выполнения, значит класс не был обработан процессором.
* `LabelMap` используется для сопоставления имён меток (`spec$label` / `jmp`) с реальными метками ASM.
* Для автоматической постобработки классов в Gradle-проектах используйте плагин `io.github.domaman202.bytecode-processor` (пакет `ru.DmN.bpl.gradle`).

## Лицензия

Распространяется под лицензией [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt).
