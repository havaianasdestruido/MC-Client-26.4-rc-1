package net.minecraft.world.level.block.entity;

import java.util.Objects;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/LecternBlockEntity.class */
public class LecternBlockEntity extends BlockEntity implements Clearable, MenuProvider {
    public static final int DATA_PAGE = 0;
    public static final int NUM_DATA = 1;
    public static final int SLOT_BOOK = 0;
    public static final int NUM_SLOTS = 1;
    private final Container bookAccess;
    private final ContainerData dataAccess;
    private ItemStack book;
    private int page;
    private int pageCount;

    public LecternBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.LECTERN, worldPosition, blockState);
        this.bookAccess = new Container(this) { // from class: net.minecraft.world.level.block.entity.LecternBlockEntity.1
            final /* synthetic */ LecternBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.Container
            public int getContainerSize() {
                return 1;
            }

            @Override // net.minecraft.world.Container
            public boolean isEmpty() {
                return this.this$0.book.isEmpty();
            }

            @Override // net.minecraft.world.Container
            public ItemStack getItem(final int slot) {
                return slot == 0 ? this.this$0.book : ItemStack.EMPTY;
            }

            @Override // net.minecraft.world.Container
            public ItemStack removeItem(final int slot, final int count) {
                if (slot == 0) {
                    ItemStack result = this.this$0.book.split(count);
                    if (this.this$0.book.isEmpty()) {
                        this.this$0.onBookItemRemove();
                    }
                    return result;
                }
                return ItemStack.EMPTY;
            }

            @Override // net.minecraft.world.Container
            public ItemStack removeItemNoUpdate(final int slot) {
                if (slot == 0) {
                    ItemStack prev = this.this$0.book;
                    this.this$0.book = ItemStack.EMPTY;
                    this.this$0.onBookItemRemove();
                    return prev;
                }
                return ItemStack.EMPTY;
            }

            @Override // net.minecraft.world.Container
            public void setItem(final int slot, final ItemStack itemStack) {
            }

            @Override // net.minecraft.world.Container
            public int getMaxStackSize() {
                return 1;
            }

            @Override // net.minecraft.world.Container
            public void setChanged() {
                this.this$0.setChanged();
            }

            @Override // net.minecraft.world.Container
            public boolean stillValid(final Player player) {
                return Container.stillValidBlockEntity(this.this$0, player) && this.this$0.hasBook();
            }

            @Override // net.minecraft.world.Container
            public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
                return false;
            }

            @Override // net.minecraft.world.Clearable
            public void clearContent() {
            }
        };
        this.dataAccess = new ContainerData(this) { // from class: net.minecraft.world.level.block.entity.LecternBlockEntity.2
            final /* synthetic */ LecternBlockEntity this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int get(final int dataId) {
                if (dataId == 0) {
                    return this.this$0.page;
                }
                return 0;
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public void set(final int dataId, final int value) {
                if (dataId == 0) {
                    this.this$0.setPage(value);
                }
            }

            @Override // net.minecraft.world.inventory.ContainerData
            public int getCount() {
                return 1;
            }
        };
        this.book = ItemStack.EMPTY;
    }

    public ItemStack getBook() {
        return this.book;
    }

    public boolean hasBook() {
        return this.book.has(DataComponents.WRITABLE_BOOK_CONTENT) || this.book.has(DataComponents.WRITTEN_BOOK_CONTENT);
    }

    public void setBook(final ItemStack book) {
        setBook(book, null);
    }

    private void onBookItemRemove() {
        this.page = 0;
        this.pageCount = 0;
        LecternBlock.resetBookState(null, getLevel(), getBlockPos(), getBlockState(), false);
    }

    public void setBook(final ItemStack book, final Player resolutionContext) {
        this.book = resolveBook(book, resolutionContext);
        this.page = 0;
        this.pageCount = getPageCount(this.book);
        setChanged();
    }

    private void setPage(final int page) {
        int newPage = getPageInRange(page);
        if (newPage != this.page) {
            this.page = newPage;
            setChanged();
            LecternBlock.signalPageChange(getLevel(), getBlockPos(), getBlockState());
        }
    }

    public int getPage() {
        return this.page;
    }

    public int getRedstoneSignal() {
        float pageProgress = this.pageCount > 1 ? getPage() / (this.pageCount - 1.0f) : 1.0f;
        return Mth.floor(pageProgress * 14.0f) + (hasBook() ? 1 : 0);
    }

    private ItemStack resolveBook(final ItemStack book, final Player player) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            ResolutionContext context = ResolutionContext.create(createCommandSourceStack(player, serverLevel));
            WrittenBookContent.resolveForItem(book, context, this.level.registryAccess());
        }
        return book;
    }

    private CommandSourceStack createCommandSourceStack(final Player player, final ServerLevel level) {
        Vec3 pos = Vec3.atCenterOf(this.worldPosition);
        if (player != null) {
            return new CommandSourceStack(CommandSource.NULL, pos, Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, level.getServer(), player);
        }
        return new CommandSourceStack(CommandSource.NULL, pos, Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, Component.literal("Lectern"), level.getServer());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.book = (ItemStack) input.read("Book", ItemStack.CODEC).map(book -> {
            return resolveBook(book, null);
        }).orElse(ItemStack.EMPTY);
        this.pageCount = getPageCount(this.book);
        this.page = getPageInRange(input.getIntOr("Page", 0));
    }

    private int getPageInRange(final int wantedPage) {
        return Math.clamp(wantedPage, 0, Math.max(this.pageCount - 1, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!getBook().isEmpty()) {
            output.store("Book", ItemStack.CODEC, getBook());
            output.putInt("Page", this.page);
        }
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        setBook(ItemStack.EMPTY);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (((Boolean) state.getValue(LecternBlock.HAS_BOOK)).booleanValue() && this.level != null) {
            Direction direction = (Direction) state.getValue(LecternBlock.FACING);
            ItemStack book = getBook().copy();
            float xo = 0.25f * direction.getStepX();
            float zo = 0.25f * direction.getStepZ();
            ItemEntity entity = new ItemEntity(this.level, pos.getX() + 0.5d + xo, pos.getY() + 1, pos.getZ() + 0.5d + zo, book);
            entity.setDefaultPickUpDelay();
            this.level.addFreshEntity(entity);
        }
    }

    @Override // net.minecraft.world.inventory.MenuConstructor
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player player) {
        return new LecternMenu(containerId, this.bookAccess, this.dataAccess);
    }

    @Override // net.minecraft.world.MenuProvider
    public Component getDisplayName() {
        return Component.translatable("container.lectern");
    }

    private static int getPageCount(final ItemStack book) {
        WrittenBookContent writtenContent = (WrittenBookContent) book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (writtenContent != null) {
            return writtenContent.pages().size();
        }
        WritableBookContent writableContent = (WritableBookContent) book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (writableContent != null) {
            return writableContent.pages().size();
        }
        return 0;
    }
}
