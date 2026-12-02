package miragefairy2024.fabric.mixins.mixin;


@Mixin(BlockModelGenerators.BlockFamilyProvider.class)
public interface BlockFamilyProviderAccessor {
    @Accessor("fullBlock")
    void miragefairy2024$setFullBlock(Variant variant);
}
