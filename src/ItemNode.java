import java.util.ArrayList;
public class ItemNode {
    private ArrayList<int[]> transact;
    private int color; //0 = black, //1 = red
    private ItemNode parent;
    private ItemNode left;
    private ItemNode right;
    public ItemNode(int[] transact){
        this.transact = new ArrayList<>();
        this.transact.add(transact);
    }
    public void setLeft(ItemNode left) {
        this.left = left;
    }
    public void setRight(ItemNode right) {
        this.right = right;
    }
    public void setParent(ItemNode parent) {
        this.parent = parent;
    }
    public void setColor(int color) {
        this.color = color;
    }

    public ItemNode getLeft() {
        return left;
    }
    public ItemNode getRight() {
        return right;
    }
    public ItemNode getParent() {
        return parent;
    }
    public int getColor() {
        return color;
    }
    public ArrayList<int[]> getTransact() {
        return transact;
    }
}