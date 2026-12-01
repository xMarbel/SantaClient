package santa;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
public class SantaScreen extends Screen {
 private int tab=0,slot=0,combat=0,x,y,w,h; private final ArrayList<Hit> hits=new ArrayList<>();
 private record Hit(int x,int y,int w,int h,Runnable action){}
 private static final String[] TABS={"Battle","Motion","ItemShow","HUD","Style","Clips","Agent"};
 public SantaScreen(){super(Text.literal("Santa Client"));}
 protected void init(){w=Math.min(490,width-16);h=Math.min(235,height-12);x=(width-w)/2;y=(height-h)/2;}
 private void label(DrawContext c,String s,int a,int b,int color){c.drawTextWithShadow(textRenderer,s,a,b,color);}
 private void tile(DrawContext c,String s,int a,int b,int ww,int hh,boolean active,int mx,int my,Runnable r){boolean hover=mx>=a&&mx<a+ww&&my>=b&&my<b+hh;c.fill(a,b,a+ww,b+hh,active?0xff7c2638:hover?0xff38323c:0xff26242d);c.fill(a,b,a+2,b+hh,active?0xffff6678:0xff49434e);label(c,s,a+6,b+(hh-8)/2,0xfff0e9ed);hits.add(new Hit(a,b,ww,hh,r));}
 private void toggle(DrawContext c,String name,String key,boolean def,int a,int b,int ww,int mx,int my){boolean on=Santa.option(key,def);tile(c,name+"  "+(on?"ON":"OFF"),a,b,ww,19,on,mx,my,()->Santa.toggle(key,def));}
 @Override public void renderBackground(DrawContext c,int mx,int my,float delta){}
 @Override public void render(DrawContext c,int mx,int my,float delta){hits.clear();c.fill(x,y,x+w,y+h,0xf2181920);c.fill(x,y,x+w,y+29,0xff271d28);c.fill(x,y,x+w,y+1,0xffc44258);label(c,"SANTA  /  DARK FROST",x+15,y+10,0xffffdce0);c.fill(x+6,y+5,x+13,y+11,0xffcf3348);c.fill(x+4,y+11,x+15,y+13,0xfff5f5ff);c.fill(x+12,y+4,x+15,y+7,0xffffffff);tile(c,"X",x+w-23,y+5,18,18,false,mx,my,this::close);
 int side=75,bx=x+side+13,bw=w-side-103; if(bw<85)bw=w-side-20;
 for(int i=0;i<TABS.length;i++){final int t=i;tile(c,TABS[i],x+5,y+35+i*23,side,20,tab==i,mx,my,()->tab=t);}
 if(Santa.option("snow",true)){long time=System.currentTimeMillis()/90;for(int i=0;i<42;i++){int px=x+2+(i*73)%(w-4),py=y+30+(int)((i*37+time)%(h-31));c.fill(px,py,px+1,py+1,0x66ffffff);}}
 int by=y+36;
 if(tab==0){
 String[] names={"KillAura","AimAssist","TriggerBot","AutoClicker"},keys={"aura","aim","trigger","click"};
 label(c,"Battle / trening PvE offline",bx,by,0xffffa4b0);
 for(int i=0;i<names.length;i++){final int k=i;int yy=by+16+i*21;int tw=Math.max(50,bw-43);tile(c,names[i],bx,yy,tw,18,combat==i,mx,my,()->combat=k);boolean on=Santa.option(keys[i],false);tile(c,on?"ON":"OFF",bx+tw+3,yy,40,18,on,mx,my,()->Santa.toggle(keys[k],false));}
 int sy=by+105;label(c,names[combat]+" / ustawienia",bx,sy,0xffeeeeff);
 numberTile(c,"Zasieg", "range",3,1,3,0.25,bx,sy+14,bw,mx,my);
 if(combat==1)numberTile(c,"Szybkosc", "smooth",5,1,30,1,bx,sy+35,bw,mx,my);else numberTile(c,"CPS limit", "cps",8,1,12,1,bx,sy+35,bw,mx,my);
 }
 if(tab==1){label(c,"Motion / offline",bx,by,0xffffa4b0);toggle(c,"Sprint","sprint",false,bx,by+16,bw,mx,my);}

 if(tab==2){toggle(c,"ItemShow","itemshow",true,bx,by,bw,mx,my);tile(c,"Slot: "+(slot+1),bx,by+23,bw,19,false,mx,my,()->slot=(slot+1)%9);tile(c,"Model: "+Santa.MODELS[Santa.model("slot."+slot)],bx,by+46,bw,19,false,mx,my,()->Santa.cycle("slot."+slot));if(client!=null&&client.player!=null){var stack=client.player.getInventory().getStack(slot);if(!stack.isEmpty()){String key=Santa.itemKey(stack);tile(c,"Typ: "+Santa.MODELS[Santa.model(key)],bx,by+69,bw,19,false,mx,my,()->Santa.cycle(key));c.drawItem(stack,bx+5,by+95);}}}
 if(tab==3){toggle(c,"Logo","watermark",true,bx,by,bw,mx,my);toggle(c,"FPS","fps",true,bx,by+23,bw,mx,my);toggle(c,"Pozycja","coords",false,bx,by+46,bw,mx,my);toggle(c,"Lista aktywnych","array",true,bx,by+69,bw,mx,my);}
 if(tab==4)toggle(c,"Snieg","snow",true,bx,by,bw,mx,my);
 if(tab==5)label(c,"F2: zrzut ekranu",bx,by,0xffddd8e0);
 if(tab==6){label(c,"Santa Agent",bx,by,0xffff8c9a);tile(c,"Zapisz ustawienia",bx,by+18,bw,19,false,mx,my,Santa::save);}
 if(w>=300){int rx=x+w-76;label(c,"AKTYWNE",rx,by,0xffffa4b0);int yy=by+16;for(String s:Santa.active()){label(c,s,rx,yy,0xffe6dce6);yy+=12;} int sx=rx+20,sy=y+h-37;c.fill(sx,sy,sx+20,sy+17,0xffa92840);c.fill(sx+3,sy-10,sx+17,sy+2,0xffe9ba9e);c.fill(sx+2,sy-13,sx+18,sy-9,0xffcc304a);c.fill(sx,sy-9,sx+20,sy-6,0xfff4f4ff);c.fill(sx+3,sy-2,sx+17,sy+7,0xfff4f4ff);}
 super.render(c,mx,my,delta);}
 private void numberTile(DrawContext c,String name,String key,double def,double min,double max,double step,int a,int b,int ww,int mx,int my){double value=Santa.number(key,def,min,max);tile(c,"-",a,b,18,18,false,mx,my,()->Santa.setNumber(key,Math.max(min,value-step)));tile(c,"+",a+ww-18,b,18,18,false,mx,my,()->Santa.setNumber(key,Math.min(max,value+step)));label(c,name+": "+String.format(java.util.Locale.ROOT,"%.2f",value),a+22,b+5,0xffeeeeff);}
 @Override public boolean mouseClicked(double mx,double my,int button){if(button==0)for(Hit hit:hits)if(mx>=hit.x&&mx<hit.x+hit.w&&my>=hit.y&&my<hit.y+hit.h){hit.action.run();return true;}return super.mouseClicked(mx,my,button);}
 @Override public boolean shouldPause(){return false;}
 @Override public boolean keyPressed(int key,int scan,int mods){if(key==GLFW.GLFW_KEY_RIGHT_SHIFT){close();return true;}return super.keyPressed(key,scan,mods);}
}
