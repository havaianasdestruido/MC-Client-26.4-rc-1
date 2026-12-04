package net.minecraft.util.filefix.virtualfilesystem;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/Node.class */
public abstract class Node {
    protected DirectoryNode parent;
    protected CopyOnWriteFSPath path;

    /* JADX INFO: Access modifiers changed from: protected */
    public Node(final CopyOnWriteFSPath cowPath) {
        setPath(cowPath);
    }

    public String name() {
        CopyOnWriteFSPath fileName = this.path.getFileName();
        if (fileName == null) {
            return null;
        }
        return fileName.toString();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setParent(final DirectoryNode parent) {
        this.parent = parent;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setPath(final CopyOnWriteFSPath path) {
        this.path = path.normalize().toAbsolutePath();
    }

    public CopyOnWriteFSPath path() {
        return this.path;
    }
}
