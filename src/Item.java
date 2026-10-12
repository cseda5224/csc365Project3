import java.util.ArrayList;
public class Item {
    private final int idx;
    private ArrayList<int[]> transactions;
    private  ItemTransactionTree tree;
    public Item(int idx, ArrayList<int[]> transactions){
        this.idx = idx;
        this.transactions = transactions;
    }
    public int getIdx(){return idx;}
    public ArrayList<int[]> getTransactions(){return transactions;}

    public void generateTree(){
        ItemTransactionTree tree = new ItemTransactionTree();
        for(int[] transaction : transactions){
            tree.insert(transaction);
        }
        this.tree = tree;
    }

    public ItemTransactionTree getTree(){return tree;}
}