import java.io.*;
import java.util.*;
import com.opencsv.*;
import com.opencsv.exceptions.CsvException;
public class Project3 {
             public static void main(String[] args) throws IOException, CsvException {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter the Minimum Support Threshold (1>): ");

            double minSup = sc.nextDouble();
            System.out.print("Enter the Minimum Confidence Threshold (1>): ");

            double minConf = sc.nextDouble();
            Properties props = new Properties();

            FileInputStream config = new FileInputStream("config.properties");
            props.load(config);
            String symMapPath = props.getProperty("outputpath") + File.separator + "symMap.csv";

            ArrayList<VAERS_ID> ids;
            ArrayList<int[]> transactions;
            ArrayList<String> items = new ArrayList<>();


            File transFile = new File("VAERSTransactionFile.csv");
            if(!transFile.createNewFile()){
                transactions = buildFromTFile(transFile,items);
            }
            else{
                String[] i = {"Moderna" , "Moderna Bivalent", "Janssen","Pfizer","Pfizer-Bivalent","Other/Unknown Covid","Non-Covid Vaccine", "0-3yrs", "4-18yrs" , "19-30yrs", "31-50yrs","51-70yrs",">70yrs","Age Unknown" ,"Male","Female","Gender Unknown"};
                items = new ArrayList<>(Arrays.asList(i));
                ArrayList<ArrayList<String>> maps = symGroupMap(symMapPath);
                for(ArrayList<String> map : maps){
                    items.add(map.getFirst());
                }

                File mlFile = new File("VAERSData_ML.csv");
                if (mlFile.createNewFile()) {
                    String dataPath = props.getProperty("outputpath") + File.separator + "Updated_VAERS_COVID_Data_2026.csv";
                    ids = buildFromFile(dataPath);
                    buildVAERSDATAML(ids, mlFile);

                } else {
                    ids = buildFromMLFile(mlFile);
                }
                transactions = buildTransactionData(ids, maps, items,transFile);
            }





//            if(transFile.createNewFile()) {
//                File mlFile = new File("VAERSData_ML.csv");
//                if (mlFile.createNewFile()) {
//                    String dataPath = props.getProperty("outputpath") + File.separator + "Updated_VAERS_COVID_Data_2026.csv";
//                    ids = buildFromFile(dataPath);
//                    buildVAERSDATAML(ids, mlFile);
//
//                } else {
//                    ids = buildFromMLFile(mlFile);
//                }
//                transactions = buildTransactionData(ids, maps, items,transFile);
//            }
//            else{
//                transactions = buildFromTFile(transFile,items);
//            }

            ArrayList<ArrayList<Item>> F = generateFrequentItemSets(transactions, items, minSup);

            //remove any that contain covid or sars test as symptoms
            int j = 0;
            while(j < F.size()){
                boolean remove = false;
                for(Item item : F.get(j)){
                    if(item.getIdx() == 57 || item.getIdx() == 79 ||item.getIdx() == 13){
                        remove = true;
                        break;
                    }
                }
                if(!remove) j++;
                else F.remove(j);
            }
            generateRules(F,minConf,items);
    }

