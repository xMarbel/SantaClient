package santa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;
import java.util.Properties;

public class Santa implements ClientModInitializer {
 static final String[] MODELS={"Original","candy_cane","ice_sword","santa_staff","gingerbread","gift","tree"};
 static final Properties CONFIG=new Properties();
 static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("santa.properties");
 static boolean option(String key,boolean fallback){return Boolean.parseBoolean(CONFIG.getProperty(key,Boolean.toString(fallback)));}
 static void toggle(String key,boolean fallback){CONFIG.setProperty(key,Boolean.toString(!option(key,fallback)));save();}
 static void save(){try{Files.createDirectories(FILE.getParent());try(var out=Files.newOutputStream(FILE)){CONFIG.store(out,"Santa Client");}}catch(java.io.IOException e){e.printStackTrace();}}
 static int model(String key){try{return Math.max(0,Math.min(MODELS.length-1,Integer.parseInt(CONFIG.getProperty(key,"0"))));}catch(NumberFormatException e){return 0;}}
 static void cycle(String key){CONFIG.setProperty(key,Integer.toString((model(key)+1)%MODELS.length));save();}
 static String itemKey(ItemStack stack){return "item."+Registries.ITEM.getId(stack.getItem());}
 static Identifier replacement(ItemStack stack){
  var mc=MinecraftClient.getInstance();if(mc.player==null||stack.isEmpty()||!option("itemshow",true))return null;
  int m=0;for(int i=0;i<9;i++){if(mc.player.getInventory().getStack(i)==stack){m=model("slot."+i);break;}}
  if(m==0)m=model(itemKey(stack));return m==0?null:Identifier.of("santa",MODELS[m]);
 }
 public void onInitializeClient(){
  try{if(Files.exists(FILE))try(var in=Files.newInputStream(FILE)){CONFIG.load(in);}}catch(java.io.IOException e){e.printStackTrace();}
  var key=KeyBindingHelper.registerKeyBinding(new KeyBinding("Santa Client",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,"Santa"));
  ClientTickEvents.END_CLIENT_TICK.register(mc->{while(key.wasPressed()){if(mc.currentScreen instanceof SantaScreen)mc.setScreen(null);else if(mc.currentScreen==null&&mc.player!=null)mc.setScreen(new SantaScreen());}});
  HudRenderCallback.EVENT.register((ctx,tick)->{var mc=MinecraftClient.getInstance();if(mc.player==null||mc.options.hudHidden)return;int y=7;if(option("watermark",true)){ctx.drawTextWithShadow(mc.textRenderer,"SANTA",7,y,0xffff5269);y+=13;}if(option("fps",true)){ctx.drawTextWithShadow(mc.textRenderer,"FPS: "+mc.getCurrentFps(),7,y,0xffffffff);y+=12;}if(option("coords",false)){ctx.drawTextWithShadow(mc.textRenderer,mc.player.getBlockPos().toShortString(),7,y,0xffffffff);}});
 }
}
