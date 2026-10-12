import junit.framework.TestCase;
import junit.framework.TestSuite;
import junit.framework.Test;
import junit.framework.Assert;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class Project3Test extends TestCase {
    Project3 p = new Project3();
    ArrayList<ArrayList<Item>> actual1;

    protected void setUp() throws Exception{
        super.setUp();


    }

    protected void tearDown() throws Exception{
        super.tearDown();
        actual1 = null;
    }

    public void testGenerateFrequentItemSetsTC1() {
        double minSup = 0.45;
        String[] i = {"Cat", "Dog", "Bird", "Rabbit"};
        ArrayList<String> items = new ArrayList<>(Arrays.asList(i));
        int[] t1  = {283, 0, 1, 0, 1};
        int[] t2 = {124, 1, 0, 1, 0};
        int[] t3 = {524, 1, 1, 0, 1};
        ArrayList<int[]> transactions = new ArrayList<>();
        transactions.add(t1);
        transactions.add(t2);
        transactions.add(t3);

        ArrayList<int[]> ti1 = new ArrayList<>();
        ti1.add(t1);
        ti1.add(t3);
        Item i1 = new Item(1, ti1);
        ArrayList<Item> L = new ArrayList<>();
        L.add(i1);

        ArrayList<int[]> ti2 = new ArrayList<>();
        ti2.add(t1);
        ti2.add(t3);
        Item i2 = new Item(3, ti2);
        L.add(i2);

       actual1 =  p.generateFrequentItemSets(transactions,items, minSup);

       if(actual1.size() > 1) fail();
       for(int j = 0; j < actual1.getLast().size(); j++){
           if(actual1.getFirst().get(j).getIdx() != L.get(j).getIdx()) fail();
           ArrayList<int[]> transacts = actual1.getFirst().get(j).getTransactions();
           for(int k = 0; k < transacts.size(); k++){
               if(transacts.get(k) != L.get(j).getTransactions().get(k)) fail();
           }
       }


    }

    public void testGenerateFrequentItemSetsTC2(){
        double minSup = 0;
        String[] i = {"Cat", "Dog", "Bird", "Rabbit"};
        ArrayList<String> items = new ArrayList<>(Arrays.asList(i));
        int[] t1  = {283, 0, 1, 0, 1};
        int[] t2 = {124, 1, 0, 1, 0};
        int[] t3 = {524, 1, 1, 0, 1};
        ArrayList<int[]> transactions = new ArrayList<>();
        transactions.add(t1);
        transactions.add(t2);
        transactions.add(t3);

        actual1 =  p.generateFrequentItemSets(transactions,items, minSup);
        int j = 4;

    }
    public void testGenerateFrequentItemSetsTC3(){
        double minSup = 1;
        String[] i = {"Cat", "Dog", "Bird", "Rabbit"};
        ArrayList<String> items = new ArrayList<>(Arrays.asList(i));
        int[] t1  = {283, 0, 1, 0, 1};
        int[] t2 = {124, 1, 0, 1, 0};
        int[] t3 = {524, 1, 1, 0, 1};
        ArrayList<int[]> transactions = new ArrayList<>();
        transactions.add(t1);
        transactions.add(t2);
        transactions.add(t3);

        actual1 =  p.generateFrequentItemSets(transactions,items, minSup);
        if(!actual1.isEmpty()) fail();

    }

    public void testGenerateFrequentItemSetsTC4(){
        double minSup = -0.2;
        String[] i = {"Cat", "Dog", "Bird", "Rabbit"};
        ArrayList<String> items = new ArrayList<>(Arrays.asList(i));
        int[] t1  = {283, 0, 1, 0, 1};
        int[] t2 = {124, 1, 0, 1, 0};
        int[] t3 = {524, 1, 1, 0, 1};
        ArrayList<int[]> transactions = new ArrayList<>();
        transactions.add(t1);
        transactions.add(t2);
        transactions.add(t3);

        actual1 =  p.generateFrequentItemSets(transactions,items, minSup);


    }

    @org.junit.jupiter.api.Test
    void generateCandidateItemSet() {
    }

    @org.junit.jupiter.api.Test
    void pruneCandidateItemSet() {
    }

    @org.junit.jupiter.api.Test
    void getSupCount() {
    }

    @org.junit.jupiter.api.Test
    void generateRules() {
    }

    @org.junit.jupiter.api.Test
    void genRules() {
    }
}