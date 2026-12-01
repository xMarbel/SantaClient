package santa;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.item.ItemModelManager;
@Mixin(ItemModelManager.class)
public class ItemModelMixin {
 @ModifyVariable(method="update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)V", at=@At("HEAD"), argsOnly=true, ordinal=0, require=0)
 private ItemStack santa$model(ItemStack stack){
  Identifier id=Santa.replacement(stack); if(id==null)return stack;
  ItemStack visual=stack.copy(); visual.set(DataComponentTypes.ITEM_MODEL,id); return visual;
 }
}
