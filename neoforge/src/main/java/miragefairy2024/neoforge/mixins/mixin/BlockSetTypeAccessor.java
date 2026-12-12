package miragefairy2024.neoforge.mixins.mixin;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockSetType.class)
public interface BlockSetTypeAccessor {
    @Invoker("register")
    static BlockSetType mirageFairy2024Register(BlockSetType type) {
        throw new AssertionError();
    }
}
