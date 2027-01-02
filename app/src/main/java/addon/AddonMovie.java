package addon;

public class AddonMovie {
    public final String id;
    public final String name;
    public final String category;
    public final String nation;
    public final String year;
    public final String poster3x4;
    public final String poster4x3;
    public final String director;
    public final String cast;

    public AddonMovie(String id, String name, String category, String nation,
                      String year, String poster3x4, String poster4x3,
                      String director, String cast) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.nation = nation;
        this.year = year;
        this.poster3x4 = poster3x4;
        this.poster4x3 = poster4x3;
        this.director = director;
        this.cast = cast;
    }
}