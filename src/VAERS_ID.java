import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
public class VAERS_ID {
    private final String ID;
    private final LinkedList<String> vaxList;
    private final LinkedList<String> vaxNameList;
    private LinkedList<String> symList;
    private String RECVDATE;
    private LinkedList<String> Vax_ManuList;
    private String Age_Yrs;
    private String Vax_Date;
    private String Died;
    private String Sex;
    private String Date_Died;

    public VAERS_ID(String ID){
        this.ID = ID;
        vaxList = new LinkedList<>();
        Vax_ManuList = new LinkedList<>();
        vaxNameList = new LinkedList<>();
        symList = new LinkedList<>();
    }
    public void setSex(String Sex){this.Sex = Sex;}
    public void setAge_Yrs(String Age_Yrs){this.Age_Yrs = Age_Yrs;}
    public void addVax_Manu(String Vax_Manu){Vax_ManuList.add(Vax_Manu);}
    public void setDied(String Died){this.Died = Died;}
    public void setDate_Died(String Date_Died){this.Date_Died = Date_Died;}
    public void setVax_Date(String Vax_Date){this.Vax_Date = Vax_Date;}
    public void setRECVDATE(String RECVDATE){ this.RECVDATE = RECVDATE;}
    public void setSymList(LinkedList<String> symList){this.symList = symList;}

    public String getID(){return ID;}
    public String getSex(){return Sex;}
    public String getAge_Yrs(){return Age_Yrs;}
    public LinkedList<String> getSymList() {

        return symList;
    }
    public LinkedList<String> getVax_ManuList() {
        return Vax_ManuList;
    }
    public LinkedList<String> getVaxList() {
        return vaxList;
    }
    public LinkedList<String> getVaxNameList() {
        return vaxNameList;
    }

    void addSymptom(String symptom){
        if(!symList.contains(symptom)){
            symList.add(symptom);
        }
    }
    void addVax(String vax, String vaxName){
        vaxList.add(vax);
        vaxNameList.add(vaxName);
    }

    List<String[]> buildEntry(){
        //data starts at 0, vax and symptoms start at index 1 in order to not repeat the numID. 
        List<String[]> entry = new ArrayList<>();


        String[] row = new String[10 + symList.size() + vaxNameList.size()];

        row[0] = ID;
        row[1] = "" + vaxNameList.size();

        int i;
        for(i = 0; i < vaxNameList.size(); i++){
            row[i + 2] = vaxNameList.get(i);
        }
        i +=2;


        row[i++] = RECVDATE;
        row[i++] = Age_Yrs;
        row[i++] = Sex;
        row[i++] = Died;
        row[i++] = Date_Died;
        row[i++] = Vax_Date;
        row[i++] = "" + symList.size();
        for(int j = 0; j < symList.size(); j++){
            row[i + j] = symList.get(j);
        }
        entry.add(row);
        return entry;
    }
}