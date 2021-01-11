package compare;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Scanner;

public class Main {	
	public static final String ANSI_RED = "\u001B[31m";
	public static final String ANSI_GREEN = "\u001B[32m";
	public static final String ANSI_YELLOW = "\u001B[33m";

	public static void main(String[] args) throws IOException {
//		final Item dir1 = discoverDirectory("/home/nitsuj/Documents/ESSD1");
//		final Item dir2 = discoverDirectory("/home/nitsuj/Documents/ESSD2");

		final Item dir1 = discoverDirectory(args[0]);
		final Item dir2 = discoverDirectory(args[1]);

		if (!dir1.getType().equals(dir2.getType())) {
			System.out.printf("Comparison failed, %s is a %s but %s is a %s. Can't compare apples to oranges :|",
					dir1.getFullDirectory(), dir1.getType(), dir2.getFullDirectory(), dir2.getType());
		} else {
			verifyMirrorState(dir1, dir2);
			produceReport(dir1);
			System.out.println("------------------------------------------------------");
			System.out.println("");
			produceReport(dir2);
			System.out.println("------------------------------------------------------");
			System.out.println("");
		}

		//promptAnyKey();
	}

	public static void verifyMirrorState(Item item1, Item item2) {
		if (item1.isFile() && item2.isFile()) {
			final File file1 = (File) item1;
			final File file2 = (File) item2;

			if (file1.name.equals(file2.name)) {
				boolean sizeMatch = (file1.size == file2.size);
				boolean lastModifiedMatch = (file1.lastModifiedDT.compareTo(file2.lastModifiedDT) == 0);

				updateReplicaExists(file1, file2, true);
				updateFileMirrorStatus(file1, file2, new MirrorStatus(sizeMatch, lastModifiedMatch));
			}
		} else if (!item1.isFile() && !item2.isFile()) {
			final Directory dir1 = (Directory) item1;
			final Directory dir2 = (Directory) item2;

			for (int i = 0; i < dir1.items.length; i++) {
				for (int j = 0; j < dir2.items.length; j++) {
					//if (!dir2.replicaExists) {
						if (dir1.items[i].name.equals(dir2.items[j].name)) {
							updateReplicaExists(dir1.items[i], dir2.items[j], true);
							verifyMirrorState(dir1.items[i], dir2.items[j]);
							break;
						}
					//}
				}
			}
		}
	}

	public static void produceReport(Item item1) {
		if (item1.getType().equals("file")) {
			File file1 = (File) item1;
			String colourCode = "";
			String file1Name = file1.getFullDirectory();
			StringBuilder sb = new StringBuilder();

			if (file1.replicaExists()) {
				// if replicate exists we know that files share name
				if (file1.getMirrorStatus().isFullyMirrored()) {
					// files are exactly the same
					colourCode = ANSI_GREEN;
					sb.append("fully mirrored");
				} else {
					// files share name but differences are present
					// sb.append("partial mirror");
					colourCode = ANSI_YELLOW;
					sb.append("partial replica");

					if (!file1.getMirrorStatus().sizeMatch)
						sb.append(" | size difference");

					if (!file1.getMirrorStatus().lastModifiedMatch)
						sb.append(" | modified d/t difference");
				}

			} else {
				// files don't share name
				colourCode = ANSI_RED;
				sb.append("not mirrored");
			}
			System.out.println(colourCode + file1Name + " : " + sb.toString());
		} else if (item1.getType().equals("directory")) {
			final Directory dir1 = (Directory) item1;

			if (dir1.replicaExists)
				System.out.println(ANSI_GREEN + dir1.getFullDirectory() + " : folder found");
			else
				System.out.println(ANSI_RED + dir1.getFullDirectory() + " : folder not found");

			for (int i = 0; i < dir1.items.length; i++)
				produceReport(dir1.items[i]);
		}		
	}

	public static void updateReplicaExists(Item item1, Item item2, boolean status) {
		item1.updateReplicaStatus(status);
		item2.updateReplicaStatus(status);
	}

	public static void updateFileMirrorStatus(File file1, File file2, MirrorStatus status) {
		file1.updateMirrorStatus(status);
		file2.updateMirrorStatus(status);
	}

	public static Item discoverDirectory(String directory) throws IOException {
		final java.io.File directoryObject = new java.io.File(directory);

		Item result = null;

		if (directoryObject.isFile()) {
			final BasicFileAttributes fileAttributes = Files.readAttributes(Paths.get(directory),
					BasicFileAttributes.class);

			result = new File(directoryObject.getName(), directoryObject.getPath(), directoryObject.length(),
					fileAttributes.lastModifiedTime());
		} else {
			final Item[] items = new Item[directoryObject.list().length];

			for (int i = 0; i < directoryObject.list().length; i++)
				items[i] = discoverDirectory(directory + "/" + directoryObject.list()[i]);

			result = new Directory(directoryObject.getName(), directoryObject.getPath(), items);
		}
		return result;
	}

	public static void promptAnyKey() {
		System.out.println("Press any key to continue...");
		Scanner scanner = new Scanner(System.in);
		scanner.nextLine();
		scanner.close();
	}

}
