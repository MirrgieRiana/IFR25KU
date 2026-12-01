package miragefairy2024.migration

import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.tags.TagKey
import java.util.Optional
import java.util.stream.Stream

fun <T> Registry<T>.getTag__MIGRATION2612_ReplaceMethod5(tag: TagKey<T>): Optional<HolderSet.Named<T>> = /* MIGRATION2612 ReplaceMethod5 this.get(tag) */ this.getTag(tag)

val <T> Registry<T>.tagNames__MIGRATION2612_ReplaceMethod5: Stream<TagKey<T>> get() = /* MIGRATION2612 ReplaceMethod5 this.listTagIds() */ this.tagNames
