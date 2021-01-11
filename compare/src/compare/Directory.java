package compare;

public class Directory extends Item {
	public Item[] items;
	
	public Directory(String name, String directory, Item[] items){
		super(name, directory);
		this.items = items;
	}
}
