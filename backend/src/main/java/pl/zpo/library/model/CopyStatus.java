package pl.zpo.library.model;

/** Stan egzemplarza zapisywany w kolumnie copies.status. */
public enum CopyStatus {
    AVAILABLE,
    LOANED,
    RESERVED,
    WITHDRAWN
}
