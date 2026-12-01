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
 static double number(String key,double def,double min,double max){try{double n=Double.parseDouble(CONFIG.getProperty(key,Double.toString(def)));return Double.isFinite(n)?Math.max(min,Math.min(max,n)):def;}catch(NumberFormatException e){return def;}}
 static void setNumber(String key,double n){CONFIG.setProperty(key,Double.toString(n));save();}
 static int model(String key){try{return Math.max(0,Math.min(MODELS.length-1,Integer.parseInt(CONFIG.getProperty(key,"0"))));}catch(NumberFormatException e){return 0;}}
 static void cycle(String key){CONFIG.setProperty(key,Integer.toString((model(key)+1)%MODELS.length));save();}
 static String itemKey(ItemStack stack){return "item."+Registries.ITEM.getId(stack.getItem());}
 static Identifier replacement(ItemStack stack){
  var mc=MinecraftClient.getInstance();if(mc.player==null||stack.isEmpty()||!option("itemshow",true))return null;
  int m=0;boolean own=false;for(int i=0;i<9;i++){if(mc.player.getInventory().getStack(i)==stack){own=true;m=model("slot."+i);break;}}if(!own)return null;
  if(m==0)m=model(itemKey(stack));return m==0?null:Identifier.of("santa",MODELS[m]);
 }
 static java.util.List<String> active(){var out=new java.util.ArrayList<String>();if(option("itemshow",true))out.add("ItemShow");if(option("fps",true))out.add("FPS");if(option("coords",false))out.add("Coords");if(option("snow",true))out.add("Snow");if(Training.allowed(MinecraftClient.getInstance())){String[][] mods={{"aura","KillAura"},{"aim","AimAssist"},{"trigger","TriggerBot"},{"click","AutoClicker"},{"sprint","Sprint"}};for(var mod:mods)if(option(mod[0],false))out.add(mod[1]);}return out;}
 public void onInitializeClient(){
  try{if(Files.exists(FILE))try(var in=Files.newInputStream(FILE)){CONFIG.load(in);}}catch(java.io.IOException e){e.printStackTrace();}
  var key=KeyBindingHelper.registerKeyBinding(new KeyBinding("Santa Client",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,"Santa"));
  ClientTickEvents.END_CLIENT_TICK.register(mc->{while(key.wasPressed()){if(mc.currentScreen instanceof SantaScreen)mc.setScreen(null);else if(mc.currentScreen==null&&mc.player!=null)mc.setScreen(new SantaScreen());}Training.tick(mc);});
  HudRenderCallback.EVENT.register((ctx,tick)->{var mc=MinecraftClient.getInstance();if(mc.player==null||mc.options.hudHidden)return;int y=7;if(option("watermark",true)){ctx.drawTextWithShadow(mc.textRenderer,"SANTA",7,y,0xffff5269);y+=13;}if(option("fps",true)){ctx.drawTextWithShadow(mc.textRenderer,"FPS: "+mc.getCurrentFps(),7,y,0xffffffff);y+=12;}if(option("coords",false)){ctx.drawTextWithShadow(mc.textRenderer,mc.player.getBlockPos().toShortString(),7,y,0xffffffff);}if(option("array",true)){int ay=7;for(String name:active()){ctx.drawTextWithShadow(mc.textRenderer,name,ctx.getScaledWindowWidth()-mc.textRenderer.getWidth(name)-7,ay,0xffff8798);ay+=12;}}});
 }
}
