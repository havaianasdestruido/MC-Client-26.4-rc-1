package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:net/minecraft/client/player/AbstractClientPlayer.class */
public abstract class AbstractClientPlayer extends Player implements ClientAvatarEntity {
    private PlayerInfo playerInfo;
    private final boolean showExtraEars;
    private final ClientAvatarState clientAvatarState;

    public AbstractClientPlayer(final ClientLevel level, final GameProfile gameProfile) {
        super(level, gameProfile);
        this.clientAvatarState = new ClientAvatarState();
        this.showExtraEars = "deadmau5".equals(getGameProfile().name());
    }

    @Override // net.minecraft.world.entity.player.Player
    public GameType gameMode() {
        PlayerInfo info = getPlayerInfo();
        if (info != null) {
            return info.getGameMode();
        }
        return null;
    }

    protected PlayerInfo getPlayerInfo() {
        if (this.playerInfo == null) {
            this.playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(getUUID());
        }
        return this.playerInfo;
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.clientAvatarState.tick(position(), getDeltaMovement());
        super.tick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addWalkedDistance(final float distance) {
        this.clientAvatarState.addWalkDistance(distance);
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public ClientAvatarState avatarState() {
        return this.clientAvatarState;
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public PlayerSkin getSkin() {
        PlayerInfo info = getPlayerInfo();
        return info == null ? DefaultPlayerSkin.get(getUUID()) : info.getSkin();
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public Parrot.Variant getParrotVariantOnShoulder(final boolean left) {
        return (left ? getShoulderParrotLeft() : getShoulderParrotRight()).orElse(null);
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void rideTick() {
        super.rideTick();
        avatarState().resetBob();
    }

    @Override // net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        updateBob();
        super.aiStep();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateBob() {
        float tBob;
        if (!onGround() || isDeadOrDying() || isSwimming()) {
            tBob = 0.0f;
        } else {
            tBob = Math.min(0.1f, (float) getDeltaMovement().horizontalDistance());
        }
        avatarState().updateBob(tBob);
    }

    public float getFieldOfViewModifier(final boolean firstPerson, final float effectScale) {
        float modifier = 1.0f;
        if (getAbilities().flying) {
            modifier = 1.0f * 1.1f;
        }
        float walkingSpeed = getAbilities().getWalkingSpeed();
        if (walkingSpeed != 0.0f) {
            float speedFactor = ((float) getAttributeValue(Attributes.MOVEMENT_SPEED)) / walkingSpeed;
            modifier *= (speedFactor + 1.0f) / 2.0f;
        }
        if (isUsingItem()) {
            if (getUseItem().is((ItemStack) Items.BOW)) {
                float scale = Math.min(getTicksUsingItem() / 20.0f, 1.0f);
                modifier *= 1.0f - (Mth.square(scale) * 0.15f);
            } else if (firstPerson && isScoping()) {
                return 0.1f;
            }
        }
        return Mth.lerp(effectScale, 1.0f, modifier);
    }

    @Override // net.minecraft.client.entity.ClientAvatarEntity
    public boolean showExtraEars() {
        return this.showExtraEars;
    }
}
