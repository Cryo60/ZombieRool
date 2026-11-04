package me.cryo.zombierool.client.gui;

import me.cryo.zombierool.gameplay.MapObjectConfig;
import me.cryo.zombierool.network.NetworkHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MapObjectScreen extends Screen {
    private record Parent(net.minecraft.core.BlockPos pos,Screen screen,Runnable restore){}
    private static Parent pending;
    private Parent parent;
    private final MapObjectConfig.Open settings;
    private EditBox price;
    private String priceText;
    private boolean first,excludedFirst;
    private CycleButton<Boolean> firstButton,excludedButton;
    private Component error=Component.empty();
    public MapObjectScreen(MapObjectConfig.Open settings){super(tr("title"));this.settings=settings;first=settings.data().getBoolean("first");excludedFirst=settings.data().getBoolean("excludedFirst");priceText=Integer.toString(settings.data().getInt("price"));}
    public static void request(net.minecraft.core.BlockPos pos,Screen screen,Runnable restore){pending=new Parent(pos,screen,restore);MapObjectConfig.request(pos);}
    public static void open(MapObjectConfig.Open settings){
        var screen=new MapObjectScreen(settings);
        if(pending!=null&&pending.pos().equals(settings.pos())){screen.parent=pending;screen.settings.data().remove("price");}
        pending=null;net.minecraft.client.Minecraft.getInstance().setScreen(screen);
    }
    @Override public void onClose(){minecraft.setScreen(parent==null?null:parent.screen());if(parent!=null&&parent.restore()!=null)parent.restore().run();}
    private static Component tr(String key){return Component.translatable("gui.zombierool.object."+key);}
    @Override protected void init(){
        int x=width/2-130,y=height/2-66;
        var id=addRenderableWidget(new EditBox(font,x,y,260,20,tr("id")));id.setMaxLength(256);id.setValue(settings.data().getString("id"));id.setEditable(false);
        price=null;
        if(settings.data().contains("price")){price=addRenderableWidget(new EditBox(font,x,y+40,260,20,tr("price")));price.setMaxLength(8);price.setValue(priceText);price.setResponder(s->priceText=s);}
        if(settings.data().getBoolean("box")){
            firstButton=addRenderableWidget(CycleButton.onOffBuilder(first).create(x,y+68,260,20,tr("first"),(b,v)->{first=v;if(v){excludedFirst=false;excludedButton.setValue(false);}}));
            excludedButton=addRenderableWidget(CycleButton.onOffBuilder(excludedFirst).create(x,y+94,260,20,tr("excluded_first"),(b,v)->{excludedFirst=v;if(v){first=false;firstButton.setValue(false);}}));
        }
        if(settings.data().getBoolean("power"))addRenderableWidget(Button.builder(Component.translatable("gui.zombierool.block_power.button"),b->BlockPowerScreen.request(settings.pos(),this,null)).bounds(x,y+96,260,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->{
            try{int value=price==null?-1:Integer.parseInt(priceText);if((price!=null&&value<0)||value>10000000)throw new NumberFormatException();NetworkHandler.INSTANCE.sendToServer(new MapObjectConfig.Save(settings.pos(),value,first,excludedFirst));onClose();}
            catch(NumberFormatException e){error=tr("invalid_price");}
        }).bounds(x,y+150,126,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),b->onClose()).bounds(x+134,y+150,126,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);int x=width/2-130,y=height/2-66;
        g.drawCenteredString(font,title,width/2,y-38,0xFFFFFF);g.drawString(font,tr("id"),x,y-12,0xBBBBBB);
        if(price!=null)g.drawString(font,tr("price"),x,y+28,0xBBBBBB);
        g.drawString(font,error,x,y+174,0xFF7777);super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
}
