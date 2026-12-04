package com.mojang.renderpearl.api.pipeline;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/ShaderType.class */
public enum ShaderType {
    VERTEX("vertex", ".vsh"),
    FRAGMENT("fragment", ".fsh");
    
    private final String name;
    private final String extension;

    ShaderType(final String name, final String extension) {
        this.name = name;
        this.extension = extension;
    }

    public String getName() {
        return this.name;
    }

    public String getExtension() {
        return this.extension;
    }
}
