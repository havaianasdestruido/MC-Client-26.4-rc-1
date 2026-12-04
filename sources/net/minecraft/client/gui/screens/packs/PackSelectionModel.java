package net.minecraft.client.gui.screens.packs;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionModel.class */
public class PackSelectionModel {
    private final PackRepository repository;
    private final List<Pack> selected;
    private final List<Pack> unselected;
    private final Function<Pack, Identifier> iconGetter;
    private final Consumer<EntryBase> onListChanged;
    private final Consumer<PackRepository> output;

    public PackSelectionModel(final Consumer<EntryBase> onListChanged, final Function<Pack, Identifier> iconGetter, final PackRepository repository, final Consumer<PackRepository> output) {
        this.onListChanged = onListChanged;
        this.iconGetter = iconGetter;
        this.repository = repository;
        this.selected = new ArrayList(repository.getSelectedPacks());
        Collections.reverse(this.selected);
        this.unselected = new ArrayList(repository.getAvailablePacks());
        this.unselected.removeAll(this.selected);
        this.output = output;
    }

    public Stream<Entry> getUnselected() {
        return this.unselected.stream().map(x$0 -> {
            return new UnselectedPackEntry(this, x$0);
        });
    }

    public Stream<Entry> getSelected() {
        return this.selected.stream().map(x$0 -> {
            return new SelectedPackEntry(this, x$0);
        });
    }

    private void updateRepoSelectedList() {
        this.repository.setSelected((Collection) Lists.reverse(this.selected).stream().map((v0) -> {
            return v0.getId();
        }).collect(ImmutableList.toImmutableList()));
    }

    public void commit() {
        updateRepoSelectedList();
        this.output.accept(this.repository);
    }

    public void findNewPacks() {
        this.repository.reload();
        this.selected.retainAll(this.repository.getAvailablePacks());
        this.unselected.clear();
        this.unselected.addAll(this.repository.getAvailablePacks());
        this.unselected.removeAll(this.selected);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionModel$Entry.class */
    public interface Entry {
        Identifier getIconTexture();

        PackCompatibility getCompatibility();

        String getId();

        Component getTitle();

        Component getDescription();

        PackSource getPackSource();

        boolean isFixedPosition();

        boolean isRequired();

        void select();

        void unselect();

        void moveUp();

        void moveDown();

        boolean isSelected();

        boolean canMoveUp();

        boolean canMoveDown();

        default Component getExtendedDescription() {
            return getPackSource().decorate(getDescription());
        }

        default boolean canSelect() {
            return !isSelected();
        }

        default boolean canUnselect() {
            return isSelected() && !isRequired();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionModel$EntryBase.class */
    public abstract class EntryBase implements Entry {
        private final Pack pack;
        final /* synthetic */ PackSelectionModel this$0;

        protected abstract List<Pack> getSelfList();

        protected abstract List<Pack> getOtherList();

        public EntryBase(final PackSelectionModel this$0, final Pack pack) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.pack = pack;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public Identifier getIconTexture() {
            return this.this$0.iconGetter.apply(this.pack);
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public PackCompatibility getCompatibility() {
            return this.pack.getCompatibility();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public String getId() {
            return this.pack.getId();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public Component getTitle() {
            return this.pack.getTitle();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public Component getDescription() {
            return this.pack.getDescription();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public PackSource getPackSource() {
            return this.pack.getPackSource();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public boolean isFixedPosition() {
            return this.pack.isFixedPosition();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public boolean isRequired() {
            return this.pack.isRequired();
        }

        protected void toggleSelection() {
            getSelfList().remove(this.pack);
            this.pack.getDefaultPosition().insert(getOtherList(), this.pack, (v0) -> {
                return v0.selectionConfig();
            }, true);
            this.this$0.onListChanged.accept(this);
            this.this$0.updateRepoSelectedList();
            updateHighContrastOptionInstance();
        }

        private void updateHighContrastOptionInstance() {
            if (this.pack.getId().equals(ClientPackSource.HIGH_CONTRAST_PACK)) {
                OptionInstance<Boolean> highContrastMode = Minecraft.getInstance().options.highContrast();
                highContrastMode.set(Boolean.valueOf(!highContrastMode.get().booleanValue()));
            }
        }

        protected void move(final int direction) {
            List<Pack> list = getSelfList();
            int currentPos = list.indexOf(this.pack);
            list.remove(currentPos);
            list.add(currentPos + direction, this.pack);
            this.this$0.onListChanged.accept(this);
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public boolean canMoveUp() {
            List<Pack> list = getSelfList();
            int index = list.indexOf(this.pack);
            return index > 0 && !list.get(index - 1).isFixedPosition();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public void moveUp() {
            move(-1);
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public boolean canMoveDown() {
            List<Pack> list = getSelfList();
            int index = list.indexOf(this.pack);
            return index >= 0 && index < list.size() - 1 && !list.get(index + 1).isFixedPosition();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public void moveDown() {
            move(1);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionModel$SelectedPackEntry.class */
    private class SelectedPackEntry extends EntryBase {
        final /* synthetic */ PackSelectionModel this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SelectedPackEntry(final PackSelectionModel this$0, final Pack pack) {
            super(this$0, pack);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.EntryBase
        protected List<Pack> getSelfList() {
            return this.this$0.selected;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.EntryBase
        protected List<Pack> getOtherList() {
            return this.this$0.unselected;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public boolean isSelected() {
            return true;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public void select() {
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public void unselect() {
            toggleSelection();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/packs/PackSelectionModel$UnselectedPackEntry.class */
    private class UnselectedPackEntry extends EntryBase {
        final /* synthetic */ PackSelectionModel this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public UnselectedPackEntry(final PackSelectionModel this$0, final Pack pack) {
            super(this$0, pack);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.EntryBase
        protected List<Pack> getSelfList() {
            return this.this$0.unselected;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.EntryBase
        protected List<Pack> getOtherList() {
            return this.this$0.selected;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public boolean isSelected() {
            return false;
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public void select() {
            toggleSelection();
        }

        @Override // net.minecraft.client.gui.screens.packs.PackSelectionModel.Entry
        public void unselect() {
        }
    }
}
