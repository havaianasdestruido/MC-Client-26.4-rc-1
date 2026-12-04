package net.minecraft.client.renderer.block.dispatch.multipart;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/multipart/Condition.class */
public interface Condition {
    public static final Codec<Condition> CODEC = Codec.recursive("condition", self -> {
        Codec<CombinedCondition> combinerCodec = Codec.simpleMap(CombinedCondition.Operation.CODEC, self.listOf(), StringRepresentable.keys(CombinedCondition.Operation.values())).codec().comapFlatMap(map -> {
            if (map.size() != 1) {
                return DataResult.error(() -> {
                    return "Invalid map size for combiner condition, expected exactly one element";
                });
            }
            Map.Entry<CombinedCondition.Operation, List<Condition>> entry = (Map.Entry) map.entrySet().iterator().next();
            return DataResult.success(new CombinedCondition(entry.getKey(), entry.getValue()));
        }, condition -> {
            return Map.of(condition.operation(), condition.terms());
        });
        return Codec.either(combinerCodec, KeyValueCondition.CODEC).flatComapMap(either -> {
            return (Condition) either.map(l -> {
                return l;
            }, r -> {
                return r;
            });
        }, 
        /*  JADX ERROR: Method code generation error
            jadx.core.utils.exceptions.CodegenException: Error generate insn: 0x003b: RETURN  
              (wrap: com.mojang.serialization.Codec : 0x0036: INVOKE  (r0v6 com.mojang.serialization.Codec A[REMOVE]) = 
              (wrap: com.mojang.serialization.Codec : 0x0029: INVOKE  (r0v5 com.mojang.serialization.Codec A[REMOVE]) = 
              (r0v3 'combinerCodec' com.mojang.serialization.Codec<net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition> A[D('combinerCodec' com.mojang.serialization.Codec<net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition>)])
              (wrap: com.mojang.serialization.Codec<net.minecraft.client.renderer.block.dispatch.multipart.KeyValueCondition> : 0x0026: SGET  (r1v3 com.mojang.serialization.Codec<net.minecraft.client.renderer.block.dispatch.multipart.KeyValueCondition> A[REMOVE]) =  net.minecraft.client.renderer.block.dispatch.multipart.KeyValueCondition.CODEC com.mojang.serialization.Codec)
             type: STATIC call: com.mojang.serialization.Codec.either(com.mojang.serialization.Codec, com.mojang.serialization.Codec):com.mojang.serialization.Codec)
              (wrap: java.util.function.Function : 0x002c: INVOKE_CUSTOM (r1v4 java.util.function.Function A[REMOVE]) = 
             handle type: INVOKE_STATIC
             lambda: java.util.function.Function.apply(java.lang.Object):java.lang.Object
             call insn: ?: INVOKE  (v0 com.mojang.datafixers.util.Either) type: STATIC call: net.minecraft.client.renderer.block.dispatch.multipart.Condition.lambda$static$4(com.mojang.datafixers.util.Either):net.minecraft.client.renderer.block.dispatch.multipart.Condition)
              (wrap: java.util.function.Function : 0x0031: INVOKE_CUSTOM (r2v3 java.util.function.Function A[REMOVE]) = 
             handle type: INVOKE_STATIC
             lambda: java.util.function.Function.apply(java.lang.Object):java.lang.Object
             call insn: ?: INVOKE  (v0 net.minecraft.client.renderer.block.dispatch.multipart.Condition) type: STATIC call: net.minecraft.client.renderer.block.dispatch.multipart.Condition.lambda$static$7(net.minecraft.client.renderer.block.dispatch.multipart.Condition):com.mojang.serialization.DataResult)
             type: INTERFACE call: com.mojang.serialization.Codec.flatComapMap(java.util.function.Function, java.util.function.Function):com.mojang.serialization.Codec)
             in method: net.minecraft.client.renderer.block.dispatch.multipart.Condition.lambda$static$0(com.mojang.serialization.Codec):com.mojang.serialization.Codec, file: client (1).jar:net/minecraft/client/renderer/block/dispatch/multipart/Condition.class
            	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:309)
            	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:272)
            	at jadx.core.codegen.RegionGen.makeSimpleBlock(RegionGen.java:91)
            	at jadx.core.dex.nodes.IBlock.generate(IBlock.java:15)
            	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
            	at jadx.core.dex.regions.Region.generate(Region.java:35)
            	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
            	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:296)
            	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:275)
            	at jadx.core.codegen.InsnGen.makeInlinedLambdaMethod(InsnGen.java:1025)
            	at jadx.core.codegen.InsnGen.makeInvokeLambda(InsnGen.java:924)
            	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:815)
            	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
            	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
            	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
            	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
            	at jadx.core.codegen.InsnGen.generateMethodArguments(InsnGen.java:1097)
            	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:872)
            	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
            	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:285)
            	at jadx.core.codegen.ClassGen.addInsnBody(ClassGen.java:505)
            	at jadx.core.codegen.ClassGen.addField(ClassGen.java:416)
            	at jadx.core.codegen.ClassGen.addFields(ClassGen.java:387)
            	at jadx.core.codegen.ClassGen.addClassBody(ClassGen.java:256)
            	at jadx.core.codegen.ClassGen.addClassBody(ClassGen.java:241)
            	at jadx.core.codegen.ClassGen.addClassCode(ClassGen.java:132)
            	at jadx.core.codegen.ClassGen.makeClass(ClassGen.java:95)
            	at jadx.core.codegen.CodeGen.wrapCodeGen(CodeGen.java:45)
            	at jadx.core.codegen.CodeGen.generateJavaCode(CodeGen.java:34)
            	at jadx.core.codegen.CodeGen.generate(CodeGen.java:22)
            	at jadx.core.ProcessClass.process(ProcessClass.java:77)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            Caused by: java.lang.NullPointerException
            	at jadx.core.codegen.InsnGen.makeInlinedLambdaMethod(InsnGen.java:1010)
            	at jadx.core.codegen.InsnGen.makeInvokeLambda(InsnGen.java:924)
            	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:815)
            	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
            	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
            	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
            	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
            	at jadx.core.codegen.InsnGen.generateMethodArguments(InsnGen.java:1097)
            	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:872)
            	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
            	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
            	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
            	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
            	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:367)
            	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:302)
            	... 33 more
            */
        /*
            com.mojang.serialization.Codec<net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition$Operation> r0 = net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition.Operation.CODEC
            r1 = r4
            com.mojang.serialization.Codec r1 = r1.listOf()
            net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition$Operation[] r2 = net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition.Operation.values()
            com.mojang.serialization.Keyable r2 = net.minecraft.util.StringRepresentable.keys(r2)
            com.mojang.serialization.codecs.SimpleMapCodec r0 = com.mojang.serialization.Codec.simpleMap(r0, r1, r2)
            com.mojang.serialization.Codec r0 = r0.codec()
            com.mojang.serialization.Codec r1 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                return lambda$static$1(v0);
            }
            com.mojang.serialization.Codec r2 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                return lambda$static$3(v0);
            }
            com.mojang.serialization.Codec r0 = r0.comapFlatMap(r1, r2)
            r5 = r0
            r0 = r5
            com.mojang.serialization.Codec<net.minecraft.client.renderer.block.dispatch.multipart.KeyValueCondition> r1 = net.minecraft.client.renderer.block.dispatch.multipart.KeyValueCondition.CODEC
            com.mojang.serialization.Codec r0 = com.mojang.serialization.Codec.either(r0, r1)
            com.mojang.serialization.Codec r1 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                return lambda$static$4(v0);
            }
            com.mojang.serialization.Codec r2 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                return lambda$static$7(v0);
            }
            com.mojang.serialization.Codec r0 = r0.flatComapMap(r1, r2)
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.block.dispatch.multipart.Condition.lambda$static$0(com.mojang.serialization.Codec):com.mojang.serialization.Codec");
    });

    <O, S extends StateHolder<O, S>> Predicate<S> instantiate(StateDefinition<O, S> definition);
}
