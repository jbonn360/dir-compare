package compare;

public class MirrorStatus {
	public boolean sizeMatch;
	public boolean lastModifiedMatch;
	
	public MirrorStatus(boolean sizeMatch, boolean lastModifiedMatch) {
		super();
		this.sizeMatch = sizeMatch;
		this.lastModifiedMatch = lastModifiedMatch;
	}
	
	public boolean isFullyMirrored() {
		return sizeMatch && lastModifiedMatch;
	}
}
