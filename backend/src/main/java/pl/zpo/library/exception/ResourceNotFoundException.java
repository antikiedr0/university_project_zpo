package pl.zpo.library.exception;

/** Szukany zasob nie istnieje (HTTP 404). */
public class ResourceNotFoundException extends LibraryException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource.toUpperCase() + "_NOT_FOUND", "Nie znaleziono: " + resource + " o id " + id + ".");
    }
}
