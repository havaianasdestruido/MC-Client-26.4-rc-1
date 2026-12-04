package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/* loaded from: client (1).jar:com/mojang/realmsclient/dto/ValueObject.class */
public abstract class ValueObject {
    public String toString() {
        Field[] fields;
        StringBuilder sb = new StringBuilder("{");
        for (Field f : getClass().getFields()) {
            if (!isStatic(f)) {
                try {
                    sb.append(getName(f)).append("=").append(f.get(this)).append(" ");
                } catch (IllegalAccessException e) {
                }
            }
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append('}');
        return sb.toString();
    }

    private static String getName(final Field f) {
        SerializedName override = f.getAnnotation(SerializedName.class);
        return override != null ? override.value() : f.getName();
    }

    private static boolean isStatic(final Field f) {
        return Modifier.isStatic(f.getModifiers());
    }
}
