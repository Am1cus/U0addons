// SPDX-License-Identifier: LGPL-3.0-or-later
// Adapted from Skyblocker ItemSelectionPopup for a local NEU snapshot, 2026-12-20.
package dev.u0addons.ui;

import com.google.gson.Gson;
import dev.u0addons.feature.nav.NavItem.Icon;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class NavPicker extends NavPanel {
    private static final List<String[]> ITEMS=load();
    private static List<String[]> load() {
        try (var stream=NavPicker.class.getResourceAsStream("/assets/u0addons/nav.json.gz");
             var reader=new InputStreamReader(new GZIPInputStream(stream),StandardCharsets.UTF_8)) {
            return Arrays.asList(new Gson().fromJson(reader,String[][].class));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private final NavForm parent;
    private final Consumer<Icon> done;
    private List<String[]> results=ITEMS;
    private List<String[]> vanilla;
    private boolean showVanilla;

    private void filter(String value) {
        String term=value.toLowerCase(Locale.ROOT);
        var source=showVanilla?vanilla:ITEMS;
        results=source.stream().filter(a->(a[0]+" "+a[1]).toLowerCase(Locale.ROOT).contains(term)).toList();
        offset=0;
        refresh=true;
    }

    private void switchSource() {
        if (vanilla==null) {
            var registry=net.minecraft.core.registries.BuiltInRegistries.ITEM;
            vanilla=registry.stream().filter(i->i!=net.minecraft.world.item.Items.AIR).map(i->{
                String id=registry.getKey(i).toString();
                return new String[]{i.getDefaultInstance().getHoverName().getString(),id,id,"[]"};
            }).toList();
        }
        showVanilla=!showVanilla;
        selected=null;
        filter(search.getValue());
    }
    private String[] selected;
    private EditBox search;

    NavPicker(NavForm parent,Consumer<Icon> done) {
        super("选择 SkyBlock 物品");
        this.parent=parent;this.done=done;
    }
    public void onClose() { minecraft.gui.setScreen(parent); }
    private static Icon icon(String[] row) { return new Icon(row[2],row[3]); }

    protected void init() {
        frame(430,298);
        if (search==null) {
            search=new EditBox(font,0,0,100,18,Component.literal("搜索"));
            search.setResponder(this::filter);
        }
        button(left+w-100,top+4,92,17,showVanilla?"切换到 SkyBlock":"切换到原版",false,this::switchSource);
        search.setHint(Component.literal("搜索名称或物品 ID"));
        search.setPosition(left+8,top+25);
        search.setWidth(w-16);
        addRenderableWidget(search);
        int cols=(w-28)/20,rows=(h-78)/20;
        scrollBar(top+48,rows*20,rows,(results.size()+cols-1)/cols);
        for (int i=0;i<cols*rows && offset*cols+i<results.size();i++) {
            var row=results.get(offset*cols+i);
            ItemStack stack=icon(row).stack();
            var cell=new Action(left+8+i%cols*20,top+48+i/cols*20,20,20,row[0],false,()->selected=row) {
                protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
                    g.item(stack,getX()+2,getY()+2);
                    if (selected==row || isHovered()) g.fill(getX(),getY(),getX()+20,getY()+20,selected==row?0x3000ff00:0x20ffffff);
                }
            };
            cell.setTooltip(Tooltip.create(Component.literal(row[0]+"  "+row[1])));
            addRenderableWidget(cell);
        }
        button(left+w-100,top+h-23,43,17,"取消",false,this::onClose);
        button(left+w-53,top+h-23,45,17,"选择",true,()->{
            if (selected!=null) { done.accept(icon(selected));onClose(); }
        });
    }
    protected void setInitialFocus() { setInitialFocus(search); }
    public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        backdrop(g,(showVanilla?"Minecraft":"SkyBlock")+"  /  "+results.size());
        if (selected!=null) text(g,font.plainSubstrByWidth(selected[0],w-120),left+8,top+h-18,WHITE);
        super.extractRenderState(g,mx,my,delta);
    }
}
