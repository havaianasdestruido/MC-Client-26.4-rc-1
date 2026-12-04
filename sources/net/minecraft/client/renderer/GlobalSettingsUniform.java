package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import java.nio.ByteBuffer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.system.MemoryStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/GlobalSettingsUniform.class */
public class GlobalSettingsUniform implements AutoCloseable {
    public static final int UBO_SIZE = new Std140SizeCalculator().putIVec3().putFloat().putVec3().putFloat().putVec2().putInt().putInt().get();
    private final GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> {
        return "Global Settings UBO";
    }, 136, UBO_SIZE);

    public void update(final int width, final int height, final double glintAlpha, final long gameTime, final float worldPartialTicks, final int menuBlurRadius, final Vec3 cameraPos, final boolean useRgss) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            int cameraX = Mth.floor(cameraPos.x);
            int cameraY = Mth.floor(cameraPos.y);
            int cameraZ = Mth.floor(cameraPos.z);
            ByteBuffer data = Std140Builder.onStack(stack, UBO_SIZE).putIVec3(cameraX, cameraY, cameraZ).putFloat((float) glintAlpha).putVec3((float) (cameraX - cameraPos.x), (float) (cameraY - cameraPos.y), (float) (cameraZ - cameraPos.z)).putFloat((((float) (gameTime % 24000)) + worldPartialTicks) / 24000.0f).putVec2(width, height).putInt(menuBlurRadius).putInt(useRgss ? 1 : 0).get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(), data);
            if (stack != null) {
                stack.close();
            }
            RenderSystem.setGlobalSettingsUniform(this.buffer);
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.buffer.close();
    }
}