            public static ArrayList<ArrayList<Item>> generateFrequentItemSets(ArrayList<int[]> transactions,ArrayList<String> items, double minSup){
                System.out.println("Building: Frequent ItemSets");
                int k = 1;

                ArrayList<ArrayList<int[]>> itemTransactionMap = new ArrayList<>();
                for(int i = 0; i < items.size(); i++){
                    itemTransactionMap.add(new ArrayList<>());
                }


                for (int[] transaction : transactions) {
                    for (int j = 1; j < transaction.length; j++) {
                        if (transaction[j] !=  0) itemTransactionMap.get(j - 1).add(transaction);
                    }
                }
                ArrayList<ArrayList<Item>> L = new ArrayList<>();
                //prune any that don't meet the minimum support threshold

                for(int i = 0; i < itemTransactionMap.size(); i++){
                    if(itemTransactionMap.get(i).size() >= (transactions.size() * minSup)){
                        L.add(new ArrayList<>());
                        Item item = new Item(i, itemTransactionMap.get(i));
                        item.generateTree();
                        L.getLast().add(item);
                    }
                }
                ArrayList<ArrayList<Item>> F = new ArrayList<>();

                //if not needed anymore delete the transaction map
                itemTransactionMap.clear();
                //generate k-itemsets

                while(!L.isEmpty()){
                    k++;
                    ArrayList<ArrayList<Item>> C = generateCandidateItemSet(L,k);

                    //prune
                    C = pruneCandidateItemSet(C,L);

                    //remove any that don't meet the support count
                    int[] supCount = new int[C.size()];
                    for(int i = 0; i< C.size(); i++) {
                        supCount[i] = getSupCount(C.get(i));
                    }
                    L = new ArrayList<>();

                    for(int i = 0; i< C.size(); i++){
                        if(supCount[i] >= (transactions.size() * minSup)){
                            L.add(C.get(i));
                        }
                    }
                    F.addAll(L);
                }
                return F;

            }
            public static ArrayList<ArrayList<Item>> generateCandidateItemSet(ArrayList<ArrayList<Item>> F, int k){
                ArrayList<ArrayList<Item>> L = new ArrayList<>();

                boolean mergeSet = true;

                for(int i = 0; i < F.size()-1; i++){
                    ArrayList<Item> l1 = F.get(i);


                    for(int j = i+1; j < F.size(); j++){
                        ArrayList<Item> l2 = F.get(j);
                        for(int l = 0; l < k-2; l++){
                            if(!(mergeSet = l1.get(l).equals(l2.get(l)))) break;
                        }
                        if(mergeSet){ 
                            ArrayList<Item> l3 = new ArrayList<>(l1);
                            for(Item item : l2){
                                if(!l3.contains(item)) l3.add(item);
                            }
                            L.add(l3);
                        }
                    }

                }

                return L;
            }
            public static ArrayList<ArrayList<Item>> pruneCandidateItemSet(ArrayList<ArrayList<Item>> C, ArrayList<ArrayList<Item>> L){
                ArrayList<ArrayList<Item>> p = new ArrayList<>();
                for(ArrayList<Item> item : C){
                    boolean frequent = true;
                    for(int i = item.size()-1; i >= 0 ; i--){
                        ArrayList<Item> itemi = new ArrayList<>();
                        for(int j = 0 ; j < item.size(); j++){
                            if(j != i) itemi.add(item.get(j));
                        }
                        if(!L.contains(itemi)){
                            frequent = false;
                            break;
                        }
                    }
                    if(frequent) p.add(item);
                }

                return p;
            }
            public static int getSupCount(ArrayList<Item> Item){
                int supCount = 0;
                if(Item.size() == 1) return Item.getFirst().getTransactions().size();

                for(int[] transaction: Item.getFirst().getTransactions()){
                    boolean contains = true;
                    for(int j = 1; j < Item.size(); j++){
                        contains = (Item.get(j).getTree().search(Item.get(j).getTree().getRoot(),transaction) != null);
                        if(!contains) break;
                    }
                    if(contains){
                        supCount++;
                    }
                }
                return supCount;
            }
            public static void generateRules(ArrayList<ArrayList<Item>> F,double minConf, ArrayList<String> items){
                System.out.println("Generating: Association Rules");
                for(ArrayList<Item> itemSet : F){

                    ArrayList<ArrayList<Item>> H = new ArrayList<>();
                    for(Item item: itemSet){
                        ArrayList<Item> h = new ArrayList<>();
                        h.add(item);
                        H.add(h);
                    }
                    int i = 0;
                    while(i < H.size()){
                        ArrayList<Item> item = H.get(i);
                        ArrayList<Item> fm = new ArrayList<>(itemSet);
                        fm.removeAll(item);
                        double conf = ((double)getSupCount(itemSet) / (double) getSupCount(fm));

                        if(conf >= minConf){
                            System.out.print("{ ");
                            for(Item fitem : fm){
                                System.out.print(items.get(fitem.getIdx())+ ", ");
                            }
                            System.out.print("} --> { ");
                            for(Item fitem : item){
                                System.out.print(items.get(fitem.getIdx())+ ", ");
                            }
                            System.out.print("} Confidence: " + (int)(conf * 100) + "% \n");
                            i++;
                        }
                        else H.remove(item);
                    }
                    genRules(itemSet,H,minConf,1,items);

                }

            }
            public static void genRules(ArrayList<Item> f, ArrayList<ArrayList<Item>> H, double minConf, int m, ArrayList<String> items ){
                int k = f.size();

                if(k > m + 1){
                    ArrayList<ArrayList<Item>> Hm = generateCandidateItemSet(H,m);
                    Hm = pruneCandidateItemSet(Hm,H);
                    int i = 0;
                    while(i < Hm.size()){
                        ArrayList<Item> item = Hm.get(i);
                        ArrayList<Item> fm = new ArrayList<>(f);
                        fm.removeAll(item);
                        double conf = ((double)getSupCount(f) / (double) getSupCount(fm));

                        if(conf >= minConf){
                            System.out.print("{ ");
                            for(Item fitem : fm){
                                System.out.print(items.get(fitem.getIdx())+ ", ");
                            }
                            System.out.print("} --> { ");
                            for(Item fitem : item){
                                System.out.print(items.get(fitem.getIdx())+ ", ");
                            }
                            System.out.print("} Confidence: " + (int)(conf * 100) + "% \n");
                            i++;
                        }
                        else Hm.remove(item);

                    }
                    genRules(f, Hm, minConf, m+1, items);
                }
            }


