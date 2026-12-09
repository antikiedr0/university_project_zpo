package pl.zpo.library.mapper;

/** Liczba egzemplarzy pozycji w obiegu (bez wycofanych) i ile z nich jest dostepnych. */
public record CopyCounts(long total, long available) {

    public static final CopyCounts NONE = new CopyCounts(0, 0);
}
