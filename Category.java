public class Category {
    private String cat;
    private String subCat;
    public Category(String x) {
        cat = x;
        subCat = "None";
    }
    public Category(String x, String y) {
        cat = x;
        subCat = y;
    }

    public String getCat() {
        return cat;
    }

    public String getSubCat(){
        return subCat;
    }
}
