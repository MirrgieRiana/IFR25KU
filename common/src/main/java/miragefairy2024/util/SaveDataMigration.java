package miragefairy2024.util;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.fixes.References;

public final class SaveDataMigration {
    // 26.1 のファイル変換は旧 level.dat のプレイヤーをこの DataVersion で取り出すのだ～🌱
    private static final int PLAYER_STORAGE_VERSION = 4772;
    private static final String MOD_PREFIX = "miragefairy2024:";
    private static final List<String> ATTACHMENTS = List.of(
        "collection_enabled", "fairy_dream", "fairy_history_container", "last_food",
        "passive_skill_result", "soul_stream", "telescope_mission"
    );
    private static final Set<String> SIMPLE_MACHINES = Set.of(
        MOD_PREFIX + "athanor", MOD_PREFIX + "aura_reflector_furnace", MOD_PREFIX + "fermentation_barrel"
    );
    private static final Set<String> FAIRY_MACHINES = Set.of(
        MOD_PREFIX + "fairy_house", MOD_PREFIX + "fairy_collector",
        MOD_PREFIX + "fairy_active_consumer", MOD_PREFIX + "fairy_passive_supplier"
    );

    private final DataFixer fixer;
    private final int fromVersion;
    private final int toVersion;

    private SaveDataMigration(DataFixer fixer, int fromVersion, int toVersion) {
        this.fixer = fixer;
        this.fromVersion = fromVersion;
        this.toVersion = toVersion;
    }

    public static <T> Dynamic<T> update(DataFixTypes type, DataFixer fixer, Dynamic<T> input, int fromVersion, int toVersion) {
        if (toVersion < PLAYER_STORAGE_VERSION || fromVersion >= toVersion || !(input.getValue() instanceof CompoundTag tag)) return input;
        var migration = new SaveDataMigration(fixer, fromVersion, toVersion);
        CompoundTag output;
        switch (type) {
            case PLAYER -> {
                output = tag.copy();
                migration.updateBlockEntities(output);
                migration.updateAttachments(output.get("fabric:attachments"), false);
                migration.updateAttachments(output.get("neoforge:attachments"), true);
            }
            case CHUNK -> {
                output = tag.copy();
                migration.updateBlockEntities(output.get("block_entities"));
            }
            case ENTITY_CHUNK -> {
                output = tag.copy();
                migration.updateBlockEntities(output.get("Entities"));
            }
            case STRUCTURE -> {
                output = tag.copy();
                migration.updateBlockEntities(output.get("blocks"));
                migration.updateBlockEntities(output.get("entities"));
            }
            case HOTBAR -> {
                output = tag.copy();
                migration.updateBlockEntities(output);
            }
            default -> {
                return input;
            }
        }
        return new Dynamic<>(NbtOps.INSTANCE, output).convert(input.getOps());
    }

    private void updateAttachments(Tag tag, boolean neoForge) {
        if (!(tag instanceof CompoundTag attachments)) return;
        ATTACHMENTS.forEach(path -> {
            var key = MOD_PREFIX + path;
            var data = attachments.get(key);
            if (data == null) return;

            var wrapped = neoForge && data instanceof CompoundTag compound && compound.contains(path);
            var payload = wrapped ? ((CompoundTag) data).get(path) : data;
            if (path.equals("soul_stream") && payload instanceof ListTag slots) {
                slots.forEach(slot -> updateStackField(slot, "item"));
            } else if (path.equals("last_food")) {
                updateStackField(payload, "item_stack");
            }

            if (neoForge && !wrapped) {
                var envelope = new CompoundTag();
                envelope.put(path, payload);
                attachments.put(key, envelope);
            }
        });
    }

    private void updateBlockEntities(Tag tag) {
        if (tag instanceof ListTag list) {
            list.forEach(this::updateBlockEntities);
        } else if (tag instanceof CompoundTag compound) {
            // 持ち運べるブロックエンティティも、内側から順に移行するのだ～🌱
            NbtOps.INSTANCE.getMapValues(compound).getOrThrow().forEach(entry -> updateBlockEntities(entry.getSecond()));
            if (!(compound.get("id") instanceof StringTag idTag)) return;
            var id = NbtOps.INSTANCE.getStringValue(idTag).getOrThrow();
            if (id.equals(MOD_PREFIX + "placed_item")) {
                updateStackField(compound, "ItemStack");
            } else if (SIMPLE_MACHINES.contains(id)) {
                updateInventory(compound);
                updateInventory(compound.get("CraftingInventory"));
                updateInventory(compound.get("WaitingInventory"));
            } else if (FAIRY_MACHINES.contains(id)) {
                updateInventory(compound);
            }
        }
    }

    private void updateInventory(Tag tag) {
        if (!(tag instanceof CompoundTag inventory) || !(inventory.get("Items") instanceof ListTag items)) return;
        for (int index = 0; index < items.size(); index++) {
            if (items.get(index) instanceof CompoundTag stack && stack.get("id") instanceof StringTag) {
                items.set(index, updateItemStack(stack));
            }
        }
    }

    private void updateStackField(Tag owner, String field) {
        if (owner instanceof CompoundTag compound && compound.get(field) instanceof CompoundTag stack && stack.get("id") instanceof StringTag) {
            compound.put(field, updateItemStack(stack));
        }
    }

    private Tag updateItemStack(CompoundTag stack) {
        return fixer.update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, stack), fromVersion, toVersion).getValue();
    }
}
