package com.example.xposed

import java.lang.reflect.Field
import java.lang.reflect.Method

/**
 * Non-throwing reflection utilities for safely probing AOSP / LineageOS 23 / PixelOS
 * System UI classes across Android 16 forks without crashing System UI.
 */
object SafeReflect {

    fun findClassOrNull(name: String, classLoader: ClassLoader?): Class<*>? {
        if (classLoader == null) return null
        return runCatching { Class.forName(name, false, classLoader) }.getOrNull()
    }

    fun findFirstClass(names: List<String>, classLoader: ClassLoader?): Pair<String, Class<*>>? {
        for (name in names) {
            val clazz = findClassOrNull(name, classLoader)
            if (clazz != null) return name to clazz
        }
        return null
    }

    fun findMethodOrNull(
        clazz: Class<*>,
        methodName: String,
        vararg paramTypes: Class<*>
    ): Method? {
        var current: Class<*>? = clazz
        while (current != null) {
            runCatching {
                return current.getDeclaredMethod(methodName, *paramTypes).apply {
                    isAccessible = true
                }
            }
            current = current.superclass
        }
        return null
    }

    fun findMethodsByName(clazz: Class<*>, methodName: String): List<Method> {
        val result = mutableListOf<Method>()
        var current: Class<*>? = clazz
        while (current != null && current != Any::class.java) {
            runCatching {
                current.declaredMethods
                    .filter { it.name == methodName }
                    .forEach { method ->
                        runCatching { method.isAccessible = true }
                        result.add(method)
                    }
            }
            current = current.superclass
        }
        return result
    }

    fun findFieldOrNull(clazz: Class<*>, fieldName: String): Field? {
        var current: Class<*>? = clazz
        while (current != null && current != Any::class.java) {
            runCatching {
                return current.getDeclaredField(fieldName).apply {
                    isAccessible = true
                }
            }
            current = current.superclass
        }
        return null
    }

    fun getFieldValue(target: Any?, fieldName: String): Any? {
        if (target == null) return null
        return runCatching {
            findFieldOrNull(target.javaClass, fieldName)?.get(target)
        }.getOrNull()
    }

    fun setBooleanField(target: Any?, fieldName: String, value: Boolean): Boolean {
        if (target == null) return false
        return runCatching {
            val field = findFieldOrNull(target.javaClass, fieldName) ?: return false
            field.setBoolean(target, value)
            true
        }.getOrDefault(false)
    }

    fun callMethodOrNull(target: Any?, methodName: String, vararg args: Any?): Any? {
        if (target == null) return null
        return runCatching {
            val candidates = findMethodsByName(target.javaClass, methodName)
                .filter { it.parameterCount == args.size }
            val method = candidates.firstOrNull() ?: return null
            method.invoke(target, *args)
        }.getOrNull()
    }

    fun getSystemProperty(key: String, default: String = ""): String {
        return runCatching {
            val sp = Class.forName("android.os.SystemProperties")
            val get = sp.getMethod("get", String::class.java, String::class.java)
            (get.invoke(null, key, default) as? String) ?: default
        }.getOrDefault(default)
    }
}
