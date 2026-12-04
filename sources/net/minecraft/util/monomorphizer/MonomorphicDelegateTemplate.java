package net.minecraft.util.monomorphizer;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassBuilder;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassHierarchyResolver;
import java.lang.classfile.ClassModel;
import java.lang.classfile.ClassTransform;
import java.lang.classfile.CodeBuilder;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.MethodTransform;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeKind;
import java.lang.classfile.constantpool.ConstantDynamicEntry;
import java.lang.classfile.constantpool.ConstantPoolBuilder;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.DynamicConstantDesc;
import java.lang.constant.MethodTypeDesc;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.AccessFlag;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;

/* loaded from: client (1).jar:net/minecraft/util/monomorphizer/MonomorphicDelegateTemplate.class */
final class MonomorphicDelegateTemplate<Target> extends Record {
    private final byte[] classBytes;
    private static final MethodType CONSTRUCTOR_TYPE = MethodType.methodType(Void.TYPE);

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.toString():java.lang.String
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.toString():java.lang.String");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.hashCode():int
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.hashCode():int");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.equals(java.lang.Object):boolean
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.equals(java.lang.Object):boolean");
    }

    public byte[] classBytes() {
        return this.classBytes;
    }

    MonomorphicDelegateTemplate(byte[] classBytes) {
        this.classBytes = classBytes;
    }

    public static <Target> MonomorphicDelegateTemplate<Target> createTemplate(final Class<Target> targetClass) {
        validateTargetClass(targetClass);
        ClassModel targetClassModel = ClassFile.of().parse(loadClassBytes(targetClass));
        validateTargetClassModel(targetClassModel);
        byte[] transformedClassBytes = transformClassToDelegate(targetClassModel, targetClass.getClassLoader());
        if (SharedConstants.DEBUG_DUMP_RUNTIME_MONOMORPHIC_CLASSES) {
            try {
                Path path = Path.of("monomorphizer", new String[]{targetClass.getName() + ".class"});
                Files.createDirectories(path.getParent(), new FileAttribute[0]);
                Files.write(path, transformedClassBytes, new OpenOption[0]);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return new MonomorphicDelegateTemplate<>(transformedClassBytes);
    }

    private static void validateTargetClass(final Class<?> targetClass) {
        if (targetClass.isHidden()) {
            throw new IllegalArgumentException(String.valueOf(targetClass) + " may not be hidden");
        }
        if (!targetClass.isRecord()) {
            throw new IllegalArgumentException(String.valueOf(targetClass) + " must be a record");
        }
        Stream<Class<?>> innerClasses = Arrays.stream(targetClass.getNestMembers()).filter(nestMember -> {
            return targetClass.equals(nestMember.getEnclosingClass());
        });
        List<Class<?>> instanceInnerClasses = innerClasses.filter(innerClass -> {
            return (innerClass.getModifiers() & 8) == 0;
        }).toList();
        if (!instanceInnerClasses.isEmpty()) {
            throw new IllegalArgumentException(String.valueOf(targetClass) + " has non-static inner classes: " + String.valueOf(instanceInnerClasses));
        }
    }

    private static void validateTargetClassModel(final ClassModel model) {
        for (MethodModel method : model.methods()) {
            boolean hasSuperInvoke = hasAnyInstructionMatching(method, instruction -> {
                if (instruction instanceof InvokeInstruction) {
                    InvokeInstruction invoke = (InvokeInstruction) instruction;
                    if (invoke.opcode() == Opcode.INVOKESPECIAL && !invoke.method().name().equalsString("<init>")) {
                        return true;
                    }
                }
                return false;
            });
            if (hasSuperInvoke) {
                throw new IllegalArgumentException(model.thisClass().asInternalName() + " may not use super. calls");
            }
        }
    }

    private static boolean hasAnyInstructionMatching(final MethodModel method, final Predicate<Instruction> predicate) {
        return ((Boolean) method.code().map(code -> {
            return Boolean.valueOf(code.elementStream().anyMatch(element -> {
                if (element instanceof Instruction) {
                    Instruction instruction = (Instruction) element;
                    if (predicate.test(instruction)) {
                        return true;
                    }
                }
                return false;
            }));
        }).orElse(false)).booleanValue();
    }

    private static byte[] loadClassBytes(final Class<?> clazz) {
        String path = "/" + clazz.getName().replace('.', '/') + ".class";
        try {
            InputStream input = clazz.getResourceAsStream(path);
            if (input == null) {
                throw new IllegalArgumentException("Could not find resource for class " + String.valueOf(clazz) + " at " + path);
            }
            byte[] readAllBytes = input.readAllBytes();
            if (input != null) {
                input.close();
            }
            return readAllBytes;
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not load bytes for class " + String.valueOf(clazz) + " at " + path, e);
        }
    }

    private static byte[] transformClassToDelegate(final ClassModel targetClassModel, final ClassLoader targetClassLoader) {
        ClassDesc targetClassDesc = targetClassModel.thisClass().asSymbol();
        ClassDesc thisClassDesc = ClassDesc.of(targetClassDesc.packageName(), "$MonomorphicDelegate$" + targetClassDesc.displayName());
        ConstantPoolBuilder constantPool = ConstantPoolBuilder.of(targetClassModel);
        ConstantDynamicEntry targetInstanceCondy = constantPool.constantDynamicEntry(DynamicConstantDesc.ofNamed(ConstantDescs.BSM_CLASS_DATA, PalettedPermutations.DEFAULT_SEPARATOR, targetClassDesc, new ConstantDesc[0]));
        DelegateClassTransform transform = new DelegateClassTransform(thisClassDesc, targetClassDesc, targetInstanceCondy);
        ClassHierarchyResolver classHierarchyResolver = ClassHierarchyResolver.ofClassLoading(targetClassLoader);
        return ClassFile.of().withOptions(new ClassFile.Option[]{ClassFile.ClassHierarchyResolverOption.of(classHierarchyResolver)}).transformClass(targetClassModel, thisClassDesc, transform);
    }

    public GeneratedDelegate create(final MethodHandles.Lookup lookup, final Target target) {
        try {
            MethodHandles.Lookup newLookup = lookup.defineHiddenClassWithClassData(this.classBytes, target, true, new MethodHandles.Lookup.ClassOption[]{MethodHandles.Lookup.ClassOption.NESTMATE});
            return (GeneratedDelegate) newLookup.findConstructor(newLookup.lookupClass(), CONSTRUCTOR_TYPE).invoke();
        } catch (Throwable e) {
            throw new IllegalStateException("Failed to create monomorphic delegate for: " + String.valueOf(target), e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/monomorphizer/MonomorphicDelegateTemplate$DelegateClassTransform.class */
    public static final class DelegateClassTransform implements ClassTransform {
        private static final ClassDesc CD_GENERATED_DELEGATE = (ClassDesc) GeneratedDelegate.class.describeConstable().orElseThrow();
        private final ClassDesc thisClassDesc;
        private final ClassDesc targetClassDesc;
        private final ConstantDynamicEntry targetInstanceCondy;
        private final Set<DispatcherStub> usedDispatcherStubs = new HashSet();

        /*  JADX ERROR: Dependency scan failed at insn: 0x000D: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x000D: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.accept(java.lang.classfile.ClassBuilder, java.lang.classfile.ClassElement):void
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public void accept(java.lang.classfile.ClassBuilder r5, java.lang.classfile.ClassElement r6) {
            /*
                r4 = this;
                r0 = r6
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r7 = r0
                r0 = 0
                r8 = r0
                r0 = r7
                r1 = r8
                // decode failed: Can't encode constant CLASS as encoded value
                r6 = r1
                r1 = 0
                r2 = r4
                r3 = r7
                r2 = r2[r3]
                r1 = r1[r2]
                goto L57
                r2 = r5
                java.lang.constant.ClassDesc r3 = net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.CD_GENERATED_DELEGATE
                java.lang.classfile.ClassBuilder r2 = r2.withSuperclass(r3)
                goto L57
                goto L57
                r2 = r7
                java.lang.classfile.MethodModel r2 = (java.lang.classfile.MethodModel) r2
                r9 = r2
                r2 = r4
                r3 = r5
                r4 = r9
                r2.acceptMethod(r3, r4)
                goto L57
                r2 = r5
                r3 = r6
                java.lang.classfile.ClassFileBuilder r2 = r2.with(r3)
                return
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.accept(java.lang.classfile.ClassBuilder, java.lang.classfile.ClassElement):void");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x000D: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Dependency scan failed at insn: 0x0013: NEW_ARRAY r-1, r-1
            java.lang.ArrayIndexOutOfBoundsException: Index 51966 out of bounds for length 548
            	at jadx.plugins.input.java.data.ClassOffsets.getOffsetOfConstEntry(ClassOffsets.java:73)
            	at jadx.plugins.input.java.data.ConstPoolReader.jumpToData(ConstPoolReader.java:256)
            	at jadx.plugins.input.java.data.ConstPoolReader.getUtf8(ConstPoolReader.java:162)
            	at jadx.plugins.input.java.data.ConstPoolReader.getClass(ConstPoolReader.java:44)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsType(JavaInsnData.java:153)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:98)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x000D: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.transformCodeElement(java.lang.classfile.CodeBuilder, java.lang.classfile.CodeElement):void
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0013: NEW_ARRAY r1, r1, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.transformCodeElement(java.lang.classfile.CodeBuilder, java.lang.classfile.CodeElement):void
            java.lang.ArrayIndexOutOfBoundsException: Index 51966 out of bounds for length 548
            	at jadx.plugins.input.java.data.ClassOffsets.getOffsetOfConstEntry(ClassOffsets.java:73)
            	at jadx.plugins.input.java.data.ConstPoolReader.jumpToData(ConstPoolReader.java:256)
            	at jadx.plugins.input.java.data.ConstPoolReader.getUtf8(ConstPoolReader.java:162)
            	at jadx.plugins.input.java.data.ConstPoolReader.getClass(ConstPoolReader.java:44)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsType(JavaInsnData.java:153)
            	at jadx.core.dex.instructions.InsnDecoder.makeNewArray(InsnDecoder.java:516)
            	at jadx.core.dex.instructions.InsnDecoder.decode(InsnDecoder.java:469)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:53)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        private void transformCodeElement(java.lang.classfile.CodeBuilder r5, java.lang.classfile.CodeElement r6) {
            /*
                r4 = this;
                r0 = r6
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r7 = r0
                r0 = 0
                r8 = r0
                r0 = r7
                r1 = r8
                // decode failed: Can't encode constant CLASS as encoded value
                // decode failed: Index 51966 out of bounds for length 548
                r2 = 1
                r3 = r4
                r5 = r3
                int r1 = r1 >> r2
                if (r0 > r1) goto L2b
                if (r-2 > r-1) goto L2def
                double r-3 = (double) r-3
                r9 = r-3
                r-3 = r9
                int r-3 = r-3.slot()
                r-2 = r5
                int r-2 = r-2.receiverSlot()
                if (r-3 == r-2) goto L4c
                r-3 = 1
                r8 = r-3
                goto L6
                r-3 = r5
                r-2 = r4
                java.lang.classfile.constantpool.ConstantDynamicEntry r-2 = r-2.targetInstanceCondy
                java.lang.classfile.CodeBuilder r-3 = r-3.ldc(r-2)
                goto Ld6
                r-3 = r7
                java.lang.classfile.instruction.StoreInstruction r-3 = (java.lang.classfile.instruction.StoreInstruction) r-3
                r10 = r-3
                r-3 = r10
                int r-3 = r-3.slot()
                r-2 = r5
                int r-2 = r-2.receiverSlot()
                if (r-3 == r-2) goto L76
                r-3 = 2
                r8 = r-3
                goto L6
                java.lang.IllegalStateException r-3 = new java.lang.IllegalStateException
                r-2 = r-3
                r-1 = r10
                java.lang.String.valueOf(r-1)
                "Encountered store to receiver slot (how?): " + r-1
                r-2.<init>(r-1)
                throw r-3
                r0 = r7
                java.lang.classfile.instruction.InvokeInstruction r0 = (java.lang.classfile.instruction.InvokeInstruction) r0
                r11 = r0
                r0 = r11
                java.lang.classfile.constantpool.ClassEntry r0 = r0.owner()
                r1 = r4
                java.lang.constant.ClassDesc r1 = r1.targetClassDesc
                boolean r0 = r0.matches(r1)
                if (r0 != 0) goto La7
                r0 = 3
                r8 = r0
                goto L6
                r0 = r4
                r1 = r5
                r2 = r11
                r0.transformInvokeOnThisType(r1, r2)
                goto Ld6
                r0 = r7
                boolean r0 = r0 instanceof java.lang.classfile.instruction.LocalVariable
                if (r0 == 0) goto Lbb
                goto Ld6
                r0 = r7
                boolean r0 = r0 instanceof java.lang.classfile.instruction.LocalVariableType
                if (r0 == 0) goto Lc5
                goto Ld6
                r0 = 5
                r8 = r0
                goto L6
                r0 = r5
                r1 = r6
                java.lang.classfile.ClassFileBuilder r0 = r0.with(r1)
                goto Ld6
                return
                r-3 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.transformCodeElement(java.lang.classfile.CodeBuilder, java.lang.classfile.CodeElement):void");
        }

        public DelegateClassTransform(final ClassDesc thisClassDesc, final ClassDesc targetClassDesc, final ConstantDynamicEntry targetInstanceCondy) {
            this.thisClassDesc = thisClassDesc;
            this.targetClassDesc = targetClassDesc;
            this.targetInstanceCondy = targetInstanceCondy;
        }

        private void acceptMethod(final ClassBuilder builder, final MethodModel method) {
            String methodName = method.methodName().stringValue();
            MethodTypeDesc methodDesc = method.methodTypeSymbol();
            if (methodName.equals("<init>") || methodName.equals("<clinit>")) {
                return;
            }
            if (method.flags().has(AccessFlag.STATIC)) {
                builder.with(method);
            } else if (methodName.equals("equals") && methodDesc.parameterCount() == 1 && methodDesc.parameterType(0).equals(ConstantDescs.CD_Object)) {
            } else {
                if (methodName.equals("hashCode") && methodDesc.parameterCount() == 0) {
                    return;
                }
                if (methodName.equals("toString") && methodDesc.parameterCount() == 0) {
                    return;
                }
                builder.transformMethod(method, MethodTransform.transformingCode(this::transformCodeElement));
            }
        }

        private void transformInvokeOnThisType(final CodeBuilder code, final InvokeInstruction invoke) {
            String methodName = invoke.name().stringValue();
            MethodTypeDesc methodDesc = invoke.typeSymbol();
            if (invoke.opcode() == Opcode.INVOKESTATIC) {
                code.invokestatic(this.thisClassDesc, methodName, methodDesc);
            } else if (methodName.equals("<init>")) {
                code.with(invoke);
            } else {
                invokeDispatcher(code, methodName, methodDesc);
            }
        }

        private void invokeDispatcher(final CodeBuilder code, final String methodName, final MethodTypeDesc methodDesc) {
            DispatcherStub stub = new DispatcherStub(methodName, methodDesc);
            this.usedDispatcherStubs.add(stub);
            code.aload(code.receiverSlot());
            code.invokestatic(this.thisClassDesc, stub.dispatcherName(), stub.dispatcherDesc(this.targetClassDesc));
        }

        public void atEnd(final ClassBuilder builder) {
            for (DispatcherStub stub : this.usedDispatcherStubs) {
                buildDispatcher(builder, stub);
            }
            builder.withMethodBody("<init>", MethodTypeDesc.of(ConstantDescs.CD_void), AccessFlag.PUBLIC.mask(), code -> {
                code.aload(code.receiverSlot());
                code.ldc(this.targetInstanceCondy);
                code.invokespecial(CD_GENERATED_DELEGATE, "<init>", MethodTypeDesc.of(ConstantDescs.CD_void, new ClassDesc[]{ConstantDescs.CD_Object}));
                code.return_();
            });
        }

        private void buildDispatcher(final ClassBuilder builder, final DispatcherStub stub) {
            String targetName = stub.targetName();
            MethodTypeDesc targetDesc = stub.targetDesc();
            MethodTypeDesc dispatcherDesc = stub.dispatcherDesc(this.targetClassDesc);
            builder.withMethodBody(stub.dispatcherName(), dispatcherDesc, AccessFlag.PRIVATE.mask() | AccessFlag.STATIC.mask(), code -> {
                code.aload(code.parameterSlot(0));
                code.ldc(this.targetInstanceCondy);
                code.ifThenElse(Opcode.IF_ACMPEQ, ifCode -> {
                    ifCode.aload(ifCode.parameterSlot(dispatcherDesc.parameterCount() - 1));
                    ifCode.checkcast(this.thisClassDesc);
                    loadParameters(ifCode, 1, targetDesc);
                    ifCode.invoke(Opcode.INVOKEVIRTUAL, this.thisClassDesc, targetName, targetDesc, false);
                }, elseCode -> {
                    elseCode.aload(elseCode.parameterSlot(0));
                    loadParameters(elseCode, 1, targetDesc);
                    elseCode.invoke(Opcode.INVOKEVIRTUAL, this.targetClassDesc, targetName, targetDesc, false);
                });
                code.return_(asTypeKind(targetDesc.returnType()));
            });
        }

        private static void loadParameters(final CodeBuilder code, final int baseIndex, final MethodTypeDesc targetDesc) {
            for (int i = 0; i < targetDesc.parameterCount(); i++) {
                ClassDesc parameterDesc = targetDesc.parameterType(i);
                code.loadLocal(asTypeKind(parameterDesc), code.parameterSlot(i + baseIndex));
            }
        }

        private static TypeKind asTypeKind(final ClassDesc typeDesc) {
            if (typeDesc.isClassOrInterface() || typeDesc.isArray()) {
                return TypeKind.REFERENCE;
            }
            if (typeDesc == ConstantDescs.CD_boolean) {
                return TypeKind.BOOLEAN;
            }
            if (typeDesc == ConstantDescs.CD_byte) {
                return TypeKind.BYTE;
            }
            if (typeDesc == ConstantDescs.CD_char) {
                return TypeKind.CHAR;
            }
            if (typeDesc == ConstantDescs.CD_short) {
                return TypeKind.SHORT;
            }
            if (typeDesc == ConstantDescs.CD_int) {
                return TypeKind.INT;
            }
            if (typeDesc == ConstantDescs.CD_long) {
                return TypeKind.LONG;
            }
            if (typeDesc == ConstantDescs.CD_float) {
                return TypeKind.FLOAT;
            }
            if (typeDesc == ConstantDescs.CD_double) {
                return TypeKind.DOUBLE;
            }
            if (typeDesc == ConstantDescs.CD_void) {
                return TypeKind.VOID;
            }
            throw new UnsupportedOperationException("Unsupported type: " + String.valueOf(typeDesc));
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/util/monomorphizer/MonomorphicDelegateTemplate$DelegateClassTransform$DispatcherStub.class */
        public static final class DispatcherStub extends Record {
            private final String targetName;
            private final MethodTypeDesc targetDesc;

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.DispatcherStub.toString():java.lang.String
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.DispatcherStub.toString():java.lang.String");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.DispatcherStub.hashCode():int
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.DispatcherStub.hashCode():int");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.DispatcherStub.equals(java.lang.Object):boolean
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.monomorphizer.MonomorphicDelegateTemplate.DelegateClassTransform.DispatcherStub.equals(java.lang.Object):boolean");
            }

            private DispatcherStub(String targetName, MethodTypeDesc targetDesc) {
                this.targetName = targetName;
                this.targetDesc = targetDesc;
            }

            public String targetName() {
                return this.targetName;
            }

            public MethodTypeDesc targetDesc() {
                return this.targetDesc;
            }

            public String dispatcherName() {
                return "dispatcher$" + this.targetName;
            }

            public MethodTypeDesc dispatcherDesc(final ClassDesc targetClassDesc) {
                return this.targetDesc.insertParameterTypes(this.targetDesc.parameterCount(), new ClassDesc[]{ConstantDescs.CD_Object}).insertParameterTypes(0, new ClassDesc[]{targetClassDesc});
            }
        }
    }
}
