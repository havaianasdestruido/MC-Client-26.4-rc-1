package net.minecraft.client.player;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.MinecartCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.TestBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.TestInstanceBlockEditScreen;
import net.minecraft.client.gui.screens.options.HasGamemasterPermissionReaction;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.client.resources.sounds.AmbientSoundHandler;
import net.minecraft.client.resources.sounds.BiomeAmbientSoundsHandler;
import net.minecraft.client.resources.sounds.BubbleColumnAmbientSoundHandler;
import net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance;
import net.minecraft.client.resources.sounds.RidingEntitySoundInstance;
import net.minecraft.client.resources.sounds.RidingMinecartSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.UnderLiquidAmbientSoundInstance;
import net.minecraft.client.resources.sounds.UnderwaterAmbientSoundHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.TickThrottler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/player/LocalPlayer.class */
public class LocalPlayer extends AbstractClientPlayer {
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final int POSITION_REMINDER_INTERVAL = 20;
    private static final int WATER_VISION_MAX_TIME = 600;
    private static final int WATER_VISION_QUICK_TIME = 100;
    private static final float WATER_VISION_QUICK_PERCENT = 0.6f;
    private static final double SUFFOCATING_COLLISION_CHECK_SCALE = 0.35d;
    private static final double MINOR_COLLISION_ANGLE_THRESHOLD_RADIAN = 0.13962633907794952d;
    private static final float PORTAL_SPINNING_SPEED = 20.0f;
    private static final float NAUSEA_SPINNING_SPEED = 7.0f;
    public final ClientPacketListener connection;
    private final StatsCounter stats;
    private final ClientRecipeBook recipeBook;
    private final TickThrottler dropSpamThrottler;
    private final List<AmbientSoundHandler> ambientSoundHandlers;
    private PermissionSet permissions;
    private ChatAbilities chatAbilities;
    private double xLast;
    private double yLast;
    private double zLast;
    private float yRotLast;
    private float xRotLast;
    private boolean lastOnGround;
    private boolean lastHorizontalCollision;
    private boolean crouching;
    private boolean wasSprinting;
    private int positionReminder;
    private boolean flashOnSetHealth;
    public ClientInput input;
    private Input lastSentInput;
    protected final Minecraft minecraft;
    protected int sprintTriggerTime;
    private static final int EXPERIENCE_DISPLAY_UNREADY_TO_SET = Integer.MIN_VALUE;
    private static final int EXPERIENCE_DISPLAY_READY_TO_SET = -2147483647;
    public int experienceDisplayStartTick;
    public float yBob;
    public float xBob;
    public float yBobO;
    public float xBobO;
    private int jumpRidingTicks;
    private float jumpRidingScale;
    public float portalEffectIntensity;
    public float oPortalEffectIntensity;
    private float spinningEffectTime;
    private float spinningEffectSpeed;
    private final ItemActivation itemActivation;
    private final FirstPersonHandsAndItems firstPersonHandsAndItems;
    private boolean startedUsingItem;
    private InteractionHand usingItemHand;
    private boolean handsBusy;
    private boolean autoJumpEnabled;
    private int autoJumpTime;
    private boolean wasFallFlying;
    private int waterVisionTime;
    private boolean showDeathScreen;
    private boolean doLimitedCrafting;
    private int ridingSoundId;

