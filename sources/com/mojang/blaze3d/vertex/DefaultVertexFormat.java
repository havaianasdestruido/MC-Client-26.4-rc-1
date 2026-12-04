package com.mojang.blaze3d.vertex;

import com.mojang.renderpearl.api.GpuFormat;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/DefaultVertexFormat.class */
public class DefaultVertexFormat {
    private static final GpuFormat POSITION_FORMAT = GpuFormat.RGB32_FLOAT;
    private static final GpuFormat COLOR_FORMAT = GpuFormat.RGBA8_UNORM;
    private static final GpuFormat UV0_FORMAT = GpuFormat.RG32_FLOAT;
    private static final GpuFormat UV1_FORMAT = GpuFormat.RG16_SINT;
    private static final GpuFormat UV2_FORMAT = GpuFormat.RG16_SINT;
    private static final GpuFormat UV3_FORMAT = GpuFormat.RG32_FLOAT;
    private static final GpuFormat NORMAL_FORMAT = GpuFormat.RGBA8_SNORM;
    private static final GpuFormat LINE_WIDTH_FORMAT = GpuFormat.R32_FLOAT;
    private static final GpuFormat CHUNK_POSITION_FORMAT = GpuFormat.RGB32_SINT;
    private static final GpuFormat CHUNK_VISIBILITY_FORMAT = GpuFormat.R32_FLOAT;
    private static final GpuFormat CHUNK_BUFFER_OFFSETS_FORMAT = GpuFormat.RG32_SINT;
    public static final String POSITION_SEMANTIC_NAME = "Position";
    public static final String COLOR_SEMANTIC_NAME = "Color";
    public static final String UV0_SEMANTIC_NAME = "UV0";
    public static final String UV2_SEMANTIC_NAME = "UV2";
    public static final VertexFormat BLOCK = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).build();
    public static final String CHUNK_POSITION_SEMANTIC_NAME = "ChunkPosition";
    public static final String CHUNK_VISIBILITY_SEMANTIC_NAME = "ChunkVisibility";
    public static final String CHUNK_BUFFER_OFFSETS_SEMANTIC_NAME = "BufferStartOffsets";
    public static final VertexFormat CHUNK_DATA_INSTANCED = VertexFormat.builder(1).addAttribute(CHUNK_POSITION_SEMANTIC_NAME, CHUNK_POSITION_FORMAT).addAttribute(CHUNK_VISIBILITY_SEMANTIC_NAME, CHUNK_VISIBILITY_FORMAT).addAttribute(CHUNK_BUFFER_OFFSETS_SEMANTIC_NAME, CHUNK_BUFFER_OFFSETS_FORMAT).build();
    public static final String UV1_SEMANTIC_NAME = "UV1";
    public static final String NORMAL_SEMANTIC_NAME = "Normal";
    public static final VertexFormat ENTITY = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(UV1_SEMANTIC_NAME, UV1_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).addAttribute(NORMAL_SEMANTIC_NAME, NORMAL_FORMAT).build();
    public static final String UV3_SEMANTIC_NAME = "UV3";
    public static final VertexFormat ENTITY_GLINT_SPECIAL = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(UV1_SEMANTIC_NAME, UV1_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).addAttribute(UV3_SEMANTIC_NAME, UV3_FORMAT).addAttribute(NORMAL_SEMANTIC_NAME, NORMAL_FORMAT).build();
    public static final VertexFormat PARTICLE = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).build();
    public static final VertexFormat POSITION = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).build();
    public static final VertexFormat POSITION_COLOR = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).build();
    public static final VertexFormat POSITION_COLOR_NORMAL = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(NORMAL_SEMANTIC_NAME, NORMAL_FORMAT).build();
    public static final VertexFormat POSITION_COLOR_LIGHTMAP = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).build();
    public static final VertexFormat POSITION_TEX = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).build();
    public static final VertexFormat POSITION_TEX_COLOR = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).build();
    public static final VertexFormat POSITION_COLOR_TEX_LIGHTMAP = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).build();
    public static final VertexFormat POSITION_TEX_LIGHTMAP_COLOR = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(UV2_SEMANTIC_NAME, UV2_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).build();
    public static final VertexFormat POSITION_TEX_COLOR_NORMAL = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(UV0_SEMANTIC_NAME, UV0_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(NORMAL_SEMANTIC_NAME, NORMAL_FORMAT).build();
    public static final String LINE_WIDTH_SEMANTIC_NAME = "LineWidth";
    public static final VertexFormat POSITION_COLOR_LINE_WIDTH = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(LINE_WIDTH_SEMANTIC_NAME, LINE_WIDTH_FORMAT).build();
    public static final VertexFormat POSITION_COLOR_NORMAL_LINE_WIDTH = VertexFormat.builder(0).addAttribute(POSITION_SEMANTIC_NAME, POSITION_FORMAT).addAttribute(COLOR_SEMANTIC_NAME, COLOR_FORMAT).addAttribute(NORMAL_SEMANTIC_NAME, NORMAL_FORMAT).addAttribute(LINE_WIDTH_SEMANTIC_NAME, LINE_WIDTH_FORMAT).build();
}
