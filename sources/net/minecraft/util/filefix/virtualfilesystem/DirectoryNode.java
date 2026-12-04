package net.minecraft.util.filefix.virtualfilesystem;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSNoSuchFileException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSNotDirectoryException;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/DirectoryNode.class */
public final class DirectoryNode extends Node {
    private final Map<String, Node> childNodes;

    public DirectoryNode(final CopyOnWriteFSPath path) {
        super(path);
        this.childNodes = new HashMap();
    }

    public Collection<Node> children() {
        return Collections.unmodifiableCollection(this.childNodes.values());
    }

    public void addChild(final Node child) {
        String name = (String) Objects.requireNonNull(child.name());
        this.childNodes.put(name, child);
        child.setParent(this);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void removeChild(final String name) {
        this.childNodes.remove(name);
    }

    public Node getChild(final String name) {
        return this.childNodes.get(name);
    }

    public DirectoryNode directoryByPath(final CopyOnWriteFSPath path) throws CowFSNoSuchFileException, CowFSNotDirectoryException {
        Node node = byPath(path);
        if (node instanceof DirectoryNode) {
            DirectoryNode result = (DirectoryNode) node;
            return result;
        }
        throw new CowFSNotDirectoryException(String.valueOf(path) + " was a file, expected directory");
    }

    public FileNode fileByPath(final CopyOnWriteFSPath path) throws CowFSNoSuchFileException {
        Node node = byPathOrNull(path);
        if (node instanceof FileNode) {
            FileNode result = (FileNode) node;
            return result;
        }
        throw new CowFSNoSuchFileException(path.toString());
    }

    public Node byPath(final CopyOnWriteFSPath path) throws CowFSNoSuchFileException {
        Node node = byPathOrNull(path);
        if (node != null) {
            return node;
        }
        throw new CowFSNoSuchFileException(path.toString());
    }

    public Node byPathOrNull(final CopyOnWriteFSPath path) {
        int nameCount = path.getNameCount();
        DirectoryNode directory = this;
        for (int i = 0; i < nameCount; i++) {
            String name = path.getName(i).toString();
            if (!name.equals(".")) {
                if (name.equals("..")) {
                    DirectoryNode parent = directory.parent;
                    if (parent != null) {
                        directory = parent;
                    }
                } else {
                    Node nextNode = directory.getChild(name);
                    if (nextNode instanceof DirectoryNode) {
                        DirectoryNode nextDirectory = (DirectoryNode) nextNode;
                        directory = nextDirectory;
                    } else if (i == nameCount - 1) {
                        return nextNode;
                    } else {
                        return null;
                    }
                }
            }
        }
        return directory;
    }
}