    public LocalPlayer(final Minecraft minecraft, final ClientLevel level, final ClientPacketListener connection, final StatsCounter stats, final ClientRecipeBook recipeBook, final Input lastSentInput, final boolean wasSprinting, final ChatAbilities chatAbilities, final ItemActivation itemActivation) {
        super(level, connection.getLocalGameProfile());
        this.dropSpamThrottler = new TickThrottler(20, 1280);
        this.ambientSoundHandlers = new ArrayList();
        this.permissions = PermissionSet.NO_PERMISSIONS;
        this.input = new ClientInput();
        this.experienceDisplayStartTick = Integer.MIN_VALUE;
        this.firstPersonHandsAndItems = new FirstPersonHandsAndItems();
        this.autoJumpEnabled = true;
        this.showDeathScreen = true;
        this.doLimitedCrafting = false;
        this.minecraft = minecraft;
        this.connection = connection;
        this.stats = stats;
        this.recipeBook = recipeBook;
        this.lastSentInput = lastSentInput;
        this.wasSprinting = wasSprinting;
        this.ambientSoundHandlers.add(new UnderwaterAmbientSoundHandler(this, minecraft.getSoundManager()));
        this.ambientSoundHandlers.add(new BubbleColumnAmbientSoundHandler(this));
        this.ambientSoundHandlers.add(new BiomeAmbientSoundsHandler(this, minecraft.getSoundManager()));
        this.chatAbilities = chatAbilities;
        this.itemActivation = itemActivation;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void heal(final float heal) {
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean startRiding(final Entity entity, final boolean force, final boolean sendEventAndTriggers) {
        if (!super.startRiding(entity, force, sendEventAndTriggers)) {
            return false;
        }
        int ridingSoundId = this.ridingSoundId + 1;
        this.ridingSoundId = ridingSoundId;
        if (entity instanceof AbstractMinecart) {
            AbstractMinecart minecart = (AbstractMinecart) entity;
            this.minecraft.getSoundManager().play(new RidingMinecartSoundInstance(this, ridingSoundId, minecart, true, SoundEvents.MINECART_INSIDE_UNDERWATER, 0.0f, 0.75f, 1.0f));
            this.minecraft.getSoundManager().play(new RidingMinecartSoundInstance(this, ridingSoundId, minecart, false, SoundEvents.MINECART_INSIDE, 0.0f, 0.75f, 1.0f));
            return true;
        } else if (entity instanceof HappyGhast) {
            HappyGhast happyGhast = (HappyGhast) entity;
            this.minecraft.getSoundManager().play(new RidingEntitySoundInstance(this, ridingSoundId, happyGhast, false, SoundEvents.HAPPY_GHAST_RIDING, happyGhast.getSoundSource(), 0.0f, 1.0f, 5.0f));
            return true;
        } else if (entity instanceof AbstractNautilus) {
            AbstractNautilus nautilus = (AbstractNautilus) entity;
            this.minecraft.getSoundManager().play(new RidingEntitySoundInstance(this, ridingSoundId, nautilus, true, nautilus.getRidingSound(), nautilus.getSoundSource(), 0.0f, 1.0f, 5.0f));
            return true;
        } else {
            return true;
        }
    }

    public int getRidingSoundId() {
        return this.ridingSoundId;
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.Entity
    public void removeVehicle() {
        super.removeVehicle();
        this.handsBusy = false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public float getViewYRot(final float a) {
        return getYRot(a);
    }

    @Override // net.minecraft.client.player.AbstractClientPlayer, net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        if (!this.connection.hasClientLoaded()) {
            return;
        }
        this.dropSpamThrottler.tick();
        super.tick();
        this.firstPersonHandsAndItems.tick(this);
        for (AmbientSoundHandler soundHandler : this.ambientSoundHandlers) {
            soundHandler.tick();
        }
    }

    public void displayItemActivation(final ItemStack itemStack) {
        this.itemActivation.activate(itemStack, this.random);
    }

    public void resetItemActivation() {
        this.itemActivation.reset();
    }

    public ItemActivation itemActivation() {
        return this.itemActivation;
    }

    public void itemUsed(final InteractionHand hand) {
        this.firstPersonHandsAndItems.itemUsed(hand);
    }

    public FirstPersonHandsAndItems firstPersonHandsAndItems() {
        return this.firstPersonHandsAndItems;
    }

    public void sendChanges() {
        if (!this.connection.hasClientLoaded()) {
            return;
        }
        if (!this.lastSentInput.equals(this.input.keyPresses)) {
            this.connection.send(new ServerboundPlayerInputPacket(this.input.keyPresses));
            this.lastSentInput = this.input.keyPresses;
        }
        if (isPassenger()) {
            this.connection.send(new ServerboundMovePlayerPacket.Rot(getYRot(), getXRot(), onGround(), this.horizontalCollision));
            Entity vehicle = getRootVehicle();
            if (vehicle != this && vehicle.isLocalInstanceAuthoritative()) {
                this.connection.send(ServerboundMoveVehiclePacket.fromEntity(vehicle));
                sendIsSprintingIfNeeded();
                return;
            }
            return;
        }
        sendPosition();
    }

    public float getCurrentMood() {
        for (AmbientSoundHandler ambientSoundHandler : this.ambientSoundHandlers) {
            if (ambientSoundHandler instanceof BiomeAmbientSoundsHandler) {
                BiomeAmbientSoundsHandler biomeAmbientSoundsHandler = (BiomeAmbientSoundsHandler) ambientSoundHandler;
                return biomeAmbientSoundsHandler.getMoodiness();
            }
        }
        return 0.0f;
    }

    private void sendPosition() {
        sendIsSprintingIfNeeded();
        if (isControlledCamera()) {
            double deltaX = getX() - this.xLast;
            double deltaY = getY() - this.yLast;
            double deltaZ = getZ() - this.zLast;
            double deltaYRot = getYRot() - this.yRotLast;
            double deltaXRot = getXRot() - this.xRotLast;
            this.positionReminder++;
            boolean move = Mth.lengthSquared(deltaX, deltaY, deltaZ) > Mth.square(2.0E-4d) || this.positionReminder >= 20;
            boolean rot = (deltaYRot == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && deltaXRot == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) ? false : true;
            if (move && rot) {
                this.connection.send(new ServerboundMovePlayerPacket.PosRot(position(), getYRot(), getXRot(), onGround(), this.horizontalCollision));
            } else if (move) {
                this.connection.send(new ServerboundMovePlayerPacket.Pos(position(), onGround(), this.horizontalCollision));
            } else if (rot) {
                this.connection.send(new ServerboundMovePlayerPacket.Rot(getYRot(), getXRot(), onGround(), this.horizontalCollision));
            } else if (this.lastOnGround != onGround() || this.lastHorizontalCollision != this.horizontalCollision) {
                this.connection.send(new ServerboundMovePlayerPacket.StatusOnly(onGround(), this.horizontalCollision));
            }
            if (move) {
                this.xLast = getX();
                this.yLast = getY();
                this.zLast = getZ();
                this.positionReminder = 0;
            }
            if (rot) {
                this.yRotLast = getYRot();
                this.xRotLast = getXRot();
            }
            this.lastOnGround = onGround();
            this.lastHorizontalCollision = this.horizontalCollision;
            this.autoJumpEnabled = this.minecraft.options.autoJump().get().booleanValue();
        }
    }

    private void sendIsSprintingIfNeeded() {
        boolean isSprinting = isSprinting();
        if (isSprinting != this.wasSprinting) {
            ServerboundPlayerCommandPacket.Action action = isSprinting ? ServerboundPlayerCommandPacket.Action.START_SPRINTING : ServerboundPlayerCommandPacket.Action.STOP_SPRINTING;
            this.connection.send(new ServerboundPlayerCommandPacket(this, action));
            this.wasSprinting = isSprinting;
        }
    }

    public void respawn() {
        this.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
        KeyMapping.resetToggleKeys();
    }

    @Override // net.minecraft.world.entity.player.Player
    public void closeContainer() {
        this.connection.send(new ServerboundContainerClosePacket(this.containerMenu.containerId));
        clientSideCloseContainer();
    }

    public void clientSideCloseContainer() {
        super.closeContainer();
        this.minecraft.gui.setScreen(null);
    }

    public void hurtTo(final float newHealth) {
        if (this.flashOnSetHealth) {
            float dmg = getHealth() - newHealth;
            if (dmg <= 0.0f) {
                setHealth(newHealth);
                if (dmg < 0.0f) {
                    this.damageCooldownTime = 10;
                    return;
                }
                return;
            }
            this.lastHurt = dmg;
            this.damageCooldownTime = 20;
            setHealth(newHealth);
            this.hurtDuration = 10;
            this.hurtTime = this.hurtDuration;
            return;
        }
        setHealth(newHealth);
        this.flashOnSetHealth = true;
    }

    @Override // net.minecraft.world.entity.player.Player
    public void onUpdateAbilities() {
        this.connection.send(new ServerboundPlayerAbilitiesPacket(getAbilities()));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void setReducedDebugInfo(final boolean reducedDebugInfo) {
        super.setReducedDebugInfo(reducedDebugInfo);
        this.minecraft.debugEntries.rebuildCurrentList();
    }

    @Override // net.minecraft.world.entity.player.Player
    public boolean isLocalPlayer() {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isSuppressingSlidingDownLadder() {
        return !getAbilities().flying && super.isSuppressingSlidingDownLadder();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canSpawnSprintParticle() {
        return !getAbilities().flying && super.canSpawnSprintParticle();
    }

    protected void sendRidingJump() {
        this.connection.send(new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.START_RIDING_JUMP, Mth.floor(getJumpRidingScale() * 100.0f)));
    }

    public void sendOpenInventory() {
        this.connection.send(new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.OPEN_INVENTORY));
    }

    public StatsCounter getStats() {
        return this.stats;
    }

    public ClientRecipeBook getRecipeBook() {
        return this.recipeBook;
    }

    public void removeRecipeHighlight(final RecipeDisplayId recipe) {
        if (this.recipeBook.willHighlight(recipe)) {
            this.recipeBook.removeHighlight(recipe);
            this.connection.send(new ServerboundRecipeBookSeenRecipePacket(recipe));
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    public PermissionSet permissions() {
        return this.permissions;
    }

    public void setPermissions(final PermissionSet newPermissions) {
        boolean previousGamemasterPermission = this.permissions.hasPermission(Permissions.COMMANDS_GAMEMASTER);
        boolean newGamemasterPermission = newPermissions.hasPermission(Permissions.COMMANDS_GAMEMASTER);
        this.permissions = newPermissions;
        if (previousGamemasterPermission != newGamemasterPermission) {
            Screen screen = this.minecraft.gui.screen();
            if (screen instanceof HasGamemasterPermissionReaction) {
                HasGamemasterPermissionReaction screen2 = (HasGamemasterPermissionReaction) screen;
                screen2.onGamemasterPermissionChanged(newGamemasterPermission);
            }
        }
    }

    public ChatAbilities chatAbilities() {
        return this.chatAbilities;
    }

    public void refreshChatAbilities() {
        this.chatAbilities = this.minecraft.computeChatAbilities();
        this.minecraft.gui.hud.getChat().setVisibleMessageFilter(this.chatAbilities.visibleMessagesFilter());
    }

    @Override // net.minecraft.world.entity.player.Player
    public void sendSystemMessage(final Component message) {
        this.minecraft.gui.chatListener().handleSystemMessage(message, true);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void sendOverlayMessage(final Component message) {
        this.minecraft.gui.chatListener().handleOverlay(message);
    }

    private void moveTowardsClosestSpace(final double x, final double z) {
        BlockPos pos = BlockPos.containing(x, getY(), z);
        if (!suffocatesAt(pos)) {
            return;
        }
        double xd = x - pos.getX();
        double zd = z - pos.getZ();
        Direction dir = null;
        double closest = Double.MAX_VALUE;
        Direction[] directions = {Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH};
        for (Direction direction : directions) {
            double axisDistance = direction.getAxis().choose(xd, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zd);
            double distanceToEdge = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0d - axisDistance : axisDistance;
            if (distanceToEdge < closest && !suffocatesAt(pos.relative(direction))) {
                closest = distanceToEdge;
                dir = direction;
            }
        }
        if (dir != null) {
            Vec3 oldMovement = getDeltaMovement();
            if (dir.getAxis() == Direction.Axis.X) {
                setDeltaMovement(0.1d * dir.getStepX(), oldMovement.y, oldMovement.z);
            } else {
                setDeltaMovement(oldMovement.x, oldMovement.y, 0.1d * dir.getStepZ());
            }
        }
    }

    private boolean suffocatesAt(final BlockPos pos) {
        AABB boundingBox = getBoundingBox();
        AABB testArea = new AABB(pos.getX(), boundingBox.minY, pos.getZ(), pos.getX() + 1.0d, boundingBox.maxY, pos.getZ() + 1.0d).deflate(1.0E-7d);
        return level().collidesWithSuffocatingBlock(this, testArea);
    }

    public void setExperienceValues(final float experienceProgress, final int totalExp, final int experienceLevel) {
        if (experienceProgress != this.experienceProgress) {
            setExperienceDisplayStartTickToTickCount();
        }
        this.experienceProgress = experienceProgress;
        this.totalExperience = totalExp;
        this.experienceLevel = experienceLevel;
    }

    private void setExperienceDisplayStartTickToTickCount() {
        if (this.experienceDisplayStartTick == Integer.MIN_VALUE) {
            this.experienceDisplayStartTick = EXPERIENCE_DISPLAY_READY_TO_SET;
        } else {
            this.experienceDisplayStartTick = this.tickCount;
        }
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        switch (id) {
            case 24:
                setPermissions(PermissionSet.NO_PERMISSIONS);
                return;
            case 25:
                setPermissions(LevelBasedPermissionSet.MODERATOR);
                return;
            case 26:
                setPermissions(LevelBasedPermissionSet.GAMEMASTER);
                return;
            case 27:
                setPermissions(LevelBasedPermissionSet.ADMIN);
                return;
            case 28:
                setPermissions(LevelBasedPermissionSet.OWNER);
                return;
            default:
                super.handleEntityEvent(id);
                return;
        }
    }

    public void setShowDeathScreen(final boolean show) {
        this.showDeathScreen = show;
    }

    public boolean shouldShowDeathScreen() {
        return this.showDeathScreen;
    }

    public void setDoLimitedCrafting(final boolean value) {
        this.doLimitedCrafting = value;
    }

    public boolean getDoLimitedCrafting() {
        return this.doLimitedCrafting;
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.Entity
    public void playSound(final SoundEvent sound, final float volume, final float pitch) {
        level().playLocalSound(getX(), getY(), getZ(), sound, getSoundSource(), volume, pitch, false);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void startUsingItem(final InteractionHand hand) {
        ItemStack itemStack = getItemInHand(hand);
        if (itemStack.isEmpty() || isUsingItem()) {
            return;
        }
        super.startUsingItem(hand);
        this.startedUsingItem = true;
        this.usingItemHand = hand;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isUsingItem() {
        return this.startedUsingItem;
    }

    private boolean isSlowDueToUsingItem() {
        return isUsingItem() && !((UseEffects) this.useItem.getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).canSprint();
    }

    private float itemUseSpeedMultiplier() {
        return ((UseEffects) this.useItem.getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).speedMultiplier();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void stopUsingItem() {
        super.stopUsingItem();
        this.startedUsingItem = false;
    }

    @Override // net.minecraft.world.entity.player.Player
    public void cancelUsingItem() {
        super.cancelUsingItem();
        this.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.CANCEL_USE_ITEM, BlockPos.ZERO, Direction.DOWN));
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public InteractionHand getUsedItemHand() {
        return (InteractionHand) Objects.requireNonNullElse(this.usingItemHand, InteractionHand.MAIN_HAND);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_LIVING_ENTITY_FLAGS.equals(accessor)) {
            boolean serverUsingItem = (((Byte) this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue() & 1) > 0;
            InteractionHand serverUsingHand = (((Byte) this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue() & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (serverUsingItem && !this.startedUsingItem) {
                startUsingItem(serverUsingHand);
            } else if (!serverUsingItem && this.startedUsingItem) {
                stopUsingItem();
            }
        }
        if (DATA_SHARED_FLAGS_ID.equals(accessor) && isFallFlying() && !this.wasFallFlying) {
            this.minecraft.getSoundManager().play(new ElytraOnPlayerSoundInstance(this));
        }
    }

    public PlayerRideableJumping jumpableVehicle() {
        Entity controlledVehicle = getControlledVehicle();
        if (controlledVehicle instanceof PlayerRideableJumping) {
            PlayerRideableJumping playerRideableJumping = (PlayerRideableJumping) controlledVehicle;
            if (playerRideableJumping.canJump()) {
                return playerRideableJumping;
            }
        }
        return null;
    }

    public float getJumpRidingScale() {
        return this.jumpRidingScale;
    }

    @Override // net.minecraft.world.entity.player.Player
    public boolean isTextFilteringEnabled() {
        return this.minecraft.isTextFilteringEnabled();
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openTextEdit(final SignBlockEntity sign, final SignTextSlot slot) {
        if (sign instanceof HangingSignBlockEntity) {
            HangingSignBlockEntity hangingSign = (HangingSignBlockEntity) sign;
            this.minecraft.gui.setScreen(new HangingSignEditScreen(hangingSign, slot, this.minecraft.isTextFilteringEnabled()));
            return;
        }
        this.minecraft.gui.setScreen(new SignEditScreen(sign, slot, this.minecraft.isTextFilteringEnabled()));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openMinecartCommandBlock(final MinecartCommandBlock commandBlock) {
        this.minecraft.gui.setScreen(new MinecartCommandBlockEditScreen(commandBlock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openCommandBlock(final CommandBlockEntity commandBlock) {
        this.minecraft.gui.setScreen(new CommandBlockEditScreen(commandBlock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openStructureBlock(final StructureBlockEntity structureBlock) {
        this.minecraft.gui.setScreen(new StructureBlockEditScreen(structureBlock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openTestBlock(final TestBlockEntity testBlock) {
        this.minecraft.gui.setScreen(new TestBlockEditScreen(testBlock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openTestInstanceBlock(final TestInstanceBlockEntity testInstanceBlock) {
        this.minecraft.gui.setScreen(new TestInstanceBlockEditScreen(testInstanceBlock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openJigsawBlock(final JigsawBlockEntity jigsawBlock) {
        this.minecraft.gui.setScreen(new JigsawBlockEditScreen(jigsawBlock));
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openDialog(final Holder<Dialog> dialog) {
        this.connection.showDialog(dialog, this.minecraft.gui.screen());
    }

    @Override // net.minecraft.world.entity.player.Player
    public void openItemGui(final ItemStack itemStack, final InteractionHand hand) {
        WritableBookContent content = (WritableBookContent) itemStack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (content != null) {
            this.minecraft.gui.setScreen(new BookEditScreen(this, itemStack, hand, content));
        }
    }

    @Override // net.minecraft.world.entity.player.Player
    public void crit(final Entity entity) {
        this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.CRIT);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void magicCrit(final Entity entity) {
        this.minecraft.particleEngine.createTrackingEmitter(entity, ParticleTypes.ENCHANTED_HIT);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isShiftKeyDown() {
        return this.input.keyPresses.shift();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isCrouching() {
        return this.crouching;
    }

    public boolean isMovingSlowly() {
        return isCrouching() || isVisuallyCrawling();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void applyInput() {
        if (isControlledCamera()) {
            Vec2 modifiedInput = modifyInput(this.input.getMoveVector());
            this.xxa = modifiedInput.x;
            this.zza = modifiedInput.y;
            this.jumping = this.input.keyPresses.jump();
            this.yBobO = this.yBob;
            this.xBobO = this.xBob;
            this.xBob += (getXRot() - this.xBob) * 0.5f;
            this.yBob += (getYRot() - this.yBob) * 0.5f;
            return;
        }
        super.applyInput();
    }

    private Vec2 modifyInput(final Vec2 input) {
        if (input.lengthSquared() == 0.0f) {
            return input;
        }
        Vec2 newInput = input.scale(0.98f);
        if (isUsingItem() && !isPassenger()) {
            newInput = newInput.scale(itemUseSpeedMultiplier());
        }
        if (isMovingSlowly()) {
            float sneakingMovementFactor = (float) getAttributeValue(Attributes.SNEAKING_SPEED);
            newInput = newInput.scale(sneakingMovementFactor);
        }
        return modifyInputSpeedForSquareMovement(newInput);
    }

    private static Vec2 modifyInputSpeedForSquareMovement(final Vec2 input) {
        float length = input.length();
        if (length <= 0.0f) {
            return input;
        }
        Vec2 direction = input.scale(1.0f / length);
        float distanceToUnitSquare = distanceToUnitSquare(direction);
        float modifiedLength = Math.min(length * distanceToUnitSquare, 1.0f);
        return direction.scale(modifiedLength);
    }

    private static float distanceToUnitSquare(final Vec2 direction) {
        float directionX = Math.abs(direction.x);
        float directionY = Math.abs(direction.y);
        float tan = directionY > directionX ? directionX / directionY : directionY / directionX;
        return Mth.sqrt(1.0f + Mth.square(tan));
    }

    protected boolean isControlledCamera() {
        return this.minecraft.getCameraEntity() == this;
    }

    public void resetPos() {
        setPose(Pose.STANDING);
        if (level() != null) {
            double y = getY();
            while (true) {
                double testY = y;
                if (testY <= level().getMinY() || testY > level().getMaxY()) {
                    break;
                }
                setPos(getX(), testY, getZ());
                if (level().noCollision(this)) {
                    break;
                }
                y = testY + 1.0d;
            }
            setDeltaMovement(Vec3.ZERO);
            setXRot(0.0f);
        }
        setHealth(getMaxHealth());
        this.deathTime = 0;
    }

    @Override // net.minecraft.client.player.AbstractClientPlayer, net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (this.sprintTriggerTime > 0) {
            this.sprintTriggerTime--;
        }
        if (!(this.minecraft.gui.screen() instanceof LevelLoadingScreen)) {
            handlePortalTransitionEffect(getActivePortalLocalTransition() == Portal.Transition.CONFUSION);
            processPortalCooldown();
        }
        tickSpinningEffect();
        boolean wasJumping = this.input.keyPresses.jump();
        boolean wasShiftKeyDown = this.input.keyPresses.shift();
        boolean hasForwardImpulse = this.input.hasForwardImpulse();
        Abilities abilities = getAbilities();
        this.crouching = (abilities.flying || isSwimming() || isPassenger() || !canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING) || (!isShiftKeyDown() && (isSleeping() || canPlayerFitWithinBlocksAndEntitiesWhen(Pose.STANDING)))) ? false : true;
        this.input.tick();
        this.minecraft.getTutorial().onInput(this.input);
        boolean wasAutoJump = false;
        if (this.autoJumpTime > 0) {
            this.autoJumpTime--;
            wasAutoJump = true;
            this.input.makeJump();
        }
        if (!this.noPhysics && !isPassenger()) {
            moveTowardsClosestSpace(getX() - (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE), getZ() + (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE));
            moveTowardsClosestSpace(getX() - (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE), getZ() - (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE));
            moveTowardsClosestSpace(getX() + (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE), getZ() - (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE));
            moveTowardsClosestSpace(getX() + (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE), getZ() + (getBbWidth() * SUFFOCATING_COLLISION_CHECK_SCALE));
        }
        if (wasShiftKeyDown || ((isSlowDueToUsingItem() && !isPassenger()) || this.input.keyPresses.backward())) {
            this.sprintTriggerTime = 0;
        }
        if (canStartSprinting()) {
            if (!hasForwardImpulse) {
                if (this.sprintTriggerTime > 0) {
                    setSprinting(true);
                } else {
                    this.sprintTriggerTime = this.minecraft.options.sprintWindow().get().intValue();
                }
            }
            if (this.input.keyPresses.sprint()) {
                setSprinting(true);
            }
        }
        if (isSprinting()) {
            if (isSwimming()) {
                if (shouldStopSwimSprinting()) {
                    setSprinting(false);
                }
            } else if (shouldStopRunSprinting()) {
                setSprinting(false);
            }
        }
        boolean justToggledCreativeFlight = false;
        if (abilities.mayfly) {
            if (this.minecraft.gameMode.isSpectator()) {
                if (!abilities.flying) {
                    abilities.flying = true;
                    justToggledCreativeFlight = true;
                    onUpdateAbilities();
                }
            } else if (!wasJumping && this.input.keyPresses.jump() && !wasAutoJump) {
                if (this.jumpTriggerTime == 0) {
                    this.jumpTriggerTime = 7;
                } else if (!isSwimming() && (getVehicle() == null || jumpableVehicle() != null)) {
                    abilities.flying = !abilities.flying;
                    if (abilities.flying && onGround()) {
                        jumpFromGround();
                    }
                    justToggledCreativeFlight = true;
                    onUpdateAbilities();
                    this.jumpTriggerTime = 0;
                }
            }
        }
        if (this.input.keyPresses.jump() && !justToggledCreativeFlight && !wasJumping && !onClimbable() && tryToStartFallFlying()) {
            this.connection.send(new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        }
        this.wasFallFlying = isFallFlying();
        if (isInWater() && this.input.keyPresses.shift() && isAffectedByFluids()) {
            goDownInWater();
        }
        if (isEyeInFluid(FluidTags.WATER)) {
            int speed = isSpectator() ? 10 : 1;
            this.waterVisionTime = Math.clamp(this.waterVisionTime + speed, 0, 600);
        } else if (this.waterVisionTime > 0) {
            this.waterVisionTime = Math.clamp(this.waterVisionTime - 10, 0, 600);
        }
        if (abilities.flying && isControlledCamera()) {
            int inputYa = 0;
            if (this.input.keyPresses.shift()) {
                inputYa = 0 - 1;
            }
            if (this.input.keyPresses.jump()) {
                inputYa++;
            }
            if (inputYa != 0) {
                addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, inputYa * abilities.getFlyingSpeed() * 3.0f, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        PlayerRideableJumping jumpableVehicle = jumpableVehicle();
        if (jumpableVehicle != null && jumpableVehicle.getJumpCooldown() == 0) {
            if (this.jumpRidingTicks < 0) {
                this.jumpRidingTicks++;
                if (this.jumpRidingTicks == 0) {
                    this.jumpRidingScale = 0.0f;
                }
            }
            if (wasJumping && !this.input.keyPresses.jump()) {
                this.jumpRidingTicks = -10;
                jumpableVehicle.onPlayerJump(Mth.floor(getJumpRidingScale() * 100.0f));
                sendRidingJump();
            } else if (!wasJumping && this.input.keyPresses.jump()) {
                this.jumpRidingTicks = 0;
                this.jumpRidingScale = 0.0f;
            } else if (wasJumping) {
                this.jumpRidingTicks++;
                if (this.jumpRidingTicks < 10) {
                    this.jumpRidingScale = this.jumpRidingTicks * 0.1f;
                } else {
                    this.jumpRidingScale = 0.8f + ((2.0f / (this.jumpRidingTicks - 9)) * 0.1f);
                }
            }
        } else {
            this.jumpRidingScale = 0.0f;
        }
        super.aiStep();
        if (onGround() && abilities.flying && !this.minecraft.gameMode.isSpectator()) {
            abilities.flying = false;
            onUpdateAbilities();
        }
    }

    private boolean shouldStopRunSprinting() {
        return (isSprintingPossible(getAbilities().flying) && this.input.hasForwardImpulse() && (!this.horizontalCollision || this.minorHorizontalCollision)) ? false : true;
    }

    private boolean shouldStopSwimSprinting() {
        return (isSprintingPossible(true) && isInSwimmableLiquid() && (this.input.hasForwardImpulse() || onGround() || this.input.keyPresses.shift())) ? false : true;
    }

    public Portal.Transition getActivePortalLocalTransition() {
        return this.portalProcess == null ? Portal.Transition.NONE : this.portalProcess.getPortalLocalTransition();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickDeath() {
        this.deathTime++;
        if (this.deathTime == 20) {
            remove(Entity.RemovalReason.KILLED);
        }
    }

    private void handlePortalTransitionEffect(final boolean active) {
        this.oPortalEffectIntensity = this.portalEffectIntensity;
        float step = 0.0f;
        if (active && this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
            if (this.minecraft.gui.screen() != null && !this.minecraft.gui.screen().isAllowedInPortal()) {
                if (this.minecraft.gui.screen() instanceof AbstractContainerScreen) {
                    closeContainer();
                }
                this.minecraft.gui.setScreen(null);
            }
            if (this.portalEffectIntensity == 0.0f) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRIGGER, (this.random.nextFloat() * 0.4f) + 0.8f, 0.25f));
            }
            step = 0.0125f;
            this.portalProcess.setAsInsidePortalThisTick(false);
        } else if (this.portalEffectIntensity > 0.0f) {
            step = -0.05f;
        }
        this.portalEffectIntensity = Math.clamp(this.portalEffectIntensity + step, 0.0f, 1.0f);
    }

    private void tickSpinningEffect() {
        float portalIntensity = this.portalEffectIntensity;
        float nauseaIntensity = getEffectBlendFactor(MobEffects.NAUSEA, 1.0f);
        if (portalIntensity > 0.0f || nauseaIntensity > 0.0f) {
            this.spinningEffectSpeed = ((portalIntensity * 20.0f) + (nauseaIntensity * 7.0f)) / (portalIntensity + nauseaIntensity);
            this.spinningEffectTime += this.spinningEffectSpeed;
            return;
        }
        this.spinningEffectSpeed = 0.0f;
    }

    public float getSpinningEffectAngle(final float partialTick) {
        return this.spinningEffectTime + (partialTick * this.spinningEffectSpeed);
    }

    @Override // net.minecraft.client.player.AbstractClientPlayer, net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void rideTick() {
        super.rideTick();
        this.handsBusy = false;
        Entity controlledVehicle = getControlledVehicle();
        if (controlledVehicle instanceof AbstractBoat) {
            AbstractBoat boat = (AbstractBoat) controlledVehicle;
            boat.setInput(this.input.keyPresses.left(), this.input.keyPresses.right(), this.input.keyPresses.forward(), this.input.keyPresses.backward());
            this.handsBusy |= this.input.keyPresses.left() || this.input.keyPresses.right() || this.input.keyPresses.forward() || this.input.keyPresses.backward();
        }
    }

    public boolean isHandsBusy() {
        return this.handsBusy;
    }

    @Override // net.minecraft.world.entity.Entity
    public void move(final MoverType moverType, final Vec3 delta) {
        double prevX = getX();
        double prevZ = getZ();
        super.move(moverType, delta);
        float deltaX = (float) (getX() - prevX);
        float deltaZ = (float) (getZ() - prevZ);
        updateAutoJump(deltaX, deltaZ);
        addWalkedDistance(Mth.length(deltaX, deltaZ) * 0.6f);
    }

    public boolean isAutoJumpEnabled() {
        return this.autoJumpEnabled;
    }

    @Override // net.minecraft.world.entity.player.Player
    public boolean shouldRotateWithMinecart() {
        return this.minecraft.options.rotateWithMinecart().get().booleanValue();
    }

    /* JADX WARN: Removed duplicated region for block: B:25:0x024f  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0322 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:48:0x0323  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void updateAutoJump(final float r12, final float r13) {
        /*
            Method dump skipped, instructions count: 838
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.player.LocalPlayer.updateAutoJump(float, float):void");
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean isHorizontalCollisionMinor(final Vec3 movement) {
        float yRotInRadians = getYRot() * 0.017453292f;
        double yRotSin = Mth.sin(yRotInRadians);
        double yRotCos = Mth.cos(yRotInRadians);
        double globalXA = (this.xxa * yRotCos) - (this.zza * yRotSin);
        double globalZA = (this.zza * yRotCos) + (this.xxa * yRotSin);
        double aLengthSquared = Mth.square(globalXA) + Mth.square(globalZA);
        double movementLengthSquared = Mth.square(movement.x) + Mth.square(movement.z);
        if (aLengthSquared < 9.999999747378752E-6d || movementLengthSquared < 9.999999747378752E-6d) {
            return false;
        }
        double dotProduct = (globalXA * movement.x) + (globalZA * movement.z);
        double angleBetweenDesiredAndActualMovement = Math.acos(dotProduct / Math.sqrt(aLengthSquared * movementLengthSquared));
        return angleBetweenDesiredAndActualMovement < MINOR_COLLISION_ANGLE_THRESHOLD_RADIAN;
    }

    private boolean canAutoJump() {
        return isAutoJumpEnabled() && this.autoJumpTime <= 0 && onGround() && !isStayingOnGroundSurface() && !isPassenger() && isMoving() && ((double) getBlockJumpFactor()) >= 1.0d;
    }

    private boolean isMoving() {
        return this.input.getMoveVector().lengthSquared() > 0.0f;
    }

    private boolean isSprintingPossible(final boolean allowedInShallowWater) {
        return !isMobilityRestricted() && (!isPassenger() ? !hasEnoughFoodToDoExhaustiveManoeuvres() : !vehicleCanSprint(getVehicle())) && (allowedInShallowWater || !isInShallowWater());
    }

    private boolean canStartSprinting() {
        return !isSprinting() && this.input.hasForwardImpulse() && isSprintingPossible(getAbilities().flying) && !isSlowDueToUsingItem() && (!isFallFlying() || isEyeInFluid(FluidTags.SWIMMABLE)) && (!isMovingSlowly() || isEyeInFluid(FluidTags.SWIMMABLE));
    }

    private boolean vehicleCanSprint(final Entity vehicle) {
        return vehicle.canSprint() && vehicle.isLocalInstanceAuthoritative();
    }

    public float getWaterVision() {
        if (!isEyeInFluid(FluidTags.WATER)) {
            return 0.0f;
        }
        if (this.waterVisionTime >= 600.0f) {
            return 1.0f;
        }
        float a = Math.clamp(this.waterVisionTime / 100.0f, 0.0f, 1.0f);
        float b = ((float) this.waterVisionTime) < 100.0f ? 0.0f : Math.clamp((this.waterVisionTime - 100.0f) / 500.0f, 0.0f, 1.0f);
        return (a * 0.6f) + (b * 0.39999998f);
    }

    public void onGameModeChanged(final GameType gameType) {
        if (gameType == GameType.SPECTATOR) {
            setDeltaMovement(getDeltaMovement().with(Direction.Axis.Y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isUnderWater() {
        return this.wasUnderwater;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.player.Player
    public boolean updateIsUnderwater() {
        boolean oldIsUnderwater = this.wasUnderwater;
        boolean newIsUnderwater = super.updateIsUnderwater();
        if (isSpectator()) {
            return this.wasUnderwater;
        }
        if (!oldIsUnderwater && newIsUnderwater) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.AMBIENT, 1.0f, 1.0f, false);
            this.minecraft.getSoundManager().play(UnderLiquidAmbientSoundInstance.underwater(this));
        }
        if (oldIsUnderwater && !newIsUnderwater) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.AMBIENT, 1.0f, 1.0f, false);
        }
        return this.wasUnderwater;
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.Entity
    public Vec3 getRopeHoldPosition(final float partialTickTime) {
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            float yRot = Mth.lerp(partialTickTime * 0.5f, getYRot(), this.yRotO) * 0.017453292f;
            float xRot = Mth.lerp(partialTickTime * 0.5f, getXRot(), this.xRotO) * 0.017453292f;
            double handDir = getMainArm() == HumanoidArm.RIGHT ? -1.0d : 1.0d;
            Vec3 offset = new Vec3(0.39d * handDir, -0.6d, 0.3d);
            return offset.xRot(-xRot).yRot(-yRot).add(getEyePosition(partialTickTime));
        }
        return super.getRopeHoldPosition(partialTickTime);
    }

    @Override // net.minecraft.world.entity.player.Player
    public void updateTutorialInventoryAction(final ItemStack itemCarried, final ItemStack itemInSlot, final ClickAction clickAction) {
        this.minecraft.getTutorial().onInventoryAction(itemCarried, itemInSlot, clickAction);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.world.entity.ItemOwner
    public float getVisualRotationYInDegrees() {
        return getYRot();
    }

    @Override // net.minecraft.world.entity.player.Player
    public void handleCreativeModeItemDrop(final ItemStack stack) {
        this.minecraft.gameMode.handleCreativeModeItemDrop(stack);
    }

    @Override // net.minecraft.world.entity.player.Player
    public boolean canDropItems() {
        return this.dropSpamThrottler.isUnderThreshold();
    }

    public TickThrottler getDropSpamThrottler() {
        return this.dropSpamThrottler;
    }

    public Input getLastSentInput() {
        return this.lastSentInput;
    }

    public HitResult raycastHitResult(final float a, final Entity cameraEntity) {
        ItemStack itemStack = getActiveItem();
        AttackRange itemAttackRange = (AttackRange) itemStack.get(DataComponents.ATTACK_RANGE);
        double blockInteractionRange = blockInteractionRange();
        HitResult hitResult = null;
        if (itemAttackRange != null) {
            hitResult = itemAttackRange.getClosesetHit(cameraEntity, a, EntitySelector.CAN_BE_PICKED);
            if (hitResult instanceof BlockHitResult) {
                hitResult = filterHitResult(hitResult, cameraEntity.getEyePosition(a), blockInteractionRange);
            }
        }
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            double entityInteractionRange = entityInteractionRange();
            hitResult = pick(cameraEntity, blockInteractionRange, entityInteractionRange, a);
        }
        return hitResult;
    }

    private static HitResult pick(final Entity cameraEntity, final double blockInteractionRange, final double entityInteractionRange, final float partialTicks) {
        double maxDistance = Math.max(blockInteractionRange, entityInteractionRange);
        double maxDistanceSq = Mth.square(maxDistance);
        Vec3 from = cameraEntity.getEyePosition(partialTicks);
        HitResult blockHitResult = cameraEntity.pick(maxDistance, partialTicks, false);
        double blockDistanceSq = blockHitResult.getLocation().distanceToSqr(from);
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            maxDistanceSq = blockDistanceSq;
            maxDistance = Math.sqrt(maxDistanceSq);
        }
        Vec3 direction = cameraEntity.getViewVector(partialTicks);
        Vec3 to = from.add(direction.x * maxDistance, direction.y * maxDistance, direction.z * maxDistance);
        AABB box = cameraEntity.getBoundingBox().expandTowards(direction.scale(maxDistance)).inflate(1.0d, 1.0d, 1.0d);
        EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(cameraEntity, from, to, box, EntitySelector.CAN_BE_PICKED, maxDistanceSq);
        if (entityHitResult != null && entityHitResult.getLocation().distanceToSqr(from) < blockDistanceSq) {
            return filterHitResult(entityHitResult, from, entityInteractionRange);
        }
        return filterHitResult(blockHitResult, from, blockInteractionRange);
    }

    private static HitResult filterHitResult(final HitResult hitResult, final Vec3 from, final double maxRange) {
        Vec3 hitLocation = hitResult.getLocation();
        if (!hitLocation.closerThan(from, maxRange)) {
            Vec3 location = hitResult.getLocation();
            Direction direction = Direction.getApproximateNearest(location.x - from.x, location.y - from.y, location.z - from.z);
            return BlockHitResult.miss(location, direction, BlockPos.containing(location));
        }
        return hitResult;
    }

    public void setActivePostEffects(final List<Identifier> postEffects) {
        this.postEffects.clear();
        this.postEffects.addAll(postEffects);
    }

    public List<Identifier> getActivePostEffects() {
        return this.postEffects;
    }
}
