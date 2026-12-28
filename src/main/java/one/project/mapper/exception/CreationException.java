package one.project.mapper.exception;

public class CreationException extends Exception{
    public CreationException(String errorMessage){
        super(errorMessage);
    }

    public CreationException(String errorMessage, Throwable cause){
        super(errorMessage, cause);
    }
}
