package net.minecraft.client.renderer.state.level;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/CameraRenderState.class */
public class CameraRenderState {
    public float xRot;
    public float yRot;
    public boolean initialized;
    public boolean isPanoramicMode;
    public boolean isFrustumCaptured;
    public boolean isFirstPerson;
    public boolean smartCull;
    public float cameraEntityPartialTicks;
    public float hudFov;
    public float depthFar;
    public BlockPos blockPos = BlockPos.ZERO;
    public Vec3 pos = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    public Quaternionf orientation = new Quaternionf();
    public Frustum cullFrustum = new Frustum(new Matrix4f(), new Matrix4f());
    public FogType fogType = FogType.NONE;
    public FogData fogData = new FogData();
    public Matrix4f projectionMatrix = new Matrix4f();
    public Matrix4f viewRotationMatrix = new Matrix4f();
    public CameraEntityRenderState entityRenderState = new CameraEntityRenderState();
}
