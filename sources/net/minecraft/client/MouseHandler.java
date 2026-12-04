package net.minecraft.client;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.util.Mth;
import net.minecraft.util.SmoothDouble;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Vector2i;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.system.MemoryStack;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/MouseHandler.class */
public class MouseHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final long DOUBLE_CLICK_THRESHOLD_MS = 250;
    private static final double MOUSE_INPUT_SWITCH_DISTANCE = 7.0d;
    private final Minecraft minecraft;
    private double xpos;
    private double ypos;
    private LastClick lastClick;
    protected int lastClickButton;
    private double mousePressedTime;
    private double accumulatedDX;
    private double accumulatedDY;
    private double inputTypeAnchorX;
    private double inputTypeAnchorY;
    private boolean cursorHidden;
    private boolean mouseGrabbed;
    private MouseButtonInfo activeButton = null;
    private boolean ignoreFirstMove = true;
    private final SmoothDouble smoothTurnX = new SmoothDouble();
    private final SmoothDouble smoothTurnY = new SmoothDouble();
    private double lastHandleMovementTime = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    private final ScrollWheelHandler scrollWheelHandler = new ScrollWheelHandler();

    public MouseHandler(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void onButton(final long handle, final MouseButtonInfo rawButtonInfo, final int action) {
        Window window = this.minecraft.getWindow();
        if (handle == 0 || handle != window.handle()) {
            return;
        }
        this.minecraft.getFramerateLimitTracker().onInputReceived();
        if (this.minecraft.gui.screen() != null) {
            this.minecraft.setLastInputType(InputType.MOUSE);
        }
        boolean pressed = action == 1;
        if (pressed) {
            this.activeButton = rawButtonInfo;
            this.mousePressedTime = Blaze3D.getTime();
        } else if (this.activeButton != null) {
            this.activeButton = null;
        }
        if (this.minecraft.gui.overlay() == null) {
            if (pressed && this.minecraft.handleGlobalKeyPress(InputConstants.Type.MOUSE.getOrCreate(rawButtonInfo.button()), rawButtonInfo.hasControlDownWithQuirk())) {
                return;
            }
            if (this.minecraft.gui.screen() == null) {
                if (!this.mouseGrabbed && pressed) {
                    grabMouse();
                }
            } else {
                double xm = getScaledXPos(window);
                double ym = getScaledYPos(window);
                Screen screen = this.minecraft.gui.screen();
                MouseButtonEvent event = new MouseButtonEvent(xm, ym, rawButtonInfo);
                if (pressed) {
                    screen.afterMouseAction();
                    try {
                        long currentTime = Util.getMillis();
                        boolean doubleClick = this.lastClick != null && currentTime - this.lastClick.time() < 250 && this.lastClick.screen() == screen && this.lastClickButton == event.button();
                        if (screen.mouseClicked(event, doubleClick)) {
                            this.lastClick = new LastClick(currentTime, screen);
                            this.lastClickButton = rawButtonInfo.button();
                            return;
                        }
                    } catch (Throwable t) {
                        CrashReport report = CrashReport.forThrowable(t, "mouseClicked event handler");
                        CrashReportCategory mouseDetails = report.addCategory("Mouse");
                        fillMousePositionDetails(mouseDetails, window);
                        mouseDetails.setDetail("Button", Integer.valueOf(event.button()));
                        throw new ReportedException(report);
                    }
                } else {
                    try {
                        if (screen.mouseReleased(event)) {
                            return;
                        }
                    } catch (Throwable t2) {
                        CrashReport report2 = CrashReport.forThrowable(t2, "mouseReleased event handler");
                        CrashReportCategory mouseDetails2 = report2.addCategory("Mouse");
                        fillMousePositionDetails(mouseDetails2, window);
                        mouseDetails2.setDetail("Button", Integer.valueOf(event.button()));
                        throw new ReportedException(report2);
                    }
                }
            }
        }
        if (this.minecraft.gui.screen() == null && this.minecraft.gui.overlay() == null) {
            InputConstants.Key mouseKey = InputConstants.Type.MOUSE.getOrCreate(rawButtonInfo.button());
            KeyMapping.set(mouseKey, pressed);
            if (pressed) {
                KeyMapping.click(mouseKey);
            }
        }
    }

    public void fillMousePositionDetails(final CrashReportCategory category, final Window window) {
        category.setDetail("Mouse location", () -> {
            return String.format(Locale.ROOT, "Scaled: (%f, %f). Absolute: (%f, %f)", Double.valueOf(getScaledXPos(window, this.xpos)), Double.valueOf(getScaledYPos(window, this.ypos)), Double.valueOf(this.xpos), Double.valueOf(this.ypos));
        });
        category.setDetail("Screen size", () -> {
            return String.format(Locale.ROOT, "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d", Integer.valueOf(window.getGuiScaledWidth()), Integer.valueOf(window.getGuiScaledHeight()), Integer.valueOf(window.getWidth()), Integer.valueOf(window.getHeight()), Integer.valueOf(window.getGuiScale()));
        });
    }

    public void onScroll(final long handle, final double xoffset, final double yoffset) {
        if (handle != 0 && handle == this.minecraft.getWindow().handle()) {
            this.minecraft.setLastInputType(InputType.MOUSE);
            this.minecraft.getFramerateLimitTracker().onInputReceived();
            boolean discreteScroll = this.minecraft.options.discreteMouseScroll().get().booleanValue();
            double scrollSensitivity = this.minecraft.options.mouseWheelSensitivity().get().doubleValue();
            double scaledXOffset = (discreteScroll ? Math.signum(xoffset) : xoffset) * scrollSensitivity;
            double scaledYOffset = (discreteScroll ? Math.signum(yoffset) : yoffset) * scrollSensitivity;
            if (this.minecraft.gui.overlay() == null) {
                if (this.minecraft.gui.screen() != null) {
                    double xm = getScaledXPos(this.minecraft.getWindow());
                    double ym = getScaledYPos(this.minecraft.getWindow());
                    this.minecraft.gui.screen().mouseScrolled(xm, ym, scaledXOffset, scaledYOffset);
                    this.minecraft.gui.screen().afterMouseAction();
                } else if (this.minecraft.player != null) {
                    Vector2i wheelXY = this.scrollWheelHandler.onMouseScroll(scaledXOffset, scaledYOffset);
                    if (wheelXY.x == 0 && wheelXY.y == 0) {
                        return;
                    }
                    int wheel = wheelXY.y == 0 ? -wheelXY.x : wheelXY.y;
                    if (this.minecraft.player.isSpectator()) {
                        if (this.minecraft.gui.hud.getSpectatorGui().isMenuActive()) {
                            this.minecraft.gui.hud.getSpectatorGui().onMouseScrolled(-wheel);
                            return;
                        }
                        float speed = Math.clamp(this.minecraft.player.getAbilities().getFlyingSpeed() + (wheelXY.y * 0.005f), 0.0f, 0.2f);
                        this.minecraft.player.getAbilities().setFlyingSpeed(speed);
                        return;
                    }
                    Inventory inventory = this.minecraft.player.getInventory();
                    inventory.setSelectedSlot(ScrollWheelHandler.getNextScrollWheelSelection(wheel, inventory.getSelectedSlot(), Inventory.getSelectionSize()));
                }
            }
        }
    }

    public void onDrop(final List<String> rawPaths) {
        this.minecraft.getFramerateLimitTracker().onInputReceived();
        List<Path> files = new ArrayList<>(rawPaths.size());
        int failedCount = 0;
        for (String rawPath : rawPaths) {
            try {
                files.add(Paths.get(rawPath, new String[0]));
            } catch (InvalidPathException e) {
                failedCount++;
                LOGGER.error("Failed to parse path '{}'", rawPath, e);
            }
        }
        if (this.minecraft.gui.screen() != null) {
            this.minecraft.gui.screen().onFilesDrop(files);
        }
        if (failedCount > 0) {
            SystemToast.onFileDropFailure(this.minecraft, failedCount);
        }
    }

    public void onMove(final long handle, final double xpos, final double ypos, final double xrel, final double yrel) {
        if (handle == 0 || handle != this.minecraft.getWindow().handle()) {
            return;
        }
        if (this.ignoreFirstMove) {
            this.xpos = xpos;
            this.ypos = ypos;
            resetInputTypeAnchor();
            this.ignoreFirstMove = false;
            return;
        }
        if (this.minecraft.isWindowActive()) {
            if (this.mouseGrabbed) {
                this.accumulatedDX += xrel;
                this.accumulatedDY += yrel;
            } else {
                this.accumulatedDX += xpos - this.xpos;
                this.accumulatedDY += ypos - this.ypos;
            }
        }
        this.xpos = xpos;
        this.ypos = ypos;
        if (!this.mouseGrabbed && this.minecraft.gui.screen() != null && !this.minecraft.getLastInputType().isMouse() && hasMovedAwayFromInputTypeAnchor()) {
            this.minecraft.setLastInputType(InputType.MOUSE);
        }
    }

    private boolean hasMovedAwayFromInputTypeAnchor() {
        double dx = getScaledXPos(this.minecraft.getWindow(), this.xpos - this.inputTypeAnchorX);
        double dy = getScaledYPos(this.minecraft.getWindow(), this.ypos - this.inputTypeAnchorY);
        return Mth.lengthSquared(dx, dy) > Mth.square(7.0d);
    }

    public void resetInputTypeAnchor() {
        this.inputTypeAnchorX = this.xpos;
        this.inputTypeAnchorY = this.ypos;
    }

    public void onInputTypeChanged(final InputType inputType) {
        boolean hide = inputType.isKeyboard();
        if (hide == this.cursorHidden) {
            return;
        }
        this.cursorHidden = hide;
        if (hide) {
            SDLMouse.SDL_HideCursor();
            resetInputTypeAnchor();
            return;
        }
        SDLMouse.SDL_ShowCursor();
    }

    public void handleAccumulatedMovement() {
        double time = Blaze3D.getTime();
        double mousea = time - this.lastHandleMovementTime;
        this.lastHandleMovementTime = time;
        if (this.minecraft.isWindowActive()) {
            Screen screen = this.minecraft.gui.screen();
            boolean mouseMoved = (this.accumulatedDX == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && this.accumulatedDY == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) ? false : true;
            if (mouseMoved) {
                this.minecraft.getFramerateLimitTracker().onInputReceived();
            }
            if (screen != null && this.minecraft.gui.overlay() == null && mouseMoved) {
                Window window = this.minecraft.getWindow();
                double xm = getScaledXPos(window);
                double ym = getScaledYPos(window);
                try {
                    screen.mouseMoved(xm, ym);
                    if (this.activeButton != null && this.mousePressedTime > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        double dx = getScaledXPos(window, this.accumulatedDX);
                        double dy = getScaledYPos(window, this.accumulatedDY);
                        try {
                            screen.mouseDragged(new MouseButtonEvent(xm, ym, this.activeButton), dx, dy);
                        } catch (Throwable t) {
                            CrashReport report = CrashReport.forThrowable(t, "mouseDragged event handler");
                            CrashReportCategory mouseDetails = report.addCategory("Mouse");
                            fillMousePositionDetails(mouseDetails, window);
                            throw new ReportedException(report);
                        }
                    }
                    screen.afterMouseMove();
                } catch (Throwable t2) {
                    CrashReport report2 = CrashReport.forThrowable(t2, "mouseMoved event handler");
                    CrashReportCategory mouseDetails2 = report2.addCategory("Mouse");
                    fillMousePositionDetails(mouseDetails2, window);
                    throw new ReportedException(report2);
                }
            }
            if (isMouseGrabbed() && this.minecraft.player != null) {
                turnPlayer(mousea);
            }
        }
        this.accumulatedDX = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.accumulatedDY = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    public static double getScaledXPos(final Window window, final double x) {
        return (x * window.getGuiScaledWidth()) / window.getScreenWidth();
    }

    public double getScaledXPos(final Window window) {
        return getScaledXPos(window, this.xpos);
    }

    public static double getScaledYPos(final Window window, final double y) {
        return (y * window.getGuiScaledHeight()) / window.getScreenHeight();
    }

    public double getScaledYPos(final Window window) {
        return getScaledYPos(window, this.ypos);
    }

    private void turnPlayer(final double mousea) {
        double xo;
        double yo;
        double ss = (this.minecraft.options.sensitivity().get().doubleValue() * 0.6000000238418579d) + 0.20000000298023224d;
        double sensitivityMod = ss * ss * ss;
        double sens = sensitivityMod * 8.0d;
        if (this.minecraft.options.smoothCamera) {
            double dx = this.smoothTurnX.getNewDeltaValue(this.accumulatedDX * sens, mousea * sens);
            double dy = this.smoothTurnY.getNewDeltaValue(this.accumulatedDY * sens, mousea * sens);
            xo = dx;
            yo = dy;
        } else if (this.minecraft.options.getCameraType().isFirstPerson() && this.minecraft.player.isScoping()) {
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
            xo = this.accumulatedDX * sensitivityMod;
            yo = this.accumulatedDY * sensitivityMod;
        } else {
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
            xo = this.accumulatedDX * sens;
            yo = this.accumulatedDY * sens;
        }
        this.minecraft.getTutorial().onMouse(xo, yo);
        if (this.minecraft.player != null) {
            this.minecraft.player.turn(this.minecraft.options.invertMouseX().get().booleanValue() ? -xo : xo, this.minecraft.options.invertMouseY().get().booleanValue() ? -yo : yo);
        }
    }

    public void setIgnoreFirstMove() {
        this.ignoreFirstMove = true;
    }

    public void resyncMousePosition() {
        if (this.mouseGrabbed) {
            return;
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            FloatBuffer x = stack.mallocFloat(1);
            FloatBuffer y = stack.mallocFloat(1);
            if (this.minecraft.getWindow().isWayland()) {
                SDLMouse.SDL_GetMouseState(x, y);
            } else {
                IntBuffer windowX = stack.mallocInt(1);
                IntBuffer windowY = stack.mallocInt(1);
                SDLMouse.SDL_GetGlobalMouseState(x, y);
                if (SDLVideo.SDL_GetWindowPosition(this.minecraft.getWindow().handle(), windowX, windowY)) {
                    x.put(0, x.get(0) - windowX.get(0));
                    y.put(0, y.get(0) - windowY.get(0));
                } else {
                    SDLMouse.SDL_GetMouseState(x, y);
                }
            }
            this.xpos = x.get(0);
            this.ypos = y.get(0);
            if (stack != null) {
                stack.close();
            }
            resetInputTypeAnchor();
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

    public boolean isMouseGrabbed() {
        return this.mouseGrabbed;
    }

    public void refreshMouseState() {
        if (this.mouseGrabbed) {
            Window window = this.minecraft.getWindow();
            InputConstants.grabMouse(window, window.getScreenWidth() / 2.0d, window.getScreenHeight() / 2.0d);
        }
    }

    public void grabMouse() {
        if (!this.minecraft.isWindowActive() || this.mouseGrabbed) {
            return;
        }
        if (InputQuirks.RESTORE_KEY_STATE_AFTER_MOUSE_GRAB) {
            KeyMapping.setAll();
        }
        this.mouseGrabbed = true;
        this.xpos = this.minecraft.getWindow().getScreenWidth() / 2.0d;
        this.ypos = this.minecraft.getWindow().getScreenHeight() / 2.0d;
        InputConstants.grabMouse(this.minecraft.getWindow(), this.xpos, this.ypos);
        this.minecraft.gui.setScreen(null);
        this.minecraft.missTime = 10000;
        this.ignoreFirstMove = true;
    }

    public void releaseMouse() {
        if (!this.mouseGrabbed) {
            return;
        }
        this.mouseGrabbed = false;
        this.xpos = this.minecraft.getWindow().getScreenWidth() / 2.0d;
        this.ypos = this.minecraft.getWindow().getScreenHeight() / 2.0d;
        InputConstants.releaseMouse(this.minecraft.getWindow(), this.xpos, this.ypos);
        resetInputTypeAnchor();
    }

    public void cursorEntered() {
        this.ignoreFirstMove = true;
    }

    public void drawDebugMouseInfo(final Font font, final GuiGraphicsExtractor graphics) {
        Window window = this.minecraft.getWindow();
        double x = getScaledXPos(window);
        double y = getScaledYPos(window) - 8.0d;
        String text = String.format(Locale.ROOT, "%.0f,%.0f", Double.valueOf(x), Double.valueOf(y));
        graphics.text(font, text, (int) x, (int) y, -1);
    }

    /* loaded from: client (1).jar:net/minecraft/client/MouseHandler$LastClick.class */
    private static final class LastClick extends Record {
        private final long time;
        private final Screen screen;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.MouseHandler.LastClick.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.MouseHandler.LastClick.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.MouseHandler.LastClick.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.MouseHandler.LastClick.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.MouseHandler.LastClick.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.MouseHandler.LastClick.equals(java.lang.Object):boolean");
        }

        private LastClick(long time, Screen screen) {
            this.time = time;
            this.screen = screen;
        }

        public long time() {
            return this.time;
        }

        public Screen screen() {
            return this.screen;
        }
    }
}
