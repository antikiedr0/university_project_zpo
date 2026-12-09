package pl.zpo.library.repository;

/** Projekcja: liczba egzemplarzy pozycji (bez wycofanych) i ile z nich jest dostepnych. */
public interface CopyCountView {

    Long getItemId();

    Long getTotal();

    Long getAvailable();
}
