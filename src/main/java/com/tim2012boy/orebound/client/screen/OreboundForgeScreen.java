package com.tim2012boy.orebound.client.screen;

import com.tim2012boy.orebound.menu.OreboundForgeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class OreboundForgeScreen extends AbstractContainerScreen<OreboundForgeMenu> {
    private Button startButton;
    public OreboundForgeScreen(OreboundForgeMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=176;imageHeight=222;inventoryLabelY=126;
    }
    @Override protected void init(){
        super.init();
        startButton=addRenderableWidget(Button.builder(Component.translatable("screen.orebound.forge.start"),b->{
            if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+86,topPos+88,82,20).build());
    }
    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xFF171312);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xFF352722);
        g.fill(x+8,y+25,x+168,y+78,0xFF211A17);
        g.fill(x+8,y+82,x+168,y+114,0xFF211A17);
        g.fill(x+12,y+116,x+164,y+120,0xFF100D0C);
        int tempWidth=Math.min(152,menu.getTemperature()*152/800);
        g.fill(x+12,y+116,x+12+tempWidth,y+120,0xFFE77B32);
        g.fill(x+12,y+123,x+164,y+127,0xFF100D0C);
        int progressWidth=menu.isProcessing()?Math.min(152,menu.getProgress()*152/100):0;
        g.fill(x+12,y+123,x+12+progressWidth,y+127,0xFF82B7D7);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        g.drawString(font,title,8,7,0xFFF4D8B0,false);
        g.drawString(font,Component.translatable("screen.orebound.forge.materials"),10,29,0xFFE2C7A5,false);
        g.drawString(font,Component.translatable("screen.orebound.forge.recipe_hint"),10,68,0xFFC9B7A2,false);
        g.drawString(font,Component.translatable("screen.orebound.forge.status."+menu.getStatus()),10,78,0xFFFFC078,false);
        g.drawString(font,Component.translatable("screen.orebound.forge.fuel"),10,89,0xFFE2C7A5,false);
        g.drawString(font,Component.translatable("screen.orebound.forge.temperature",menu.getTemperature()),10,106,0xFFFFB36A,false);
        g.drawString(font,Component.translatable("container.inventory"),8,inventoryLabelY,0xFFE2C7A5,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        renderBackground(g);super.render(g,mouseX,mouseY,partialTick);
        if(startButton!=null)startButton.active=!menu.isProcessing();
        renderTooltip(g,mouseX,mouseY);
    }
}
