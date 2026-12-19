package pl.zpo.library.model;

// rola konta, trzyma sie w kolumnie users.role (dyskryminator single_table)
public enum Role {
    READER,
    LIBRARIAN,
    ADMIN
}
