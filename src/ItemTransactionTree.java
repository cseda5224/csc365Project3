public class ItemTransactionTree {
    private ItemNode root;
    public ItemTransactionTree(){}
    public void insert(int[] transact){
        ItemNode y = null;
        ItemNode x = root;
        while(x != null){
            y = x;
            if(transact[0] < x.getTransact().getFirst()[0]) {
                x = x.getLeft();
            }
            else if(transact[0] == x.getTransact().getFirst()[0]){
                x.getTransact().add(transact);
                return;
            }
            else x = x.getRight();
        }
        ItemNode z = new ItemNode(transact);
        z.setParent(y);
        if(y == null) root = z;
        else if(transact[0] < y.getTransact().getFirst()[0]) y.setLeft(z);
        else y.setRight(z);
        z.setColor(1);
        fixup(z);
    }
    private void fixup(ItemNode z){
        while(z.getParent() != null && z.getParent().getColor() == 1){
            if(z.getParent() == z.getParent().getParent().getLeft()){
                ItemNode y = z.getParent().getParent().getRight();
                if(y != null && y.getColor() == 1){
                    z.getParent().setColor(0);
                    y.setColor(0);
                    z.getParent().getParent().setColor(1);
                    z = z.getParent().getParent();
                }
                else {
                    if(z == z.getParent().getRight()){

                        z = z.getParent();
                        leftRotate(z);
                    }
                    z.getParent().setColor(0);
                    z.getParent().getParent().setColor(1);
                    rightRotate(z.getParent().getParent());
                }
            }
            else{
                ItemNode y = z.getParent().getParent().getLeft();
                if(y != null && y.getColor() == 1){
                    z.getParent().setColor(0);
                    y.setColor(0);
                    z.getParent().getParent().setColor(1);
                    z = z.getParent().getParent();
                }
                else {
                    if(z == z.getParent().getLeft()){
                        z = z.getParent();
                        rightRotate(z);
                    }
                    z.getParent().setColor(0);
                    z.getParent().getParent().setColor(1);
                    leftRotate(z.getParent().getParent());
                }
            }
        }
        root.setColor(0);
    }

    public void leftRotate(ItemNode x){
        ItemNode y = x.getRight();
        x.setRight(y.getLeft());
        if(y.getLeft() != null){
            y.getLeft().setParent(x);
        }
        y.setParent(x.getParent());
        if(x.getParent() == null){
            root = y;
        }
        else if(x == x.getParent().getLeft()) x.getParent().setLeft(y);
        else x.getParent().setRight(y);
        y.setLeft(x);
        x.setParent(y);

    }

    public void rightRotate(ItemNode x){
        ItemNode y = x.getLeft();
        x.setLeft(y.getRight());
        if(y.getRight() != null){
            y.getRight().setParent(x);
        }
        y.setParent(x.getParent());
        if(x.getParent() == null){
            root = y;
        }
        else if(x == x.getParent().getRight()) x.getParent().setRight(y);
        else x.getParent().setLeft(y);
        y.setRight(x);
        x.setParent(y);
    }
    public ItemNode search(ItemNode x, int[] transact){
        if(x == null || x.getTransact().contains(transact)){
            return x;
        }
        if(transact[0] < x.getTransact().getFirst()[0]) return search(x.getLeft(),transact);
        else return search(x.getRight(),transact);
    }
    public ItemNode getRoot() {return root;}
}