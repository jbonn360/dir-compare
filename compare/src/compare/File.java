package compare;

import java.nio.file.attribute.FileTime;

public class File extends Item {
	public long size;
	public FileTime lastModifiedDT;
	
	public MirrorStatus mirrorStatus;
	
	public File(String name, String directory, long size, FileTime lastModifiedDT) {
		super(name, directory);
		this.size = size;
		this.lastModifiedDT = lastModifiedDT;		
	}
	
	public void updateMirrorStatus(MirrorStatus status) {
		this.mirrorStatus = status;
	}
	
	public MirrorStatus getMirrorStatus() {
		return mirrorStatus;
	}
	
	public boolean replicaExists() {
		return replicaExists;
	}
}