            public static ArrayList<ArrayList<String>> symGroupMap(String filePath) throws IOException, CsvException {
                System.out.println("Parsing: " + filePath);
                CSVParser parser = new
                        CSVParserBuilder().withQuoteChar('"').withSeparator(',').withIgnoreQuotations(false).build();
                FileReader vaersReader = new FileReader(filePath);
                CSVReader csvVaersReader = new
                        CSVReaderBuilder(vaersReader).withCSVParser(parser).withSkipLines(1).build();

                List<String[]> symRows = csvVaersReader.readAll();
                ListIterator<String[]> symIteratior = symRows.listIterator();


                String[] currRow = symIteratior.next();
                ArrayList<String> groups = new ArrayList<>();
                ArrayList<ArrayList<String>> maps = new ArrayList<>();


                while(currRow != null){

                    if(!groups.contains(currRow[1])){
                        groups.add(currRow[1]);
                        maps.add(new ArrayList<>());
                        maps.getLast().add(currRow[0]);
                    }
                    else{
                        maps.get(groups.indexOf(currRow[1])).add(currRow[0]);
                    }
                    if(!symIteratior.hasNext()) break;
                    currRow = symIteratior.next();
                }

                for(int i = 0; i < maps.size(); i++){
                    maps.get(i).addFirst(groups.get(i));
                }


                return maps;

            }
            public static void getVaxList(ArrayList<VAERS_ID> ids){
                ArrayList<String> vaxList = new ArrayList<>();
                for(VAERS_ID id : ids){
                    for(int i = 0; i < id.getVaxList().size(); i++){

                        if(!vaxList.contains(id.getVax_ManuList().get(i)))vaxList.add(id.getVax_ManuList().get(i));
                    }
                }
                for(String vax :vaxList){
                    System.out.println(vax);
                }
            }

