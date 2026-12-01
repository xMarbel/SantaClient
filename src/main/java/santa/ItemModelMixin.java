package santa;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.component.ComponentType;

@Mixin(ItemModelManager.class)
public class ItemModelMixin {
 @Redirect(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"),require=0)
 private Object santa$model(ItemStack stack,ComponentType<?> type){
  if(type==DataComponentTypes.ITEM_MODEL){Identifier id=Santa.replacement(stack);if(id!=null)return id;}
  return stack.get(type);
 }
}
