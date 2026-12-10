package com.laytonsmith.abstraction.bukkit;

import com.laytonsmith.abstraction.AbstractionObject;
import com.laytonsmith.abstraction.MCBookMeta;
import java.util.Arrays;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.meta.BookMeta;

public class BukkitMCBookMeta extends BukkitMCItemMeta implements MCBookMeta {

	BookMeta bm;

	public BukkitMCBookMeta(BookMeta im) {
		super(im);
		this.bm = im;
	}

	public BukkitMCBookMeta(AbstractionObject o) {
		super(o);
		this.bm = (BookMeta) o;
	}

	public BookMeta getBookMeta() {
		return bm;
	}

	@Override
	public boolean hasTitle() {
		return bm.hasTitle();
	}

	@Override
	public boolean hasAuthor() {
		return bm.hasAuthor();
	}

	@Override
	public boolean hasPages() {
		return bm.hasPages();
	}

	@Override
	public String getTitle() {
		return BukkitText.out(bm.title());
	}

	@Override
	public String getAuthor() {
		return BukkitText.out(bm.author());
	}

	@Override
	public List<String> getPages() {
		return BukkitText.out(bm.pages());
	}

	@Override
	public int getPageCount() {
		return bm.getPageCount();
	}

	@Override
	public void addPage(String... pages) {
		bm.addPages(BukkitText.in(Arrays.asList(pages)).toArray(new Component[0]));
	}

	@Override
	public boolean setTitle(String title) {
		// the Bukkit setter returned false and left the title unset when it was too long
		try {
			bm.title(BukkitText.in(title));
		} catch (IllegalArgumentException ex) {
			return false;
		}
		return title == null || bm.hasTitle();
	}

	@Override
	public void setAuthor(String author) {
		bm.author(BukkitText.in(author));
	}

	@Override
	public void setPages(List<String> pages) {
		bm.pages(BukkitText.in(pages));
	}

	@Override
	public void setPages(String... pages) {
		bm.pages(BukkitText.in(Arrays.asList(pages)));
	}

	@Override
	public Generation getGeneration() {
		BookMeta.Generation gen = bm.getGeneration();
		if(gen == null) {
			return Generation.ORIGINAL;
		}
		return Generation.valueOf(gen.name());
	}

	@Override
	public void setGeneration(Generation gen) {
		bm.setGeneration(BookMeta.Generation.valueOf(gen.name()));
	}

}
