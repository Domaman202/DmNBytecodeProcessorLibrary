package ru.DmN.bpl.utils;

import ru.DmN.bpl.exceptions.ProcessException;

import java.util.List;
import java.util.Map;

/**
 * Валидатор аннотаций библиотеки байткод-процессора.
 * Проверяет корректность параметров аннотаций перед их обработкой.
 */
public final class AnnotationValidator {

    private AnnotationValidator() {
    }

    /**
     * Валидирует аннотации на уровне класса.
     *
     * @param simpleName Простое имя аннотации (без пакета)
     * @param data       Данные аннотации (карта ключ-значение)
     * @throws ProcessException если параметры некорректны
     */
    @SuppressWarnings("unchecked")
    public static void validateClassAnnotation(String simpleName, Map<String, Object> data) {
        switch (simpleName) {
            case "Extends" -> {
                if (data.containsKey("extend")) {
                    var extend = (String) data.get("extend");
                    if (extend == null || extend.isEmpty())
                        throw new ProcessException("@Extends.extend не может быть пустым");
                }
            }
            case "TRename" -> {
                var value = (String) data.get("value");
                if (value == null || value.isEmpty())
                    throw new ProcessException("@TRename.value не может быть пустым");
            }
            case "DescMap" -> {
                var odesc = (List<String>) data.get("odesc");
                var ndesc = (List<String>) data.get("ndesc");
                validateListsSameSize(odesc, ndesc, "@DescMap");
            }
            case "Annotations" -> {
                if (!data.containsKey("value"))
                    throw new ProcessException("@Annotations.value не может быть null");
            }
            case "Modifiers" -> {
                if (!data.containsKey("value"))
                    throw new ProcessException("@Modifiers.value не может быть null");
            }
        }
    }

    /**
     * Валидирует аннотации на уровне поля.
     */
    public static void validateFieldAnnotation(String simpleName, Map<String, Object> data) {
        switch (simpleName) {
            case "Annotations" -> {
                if (!data.containsKey("value"))
                    throw new ProcessException("@Annotations.value не может быть null");
            }
            case "FMRename" -> {
                if (data.containsKey("name")) {
                    var name = (String) data.get("name");
                    if (name == null || name.isEmpty())
                        throw new ProcessException("@FMRename.name не может быть пустым");
                }
                if (data.containsKey("desc")) {
                    var descValue = (String) data.get("desc");
                    if (descValue == null || descValue.isEmpty())
                        throw new ProcessException("@FMRename.desc не может быть пустым");
                }
            }
            case "Modifiers" -> {
                if (!data.containsKey("value"))
                    throw new ProcessException("@Modifiers.value не может быть null");
            }
        }
    }

    /**
     * Валидирует аннотации на уровне метода.
     *
     * @param simpleName  Простое имя аннотации
     * @param data        Данные аннотации
     * @param methodName  Имя метода (для контекста исключения)
     * @throws ProcessException если параметры некорректны
     */
    public static void validateMethodAnnotation(String simpleName, Map<String, Object> data, String methodName) {
        String context = methodName != null ? " в методе '" + methodName + "'" : "";
        switch (simpleName) {
            case "ExtendSL" -> {
                if (data.containsKey("stack") && !(data.get("stack") instanceof Integer))
                    throw new ProcessException("@ExtendSL.stack должен быть int" + context);
                if (data.containsKey("local") && !(data.get("local") instanceof Integer))
                    throw new ProcessException("@ExtendSL.local должен быть int" + context);
            }
            case "Annotations" -> {
                if (!data.containsKey("value"))
                    throw new ProcessException("@Annotations.value не может быть null" + context);
            }
            case "DeleteLines" -> {
                if (!data.containsKey("start") || !data.containsKey("end"))
                    throw new ProcessException("@DeleteLines.start и @DeleteLines.end обязательны" + context);
            }
            case "FMRename" -> {
                if (data.containsKey("name")) {
                    var name = (String) data.get("name");
                    if (name == null || name.isEmpty())
                        throw new ProcessException("@FMRename.name не может быть пустым" + context);
                }
                if (data.containsKey("desc")) {
                    var descValue = (String) data.get("desc");
                    if (descValue == null || descValue.isEmpty())
                        throw new ProcessException("@FMRename.desc не может быть пустым" + context);
                }
            }
            case "Modifiers" -> {
                if (!data.containsKey("value"))
                    throw new ProcessException("@Modifiers.value не может быть null" + context);
            }
            case "MakeConstructor", "MakeClassInit", "BytecodeProcessor", "Delete" -> {
                // не требуют дополнительной валидации
            }
        }
    }

    /**
     * Проверяет, что два списка имеют одинаковый размер и не null.
     */
    public static void validateListsSameSize(List<?> a, List<?> b, String annotation) {
        if (a == null || b == null || a.size() != b.size())
            throw new ProcessException(annotation + ": списки должны быть одинакового размера и не null");
    }

    /**
     * Проверяет диапазон удаления @DeleteLines.
     */
    public static void validateDeleteRange(int start, int end) {
        if (start > end)
            throw new ProcessException("@DeleteLines: start (" + start + ") не может быть больше end (" + end + ")");
    }
}
