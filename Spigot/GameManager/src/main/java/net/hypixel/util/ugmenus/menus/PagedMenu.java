package net.hypixel.util.ugmenus.menus;

import lombok.Builder;
import net.hypixel.util.items.ItemBuilder;
import net.hypixel.util.ugmenus.Elements;
import net.hypixel.util.ugmenus.Menu;
import net.hypixel.util.ugmenus.MenuElement;
import net.hypixel.util.ugmenus.shapes.MenuShape;
import net.hypixel.util.ugmenus.shapes.MenuShapeConstructor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;

import java.util.List;
import java.util.function.Function;

//@Builder TODO
public class PagedMenu extends Menu {
    private List<MenuElement> elements;
    private Function<HumanEntity, List<MenuElement>> elementSupplier;

    private String title;
    @Builder.Default
    private int rows = 6;

    @Builder.Default
    private Function<Menu, ? extends MenuShape> pageDisplay = MenuShapeConstructor.rect(this.rows, 1, 2, 3);
    @Builder.Default
    private MenuElement prevPage = new MenuElement(new ItemBuilder(Material.ARROW).setName("&aPrevious Page").build());
    @Builder.Default
    private int prevPageSlot = 45;
    @Builder.Default
    private MenuElement nextPage = new MenuElement(new ItemBuilder(Material.ARROW).setName("&aNext Page").build());
    @Builder.Default
    private int nextPageSlot = 53;

    @Builder.Default
    private MenuElement shapeFiller = Elements.filler(8);
    @Builder.Default
    private MenuElement outerFiller = Elements.filler(7);

    @Builder.Default
    private boolean hidePageArrows = true;

    @Builder.Default
    private int page = 0;

    @Override
    public void setup(HumanEntity player) {
        this.setTitle(title);
        this.setRows(rows);

        clear();

        MenuShape shape = this.pageDisplay.apply(this);

        int maxPage = (int) Math.ceil((double) elements.size() / shape.size()) - 1;

        if (page > maxPage) page = maxPage;
        if (page < 0) page = 0;

        int offset = shape.size() * page;

        if (this.elements == null) {
            shape.add(elementSupplier.apply(player), offset);
        } else {
            shape.add(elements, offset);
        }

        if (shapeFiller != null)
            shape.fillEmpty(shapeFiller);


    }
}