            public static void buildVAERSDATAML(ArrayList<VAERS_ID> ids,File transaction) throws IOException {
                System.out.println("Writing: " + transaction.getAbsolutePath());
                FileWriter writer = new FileWriter(transaction,true);
                CSVWriter transactWriter = new CSVWriter(writer, CSVWriter.DEFAULT_SEPARATOR, CSVWriter.DEFAULT_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                        CSVWriter.DEFAULT_LINE_END);
                for(VAERS_ID id : ids){
                    transactWriter.writeAll(id.buildEntry());
                }
                transactWriter.close();
                writer.close();
            }
            public static ArrayList<int[]> buildTransactionData(ArrayList<VAERS_ID> ids, ArrayList<ArrayList<String>> maps, ArrayList<String> items,File transactionFile) throws IOException {
                System.out.println("Building: Transaction Dataset");
                ArrayList<int[]> transactions = new ArrayList<>();
                FileWriter writer = new FileWriter(transactionFile, true);
                CSVWriter transactWriter = new CSVWriter(writer, CSVWriter.DEFAULT_SEPARATOR,
                        CSVWriter.DEFAULT_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                        CSVWriter.DEFAULT_LINE_END);
                String[] itemset = new String[items.size() + 1];
                itemset[0] = "VAERS_ID";
                for(int j = 1; j < itemset.length; j++){
                    itemset[j] = items.get(j-1);
                }
                List<String[]> rows = new ArrayList<>();
                rows.add(itemset);
                for(VAERS_ID id: ids) {
                    int[] transaction = new int[maps.size() + 18];
                    String[] row = new String[transaction.length];
                    Arrays.fill(row, "0");
/*
*[0] = id
*[1] = Moderna (Moderna, Moderna Unknown, Moderna MNEXSPIKE
*[2] = Moderna Bivalent
*[3] = Janssen
*[4] = Pfizer
*[5] = Pfizer Bivalent
*[6] = Other/Unknown Covid
*[7] = Non-Covid Vaccine
*[8] = 0-3
*[9] = 4-18
*[10] = 19-30
*[11] = 31-50
*[12] = 51-70
*[13] = >71
*[14] = Age Unknown
*[15] = M
*[16] = F
*[17] = U
*[18-n] = symptoms
*/

                    transaction[0] = Integer.parseInt(id.getID());
                    row[0] = id.getID();

                    for(String vax: id.getVaxNameList()){
                        switch (vax){
                            case "COVID19 (COVID19 (MODERNA))":
                            case "COVID19 (COVID19 (MODERNA MNEXSPIKE))":
                            case "COVID19 (COVID19 (MODERNA UNKNOWN))": {
                                transaction[1]+=1;
                                row[1] = "" + (Integer.parseInt(row[1]) + 1);
                                break;
                            }
                            case "COVID19 (COVID19 (MODERNA BIVALENT))":{
                                transaction[2]+=1;
                                row[2] = "" + (Integer.parseInt(row[2]) + 1);
                                break;
                            }
                            case "COVID19 (COVID19 (JANSSEN))":{
                                transaction[3]+=1;
                                row[3] = "" + (Integer.parseInt(row[3]) + 1);
                                break;
                            }
                            case "COVID19 (COVID19 (PFIZER-BIONTECH))":{
                                transaction[4]+=1;
                                row[4] = "" + (Integer.parseInt(row[4]) + 1);
                                break;
                            }
                            case "COVID19 (COVID19 (PFIZER-BIONTECH BIVALENT))":{
                                transaction[5]+=1;
                                row[5] = "" + (Integer.parseInt(row[5]) + 1);
                                break;
                            }
                            case "COVID19 (COVID19 (NOVAVAX))":
                            case"COVID19 (COVID19 (UNKNOWN))":{
                                transaction[6]+=1;
                                row[6] = "" + (Integer.parseInt(row[6]) + 1);
                                break;

                            }
                            default:{
                                transaction[7]+=1;
                                row[7] = "" + (Integer.parseInt(row[7]) + 1);
                            }
                        }
                    }

                    int ageIdx;
                    if(!id.getAge_Yrs().isEmpty()) {
                        float age = Float.parseFloat(id.getAge_Yrs());
                        if(age <= 3) {
                            ageIdx = 8;
                        }
                        else if(age <= 18){
                            ageIdx = 9;
                        }
                        else if(age <= 30){
                            ageIdx = 10;
                        }
                        else if(age <= 50){
                            ageIdx = 11;
                        }
                        else if(age <= 70){
                            ageIdx = 12;
                        }
                        else{
                            ageIdx = 13;
                        }
                    }
                    else ageIdx = 14;

                    transaction[ageIdx] = 1;
                    row[ageIdx] = "1";

                    switch(id.getSex()){
                        case "M": {
                            transaction[15] = 1;
                            row[15] = "1";
                            break;
                        }
                        case "F":{
                            transaction[16] = 1;
                            row[16] = "1";
                            break;
                        }


                        default:{
                            transaction[17] = 1;
                            row[17] = "1";
                        }

                    }

                    for (String sym : id.getSymList()) {
                        int i = 18;
                        for (ArrayList<String> map : maps) {
                            if(map.contains(sym)){

                                transaction[i]+=1;
                                row[i] = "" + (Integer.parseInt(row[i]) + 1);
                                break;
                            }
                            i++;
                        }
                    }

                    transactions.add(transaction);
                    rows.add(row);
                }

                transactWriter.writeAll(rows);
                transactWriter.close();
                writer.close();

                return transactions;
            }

