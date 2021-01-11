package compare;

public abstract class Item {
	public String name;
	public String directory;
	public boolean replicaExists;
	
	public Item(String name, String directory) {
		this.name = name;
		this.directory = directory;
		this.replicaExists = false;
	}
	
	public Item() {
		
	}
	
	public String getFullDirectory() {
		return directory;
	}
	
	public boolean isFile() {
		return this.getClass().equals(File.class);
	}
	
	public String getType() {
		return (this.isFile() ? "file" : "directory");
	}
	
	public void updateReplicaStatus(boolean exists) {
		this.replicaExists = exists;
	}
}
