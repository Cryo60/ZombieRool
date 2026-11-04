package me.cryo.zombierool.client;

import org.embeddedt.embeddium.api.BlockRendererRegistry;

/** Same optional renderer integration as ZombieRool Classic. */
public final class DefenseFadeEmbeddium {
    public static void register(){
        BlockRendererRegistry.Renderer hide=(context,random,vertices)->BlockRendererRegistry.RenderResult.OVERRIDE;
        BlockRendererRegistry.instance().registerRenderPopulator((renderers,context)->{if(DefenseProximityTransparency.hidden(context.pos()))renderers.add(hide);});
    }
}