            public static ArrayList<VAERS_ID> buildFromFile(String filePath) throws IOException, CsvException {
                System.out.println("Parsing: " + filePath);
                CSVParser parser = new CSVParserBuilder().withQuoteChar('"').withSeparator(',').withIgnoreQuotations(false).build();

                FileReader vaersReader = new FileReader(filePath);
                CSVReader csvVaersReader = new CSVReaderBuilder(vaersReader).withCSVParser(parser).withSkipLines(1).build();

                String[] row = csvVaersReader.readNext();

                String prevId = row[0];
                ArrayList<VAERS_ID> ids = new ArrayList<>();
                while (row != null) {

                    VAERS_ID id = new VAERS_ID(row[0]);

                    id.setRECVDATE(row[1]);
                    id.setAge_Yrs(row[4]);
                    id.setSex(row[6]);
                    id.setDied(row[9]);
                    id.setDate_Died(row[10]);
                    id.setVax_Date(row[18]);


                    while (row != null && row[0].equals(prevId)) {

                        if (!row[36].isEmpty()) {
                            int i = 36;
                            while (i < 45 && !row[i].isEmpty()) {
                                id.addSymptom(row[i]);
                                i += 2;
                            }
                        }

                        if (!row[47].isEmpty()) {
                            id.addVax(row[47], row[53]);
                            id.addVax_Manu(row[48]);
                        }

                        row = csvVaersReader.readNext();
                    }
                    if (row != null) prevId = row[0];
                    ids.add(id);
                }
                vaersReader.close();
                csvVaersReader.close();

                return ids;
            }
            public static ArrayList<VAERS_ID> buildFromMLFile(File mlFile) throws IOException, CsvException{
                System.out.println("Parsing: " + mlFile.getPath());
                CSVParser parser = new CSVParserBuilder().withQuoteChar('"').withSeparator(',').withIgnoreQuotations(false).build();

                FileReader MLReader = new FileReader(mlFile);
                CSVReader csvMLReader = new
                        CSVReaderBuilder(MLReader).withCSVParser(parser).build();
                String[] row = csvMLReader.readNext();
                ArrayList<VAERS_ID> ids = new ArrayList<>();
                while(row!= null){
                    VAERS_ID id = new VAERS_ID(row[0]);
                    int vaxCount = Integer.parseInt(row[1]);
                    int i;
                    for(i = 2; i < 2 + vaxCount; i++){
                        id.getVaxNameList().add(row[i]);
                    }
                    id.setRECVDATE(row[i++]);
                    id.setAge_Yrs(row[i++]);
                    id.setSex(row[i++]);
                    id.setDied(row[i++]);
                    id.setDate_Died(row[i++]);
                    id.setVax_Date(row[i++]);
                    int symCount = Integer.parseInt(row[i++]);
                    int j = i;
                    while(j < symCount + i){
                        id.addSymptom(row[j]);
                        j++;
                    }
                    ids.add(id);
                    row = csvMLReader.readNext();
                }
                return ids;
            }
            public static ArrayList<int[]> buildFromTFile(File transFile,ArrayList<String>items) throws IOException, CsvException{
                System.out.println("Parsing: " + transFile.getPath());
                ArrayList<int[]> transactions = new ArrayList<>();
                CSVParser parser = new CSVParserBuilder().withQuoteChar('"').withSeparator(',').withIgnoreQuotations(false).build();
                FileReader fileReader = new FileReader(transFile);
                CSVReader transReader = new CSVReaderBuilder(fileReader).withCSVParser(parser).withSkipLines(0).build();

                String[] row = transReader.readNext();
                items.addAll(List.of(row));
                items.removeFirst();
               row = transReader.readNext();
                while(row != null){
                    int[] transaction = new int[row.length];
                    for(int i = 0; i < row.length; i++){
                        transaction[i] = Integer.parseInt(row[i]);
                    }
                    transactions.add(transaction);
                    row = transReader.readNext();
                }
                return transactions;
            }
        }

