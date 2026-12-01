package santa;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SantaScreen extends Screen {
 private int tab=0,slot=0,x,y,w,h;
 public SantaScreen(){super(Text.literal("Santa Client"));}
 private void button(String text,int x,int y,int w,Runnable action){addDrawableChild(ButtonWidget.builder(Text.literal(text),b->{action.run();clearAndInit();}).dimensions(x,y,w,20).build());}
 protected void init(){w=Math.min(440,width-16);h=Math.min(230,height-12);x=(width-w)/2;y=(height-h)/2;int side=Math.min(100,w/3);int bx=x+side+16,bw=w-side-26;
  String[] tabs={"ItemShow","HUD","Style","Clips"};for(int i=0;i<tabs.length;i++){final int t=i;button((tab==i?"> ":"")+tabs[i],x+8,y+39+i*25,side-8,()->tab=t);}
  button("X",x+w-26,y+7,18,()->close());
  if(tab==0){button("ItemShow: "+(Santa.option("itemshow",true)?"ON":"OFF"),bx,y+40,bw,()->Santa.toggle("itemshow",true));button("Slot: "+(slot+1),bx,y+64,bw,()->slot=(slot+1)%9);button("Model: "+Santa.MODELS[Santa.model("slot."+slot)],bx,y+88,bw,()->Santa.cycle("slot."+slot));if(client!=null&&client.player!=null&&!client.player.getInventory().getStack(slot).isEmpty()){String key=Santa.itemKey(client.player.getInventory().getStack(slot));button("Typ: "+Santa.MODELS[Santa.model(key)],bx,y+112,bw,()->Santa.cycle(key));}}
  if(tab==1){button("Watermark: "+Santa.option("watermark",true),bx,y+40,bw,()->Santa.toggle("watermark",true));button("FPS: "+Santa.option("fps",true),bx,y+64,bw,()->Santa.toggle("fps",true));button("Pozycja: "+Santa.option("coords",false),bx,y+88,bw,()->Santa.toggle("coords",false));}
  if(tab==2)button("Snieg: "+Santa.option("snow",true),bx,y+40,bw,()->Santa.toggle("snow",true));
  if(tab==3)button("Zamknij menu (F2 = screenshot)",bx,y+40,bw,()->close());
 }
 @Override public void renderBackground(DrawContext c,int mx,int my,float delta){}
 @Override public void render(DrawContext c,int mx,int my,float delta){c.fill(x+3,y+3,x+w+3,y+h+3,0x77000000);c.fill(x,y,x+w,y+h,0xef18151d);c.fill(x,y,x+w,y+32,0xff842638);c.drawTextWithShadow(textRenderer,"S A N T A  /  DARK FROST",x+12,y+12,0xffffffff);if(Santa.option("snow",true)){long time=System.currentTimeMillis()/65;for(int i=0;i<35;i++){int px=x+2+(i*73)%(w-4),py=y+33+(int)((i*37+time)%(h-35));c.fill(px,py,px+1,py+1,0x70ffffff);}}if(tab==0&&client!=null&&client.player!=null){c.drawItem(client.player.getInventory().getStack(slot),x+w-34,y+145);c.drawTextWithShadow(textRenderer,"Slot ma pierwszenstwo nad typem",x+110,y+151,0xffb5aebc);}if(tab==3)c.drawTextWithShadow(textRenderer,"Nagrywanie: jeszcze niedostepne",x+110,y+75,0xffb5aebc);super.render(c,mx,my,delta);}
 @Override public boolean shouldPause(){return false;}
 @Override public boolean keyPressed(int key,int scan,int mods){if(key==GLFW.GLFW_KEY_RIGHT_SHIFT){close();return true;}return super.keyPressed(key,scan,mods);}
}
